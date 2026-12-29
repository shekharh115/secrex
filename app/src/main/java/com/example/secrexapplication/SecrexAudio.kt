package com.example.secrexapplication

import android.annotation.SuppressLint
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.util.Base64
import java.io.ByteArrayOutputStream
import kotlin.math.max

object SecrexAudio {
    private const val TARGET_RATE = 8000
    private const val MAX_DURATION_MS = 4500L

    private val INDEX_TABLE = intArrayOf(-1, -1, -1, -1, 2, 4, 6, 8, -1, -1, -1, -1, 2, 4, 6, 8)
    private val STEP_TABLE = intArrayOf(
        7, 8, 9, 10, 11, 12, 13, 14, 16, 17, 19, 21, 23, 25, 28, 31, 34, 37, 41, 45,
        50, 55, 60, 66, 73, 80, 88, 97, 107, 118, 130, 143, 157, 173, 190, 209, 230,
        253, 279, 307, 337, 371, 408, 449, 494, 544, 598, 658, 724, 796, 876, 963,
        1060, 1166, 1282, 1411, 1552, 1707, 1878, 2066, 2272, 2499, 2749, 3024, 3327,
        3660, 4026, 4428, 4871, 5358, 5894, 6484, 7132, 7845, 8630, 9493, 10442, 11487,
        12635, 13899, 15289, 16818, 18500, 20350, 22385, 24623, 27086, 29794, 32767
    )

    @Volatile private var recording = false
    @Volatile private var playing = false
    @Volatile private var activeTrack: AudioTrack? = null

    @SuppressLint("MissingPermission")
    fun startRecording(onFinished: (String?, Int) -> Unit, onError: (String) -> Unit) {
        if (recording) return
        recording = true

        Thread {
            var recorder: AudioRecord? = null
            var captureRate = TARGET_RATE
            val pcmBuf = ShortArray(2048)

            try {
                // Try hardware-friendly sample rates in order
                val candidateRates = intArrayOf(16000, 44100, 8000)
                for (rate in candidateRates) {
                    val minBuf = AudioRecord.getMinBufferSize(
                        rate,
                        AudioFormat.CHANNEL_IN_MONO,
                        AudioFormat.ENCODING_PCM_16BIT
                    )
                    if (minBuf <= 0) continue

                    val candidate = try {
                        AudioRecord.Builder()
                            .setAudioSource(MediaRecorder.AudioSource.MIC)
                            .setAudioFormat(
                                AudioFormat.Builder()
                                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                    .setSampleRate(rate)
                                    .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
                                    .build()
                            )
                            .setBufferSizeInBytes(max(minBuf * 2, 4096))
                            .build()
                    } catch (_: Throwable) {
                        null
                    }

                    if (candidate != null && candidate.state == AudioRecord.STATE_INITIALIZED) {
                        recorder = candidate
                        captureRate = rate
                        break
                    } else {
                        try { candidate?.release() } catch (_: Throwable) {}
                    }
                }

                val activeRecorder = recorder
                if (activeRecorder == null) {
                    recording = false
                    onError("Microphone unavailable. Check Mic permission in Phone Settings.")
                    return@Thread
                }

                val adpcmOut = ByteArrayOutputStream()
                var predictor = 0
                var stepIndex = 0
                var totalDownsampled = 0
                var sampleCursor = 0.0
                val downsampleStep = captureRate.toDouble() / TARGET_RATE.toDouble()
                var hasPendingLowNibble = false
                var pendingLowNibble = 0

                val startAt = System.currentTimeMillis()
                activeRecorder.startRecording()

                while (recording && System.currentTimeMillis() - startAt < MAX_DURATION_MS) {
                    val read = activeRecorder.read(pcmBuf, 0, pcmBuf.size)
                    if (read <= 0) continue

                    var idx = sampleCursor
                    while (idx < read) {
                        val sample = pcmBuf[idx.toInt()].toInt()
                        val enc = encodeSample(sample, predictor, stepIndex)
                        predictor = enc.first
                        stepIndex = enc.second
                        val nibble = enc.third
                        totalDownsampled++

                        if (!hasPendingLowNibble) {
                            pendingLowNibble = nibble and 0x0F
                            hasPendingLowNibble = true
                        } else {
                            adpcmOut.write(pendingLowNibble or ((nibble and 0x0F) shl 4))
                            hasPendingLowNibble = false
                        }
                        idx += downsampleStep
                    }
                    sampleCursor = idx - read
                }

                if (hasPendingLowNibble) {
                    adpcmOut.write(pendingLowNibble)
                }

                val raw = adpcmOut.toByteArray()
                val durSec = max(1, totalDownsampled / TARGET_RATE)
                if (raw.size < 400) {
                    raw.fill(0)
                    onFinished(null, 0)
                } else {
                    val b64 = Base64.encodeToString(raw, Base64.NO_WRAP)
                    raw.fill(0)
                    onFinished(b64, durSec)
                }
            } catch (t: Throwable) {
                onError("Mic error: ${t.localizedMessage ?: "Recording failed"}")
            } finally {
                recording = false
                pcmBuf.fill(0)
                try { recorder?.stop() } catch (_: Throwable) {}
                try { recorder?.release() } catch (_: Throwable) {}
            }
        }.start()
    }

    fun stopRecording() {
        recording = false
    }

    fun playOnceAndShred(base64Audio: String, onCompleted: () -> Unit) {
        stopPlayback()
        playing = true
        Thread {
            var track: AudioTrack? = null
            var pcm: ShortArray? = null
            try {
                val encoded = Base64.decode(base64Audio, Base64.NO_WRAP)
                pcm = decodeAdpcm(encoded)
                encoded.fill(0)

                val minBuf = AudioTrack.getMinBufferSize(
                    TARGET_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(2048)

                val created = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(TARGET_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                if (created.state != AudioTrack.STATE_INITIALIZED) {
                    created.release()
                    return@Thread
                }

                track = created
                activeTrack = created
                created.play()

                val data = pcm
                var offset = 0
                while (playing && offset < data.size) {
                    val chunk = (data.size - offset).coerceAtMost(1024)
                    val written = created.write(data, offset, chunk)
                    if (written <= 0) break
                    offset += written
                }
                if (playing) Thread.sleep(250)
            } catch (_: Throwable) {
            } finally {
                pcm?.fill(0)
                playing = false
                if (activeTrack == track) activeTrack = null
                try { track?.stop() } catch (_: Throwable) {}
                try { track?.release() } catch (_: Throwable) {}
                onCompleted()
            }
        }.start()
    }

    fun stopPlayback() {
        playing = false
        try { activeTrack?.stop() } catch (_: Throwable) {}
    }

    private fun encodeSample(sample: Int, prevPred: Int, prevIdx: Int): Triple<Int, Int, Int> {
        var diff = sample - prevPred
        var nibble = 0
        if (diff < 0) { nibble = 8; diff = -diff }
        val step = STEP_TABLE[prevIdx]
        var delta = step shr 3
        if (diff >= step) { nibble = nibble or 4; diff -= step; delta += step }
        val step2 = step shr 1
        if (diff >= step2) { nibble = nibble or 2; diff -= step2; delta += step2 }
        val step4 = step shr 2
        if (diff >= step4) { nibble = nibble or 1; delta += step4 }
        val newPred = (if ((nibble and 8) != 0) prevPred - delta else prevPred + delta).coerceIn(-32768, 32767)
        val newIdx = (prevIdx + INDEX_TABLE[nibble]).coerceIn(0, 88)
        return Triple(newPred, newIdx, nibble)
    }

    private fun decodeAdpcm(data: ByteArray): ShortArray {
        val out = ShortArray(data.size * 2)
        var pred = 0
        var idx = 0
        var pos = 0
        for (b in data) {
            val v = b.toInt() and 0xFF
            for (nibble in intArrayOf(v and 0x0F, (v shr 4) and 0x0F)) {
                val step = STEP_TABLE[idx]
                var delta = step shr 3
                if ((nibble and 4) != 0) delta += step
                if ((nibble and 2) != 0) delta += step shr 1
                if ((nibble and 1) != 0) delta += step shr 2
                pred = (if ((nibble and 8) != 0) pred - delta else pred + delta).coerceIn(-32768, 32767)
                idx = (idx + INDEX_TABLE[nibble]).coerceIn(0, 88)
                out[pos++] = pred.toShort()
            }
        }
        return out
    }
}