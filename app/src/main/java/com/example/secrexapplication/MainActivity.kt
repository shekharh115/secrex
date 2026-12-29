package com.example.secrexapplication

import android.Manifest
import android.bluetooth.BluetoothManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.LocationManager
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Base64
import android.view.View
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.AdvertisingOptions
import com.google.android.gms.nearby.connection.ConnectionInfo
import com.google.android.gms.nearby.connection.ConnectionLifecycleCallback
import com.google.android.gms.nearby.connection.ConnectionResolution
import com.google.android.gms.nearby.connection.DiscoveredEndpointInfo
import com.google.android.gms.nearby.connection.DiscoveryOptions
import com.google.android.gms.nearby.connection.EndpointDiscoveryCallback
import com.google.android.gms.nearby.connection.Payload
import com.google.android.gms.nearby.connection.PayloadCallback
import com.google.android.gms.nearby.connection.PayloadTransferUpdate
import com.google.android.gms.nearby.connection.Strategy
import com.google.firebase.messaging.FirebaseMessaging
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.delay
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt

// === STEALTH COLOR PALETTE ===
private val BgDark = Color(0xFF0A0E14)
private val SurfaceDark = Color(0xFF131922)
private val SurfaceElevated = Color(0xFF1B2430)
private val BorderSubtle = Color(0xFF263242)
private val AccentEmerald = Color(0xFF00E676)
private val AccentEmeraldDark = Color(0xFF003D20)
private val AccentCyan = Color(0xFF38BDF8)
private val AccentCyanDark = Color(0xFF0B2C3D)
private val AccentViolet = Color(0xFFA78BFA)
private val AccentVioletDark = Color(0xFF211738)
private val DangerRed = Color(0xFFFF5252)
private val DangerRedBg = Color(0xFF2E1418)
private val WarnAmber = Color(0xFFFFB74D)
private val WarnAmberBg = Color(0xFF2B2110)
private val TextPrimary = Color(0xFFF1F5F9)
private val TextSecondary = Color(0xFF94A3B8)
private val BubbleMine = Color(0xFF0F3D2E)
private val BubblePeer = Color(0xFF1C2533)

private val SenderColors = listOf(
    Color(0xFF38BDF8),
    Color(0xFFA78BFA),
    Color(0xFFF472B6),
    Color(0xFFFBBF24),
    Color(0xFF34D399),
    Color(0xFFFB923C)
)

private val SecrexColorScheme = darkColorScheme(
    primary = AccentEmerald,
    onPrimary = Color(0xFF041C0F),
    secondary = AccentCyan,
    onSecondary = Color(0xFF061B26),
    background = BgDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    error = DangerRed,
    onError = Color.White
)

// === MODES & DATA MODELS ===
enum class TransportMode { DIRECT, ONLINE, OFFLINE }

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: String,
    val text: String,
    val isMe: Boolean,
    val isSystem: Boolean = false,
    val expiresAtMillis: Long? = null,
    val photoBase64: String? = null,
    val isPhotoCard: Boolean = false,
    val photoOpened: Boolean = false,
    val timestamp: String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
)

data class PendingAuth(
    val endpointId: String,
    val endpointName: String,
    val authDigits: String,
    val acceptedByMe: Boolean = false
)

// === ON-DEVICE AES-256-GCM CRYPTO ===
private object SecrexCrypto {
    private val secureRandom = SecureRandom()
    private const val GCM_IV_LEN = 12
    private const val GCM_TAG_BITS = 128

    fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun deriveRoomKey(roomCode: String, passkey: String): SecretKeySpec {
        val salt = "secrex-e2ee-v1:${roomCode.uppercase(Locale.US)}".toByteArray(Charsets.UTF_8)
        return try {
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            val spec = PBEKeySpec(passkey.toCharArray(), salt, 65536, 256)
            val keyBytes = factory.generateSecret(spec).encoded
            spec.clearPassword()
            SecretKeySpec(keyBytes, "AES")
        } catch (_: Exception) {
            val hash = MessageDigest.getInstance("SHA-256")
                .digest("$passkey:${roomCode.uppercase(Locale.US)}".toByteArray(Charsets.UTF_8))
            SecretKeySpec(hash, "AES")
        }
    }

    fun encrypt(plaintext: String, key: SecretKeySpec): String {
        val iv = ByteArray(GCM_IV_LEN)
        secureRandom.nextBytes(iv)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        val ciphertext = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        val combined = ByteArray(iv.size + ciphertext.size)
        System.arraycopy(iv, 0, combined, 0, iv.size)
        System.arraycopy(ciphertext, 0, combined, iv.size, ciphertext.size)
        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    fun decryptOrNull(encoded: String, key: SecretKeySpec): String? {
        return try {
            val combined = Base64.decode(encoded, Base64.NO_WRAP)
            if (combined.size <= GCM_IV_LEN) return null
            val iv = combined.copyOfRange(0, GCM_IV_LEN)
            val ciphertext = combined.copyOfRange(GCM_IV_LEN, combined.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(ciphertext), Charsets.UTF_8)
        } catch (_: Exception) {
            null
        }
    }

    fun randomToken(length: Int): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..length).map { chars[secureRandom.nextInt(chars.length)] }.joinToString("")
    }

    fun generateQrBitmap(content: String, sizePx: Int = 640): Bitmap? {
        return try {
            val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx)
            val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.RGB_565)
            for (x in 0 until sizePx) {
                for (y in 0 until sizePx) {
                    bmp.setPixel(x, y, if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
                }
            }
            bmp
        } catch (_: Exception) {
            null
        }
    }
}

class MainActivity : ComponentActivity(), SensorEventListener {

    private companion object {
        const val DEFAULT_RELAY_URL = "https://secrex-relay.onrender.com/"

        const val SERVICE_ID = "com.example.secrexapplication"
        const val FRAME_MSG = "MSG"
        const val FRAME_PHOTO = "PHOTO"
        const val FRAME_TYPE_ON = "TYPE_ON"
        const val FRAME_TYPE_OFF = "TYPE_OFF"
        const val FRAME_NUKE = "NUKE"
        const val FRAME_SYS = "SYS"
        const val FRAME_MEMBERS = "MEMBERS"
        const val FRAME_ROOM = "ROOM"
        const val FRAME_HELLO = "HELLO"
        const val FRAME_PONG = "PONG"
        const val FRAME_BYE = "BYE"
        const val FRAME_PAIR_ACK = "PAIR_ACK"
        const val FRAME_TOKEN_SYNC = "TOKEN_SYNC"

        const val MAX_TEXT_BYTES = 28_000
        const val MAX_PHOTO_RAW_BYTES = 18_000
        const val MAX_RECONNECT_ATTEMPTS = 5
    }

    private val offlineStrategy = Strategy.P2P_STAR
    private val mainHandler = Handler(Looper.getMainLooper())

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(45, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.MILLISECONDS)
            .pingInterval(25, TimeUnit.SECONDS)
            .build()
    }

    // === SHARED RAM-ONLY STATE ===
    private var selectedMode by mutableStateOf(TransportMode.DIRECT)
    private var activeChatMode by mutableStateOf(TransportMode.DIRECT)
    private var isInChatRoom by mutableStateOf(false)
    private var myUsername by mutableStateOf(generateCodename())
    private var activeRoomName by mutableStateOf("Secrex Room")
    private val messages = mutableStateListOf<ChatMessage>()
    private val typingPeers = mutableStateMapOf<String, Boolean>()
    private var localTypingSent = false
    private var statusEvent by mutableStateOf<Pair<Long, String>?>(null)

    // Disappearing Message Timer (0 = Off, 10s, 30s, 60s)
    private val ttlOptions = listOf(0, 10, 30, 60)
    private var selectedTtlSeconds by mutableIntStateOf(0)

    // Shake-to-Nuke Panic Sensor
    private var shakeToNukeEnabled by mutableStateOf(true)
    private var sensorManager: SensorManager? = null
    private var lastShakeTime = 0L
    private var shakeCount = 0

    // View-Once Photo Viewer State
    private var viewingPhotoMessageId by mutableStateOf<String?>(null)
    private var viewingPhotoBitmap by mutableStateOf<Bitmap?>(null)
    private var isCompressingPhoto by mutableStateOf(false)

    // QR Dialog State
    private var qrDialogTitle by mutableStateOf("")
    private var qrDialogSubtitle by mutableStateOf("")
    private var qrDialogPayload by mutableStateOf<String?>(null)
    private var isPairingQrActive by mutableStateOf(false)
    private var pairingListenerSocket: WebSocket? = null
    private var pendingPairContact: DirectContact? = null

    // === DIRECT CONTACTS + UNIQUE RENAME + FCM STATE ===
    private val directContacts = mutableStateListOf<DirectContact>()
    private var activeDirectContact by mutableStateOf<DirectContact?>(null)
    private var contactBeingRenamed by mutableStateOf<DirectContact?>(null)
    private var myFcmToken by mutableStateOf("")
    private var autoPingOnDirectOpen = false
    private var pendingPairAckToSend = false

    // === ONLINE / DIRECT WEBSOCKET RELAY STATE ===
    private var relayUrlInput by mutableStateOf(DEFAULT_RELAY_URL)
    private var onlineRoomCodeInput by mutableStateOf(SecrexCrypto.randomToken(6))
    private var onlinePasskeyInput by mutableStateOf(SecrexCrypto.randomToken(8))
    private var isOnlineConnecting by mutableStateOf(false)
    private var isOnlineConnected by mutableStateOf(false)
    private var isOnlineReconnecting by mutableStateOf(false)
    private var onlineTotalCount by mutableIntStateOf(1)
    private val onlineKnownMembers = mutableStateListOf<String>()
    private var activeOnlineSocket: WebSocket? = null
    @Volatile
    private var activeAesKey: SecretKeySpec? = null
    private var activeOnlineRoomCode = ""
    private var activeOnlinePasskey = ""
    private var activeOnlineWsUrl = ""
    private var activeRoomHash = ""
    private var onlineManualLeave = false
    private var reconnectAttempts = 0

    // === OFFLINE NEARBY GROUP STATE ===
    private var offlineRoomNameInput by mutableStateOf("")
    private var isOfflineHost by mutableStateOf(false)
    private var isOfflineRoomOpen by mutableStateOf(false)
    private val offlineConnectedPeers = mutableStateMapOf<String, String>()
    private val offlineMemberLabels = mutableStateListOf<String>()
    private var isOfflineDiscovering by mutableStateOf(false)
    private var offlineConnectingToName by mutableStateOf<String?>(null)
    private val offlineDiscoveredRooms = mutableStateMapOf<String, String>()
    private val pendingAuthQueue = mutableStateListOf<PendingAuth>()

    // === OFFLINE SYSTEM HEALTH ===
    private var permissionsGranted by mutableStateOf(false)
    private var isBluetoothOn by mutableStateOf(true)
    private var isWifiOn by mutableStateOf(true)
    private var isLocationOn by mutableStateOf(true)

    // === ACTIVITY LAUNCHERS ===
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        permissionsGranted = results.values.all { it } || hasAllOfflinePermissions()
        if (!permissionsGranted) {
            showStatus("Nearby & Location permissions are required for Offline Mode.")
        }
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {}

    private val photoPickerLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            sendViewOncePhotoFromUri(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            window.decorView.importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
        }

        // Restore user's saved alias if they previously set one
        DirectVault.loadMyAlias(this)?.let { savedAlias ->
            myUsername = savedAlias
        }

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        permissionsGranted = hasAllOfflinePermissions()
        refreshRadioStatus()
        reloadDirectContacts()
        fetchMyFcmToken()
        requestNotificationPermissionIfNeeded()
        pingRelayServerInBackground()

        setContent {
            MaterialTheme(colorScheme = SecrexColorScheme) {
                SecrexApp()
            }
        }

        handlePingIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handlePingIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        permissionsGranted = hasAllOfflinePermissions()
        refreshRadioStatus()
        registerShakeSensor()
    }

    override fun onPause() {
        super.onPause()
        sensorManager?.unregisterListener(this)
    }

    override fun onDestroy() {
        super.onDestroy()
        mainHandler.removeCallbacksAndMessages(null)
        onlineManualLeave = true
        closePairingListener()
        SecrexKeepAliveService.stop(this)
        teardownOnlineSocket(sendBye = true)
        try {
            Nearby.getConnectionsClient(this).apply {
                stopAdvertising()
                stopDiscovery()
                stopAllEndpoints()
            }
        } catch (_: Exception) {
        }
        wipeAllRamState()
    }

    private fun handlePingIntent(incoming: Intent?) {
        val channelId = incoming?.getStringExtra(SecrexMessagingService.EXTRA_DIRECT_CHANNEL_ID) ?: return
        incoming.removeExtra(SecrexMessagingService.EXTRA_DIRECT_CHANNEL_ID)
        val contact = DirectVault.findByChannelId(this, channelId) ?: return
        if (isInChatRoom && activeDirectContact?.channelId == contact.channelId) return
        if (isInChatRoom) leaveActiveChat()
        openDirectContactChat(contact = contact, autoPingPeer = false, sendPairAck = false)
    }

    private fun fetchMyFcmToken() {
        try {
            FirebaseMessaging.getInstance().token
                .addOnSuccessListener { token ->
                    if (!token.isNullOrBlank()) {
                        myFcmToken = token
                    }
                }
        } catch (_: Exception) {
        }
    }

    private fun reloadDirectContacts() {
        directContacts.clear()
        directContacts.addAll(DirectVault.loadContacts(this))
    }

    // === SHAKE-TO-NUKE ===
    private fun registerShakeSensor() {
        val manager = sensorManager ?: return
        manager.unregisterListener(this)
        if (shakeToNukeEnabled) {
            manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let { accel ->
                manager.registerListener(this, accel, SensorManager.SENSOR_DELAY_UI)
            }
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (!shakeToNukeEnabled || !isInChatRoom || event == null) return
        val gX = event.values[0] / SensorManager.GRAVITY_EARTH
        val gY = event.values[1] / SensorManager.GRAVITY_EARTH
        val gZ = event.values[2] / SensorManager.GRAVITY_EARTH
        val gForce = sqrt(gX * gX + gY * gY + gZ * gZ)

        if (gForce > 2.75f) {
            val now = System.currentTimeMillis()
            if (now - lastShakeTime < 260L) return
            if (now - lastShakeTime > 1000L) shakeCount = 0
            lastShakeTime = now
            shakeCount++
            if (shakeCount >= 2) {
                shakeCount = 0
                triggerPanicWipeAndExit()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun triggerPanicWipeAndExit() {
        try {
            val frame = "$FRAME_NUKE|$myUsername"
            if (activeChatMode == TransportMode.OFFLINE) {
                sendOfflineFrameToEndpoints(offlineConnectedPeers.keys.toList(), frame)
            } else {
                sendOnlineEncryptedFrame(frame)
            }
        } catch (_: Exception) {
        }
        onlineManualLeave = true
        closePairingListener()
        SecrexKeepAliveService.stop(this)
        teardownOnlineSocket(sendBye = true)
        try {
            Nearby.getConnectionsClient(this).apply {
                stopAdvertising()
                stopDiscovery()
                stopAllEndpoints()
            }
        } catch (_: Exception) {
        }
        wipeAllRamState()
        finishAndRemoveTask()
    }

    // === ROOT UI ===
    @Composable
    private fun SecrexApp() {
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(statusEvent) {
            statusEvent?.let { (_, message) ->
                snackbarHostState.showSnackbar(message)
            }
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = BgDark,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = SurfaceElevated,
                        contentColor = TextPrimary,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isInChatRoom) {
                    ChatScreen()
                } else {
                    LobbyScreen()
                }
            }
        }

        pendingAuthQueue.firstOrNull()?.let { pending ->
            AuthPinDialog(
                pending = pending,
                waitingCount = (pendingAuthQueue.size - 1).coerceAtLeast(0)
            )
        }

        qrDialogPayload?.let { payload ->
            QrDialog(
                title = qrDialogTitle,
                subtitle = qrDialogSubtitle,
                payload = payload,
                showSaveAndWait = isPairingQrActive,
                onSaveAndWait = { savePendingPairAndClose() },
                onDismiss = { dismissQrDialog() }
            )
        }

        // Rename Direct Contact (Unique Name) Dialog
        contactBeingRenamed?.let { target ->
            RenameContactDialog(
                contact = target,
                onDismiss = { contactBeingRenamed = null }
            )
        }

        val photoBmp = viewingPhotoBitmap
        if (viewingPhotoMessageId != null && photoBmp != null) {
            ViewOncePhotoViewer(
                bitmap = photoBmp,
                onCloseAndShred = { closeAndShredViewingPhoto() }
            )
        }
    }

    // === LOBBY SCREEN (DIRECT | ONLINE | OFFLINE) ===
    @Composable
    private fun LobbyScreen() {
        val isBusy = isOnlineConnecting || isOfflineDiscovering || offlineConnectingToName != null

        val headerAccent = when (selectedMode) {
            TransportMode.DIRECT -> AccentViolet
            TransportMode.ONLINE -> AccentCyan
            TransportMode.OFFLINE -> AccentEmerald
        }
        val headerBg = when (selectedMode) {
            TransportMode.DIRECT -> AccentVioletDark
            TransportMode.ONLINE -> AccentCyanDark
            TransportMode.OFFLINE -> AccentEmeraldDark
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(headerBg)
                            .border(1.dp, headerAccent.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Lock, "Secrex", tint = headerAccent, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "SECREX",
                            color = TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = when (selectedMode) {
                                TransportMode.DIRECT -> "DIRECT PING • WAKE-UP PUSH"
                                TransportMode.ONLINE -> "ONLINE E2EE • ZERO LOGS"
                                TransportMode.OFFLINE -> "OFFLINE MESH • RAM ONLY"
                            },
                            color = TextSecondary,
                            fontSize = 11.sp,
                            letterSpacing = 0.9.sp
                        )
                    }
                }

                val (pillText, pillColor) = when {
                    isOnlineConnecting -> "LINKING" to WarnAmber
                    offlineConnectingToName != null -> "PAIRING" to WarnAmber
                    isOfflineDiscovering -> "SCANNING" to AccentCyan
                    selectedMode == TransportMode.DIRECT && myFcmToken.isNotBlank() -> "PUSH ON" to AccentEmerald
                    selectedMode == TransportMode.DIRECT -> "DIRECT" to AccentViolet
                    selectedMode == TransportMode.ONLINE -> "ROOMS" to AccentCyan
                    else -> "LOCAL" to AccentEmerald
                }
                StatusPill(text = pillText, color = pillColor)
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                color = SurfaceDark,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    ModeTabButton(
                        title = "Direct",
                        selected = selectedMode == TransportMode.DIRECT,
                        accent = AccentViolet,
                        enabled = !isBusy,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            stopOfflineDiscoveryOnly()
                            selectedMode = TransportMode.DIRECT
                            reloadDirectContacts()
                        }
                    )
                    ModeTabButton(
                        title = "Rooms",
                        selected = selectedMode == TransportMode.ONLINE,
                        accent = AccentCyan,
                        enabled = !isBusy,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            stopOfflineDiscoveryOnly()
                            selectedMode = TransportMode.ONLINE
                        }
                    )
                    ModeTabButton(
                        title = "Offline",
                        selected = selectedMode == TransportMode.OFFLINE,
                        accent = AccentEmerald,
                        enabled = !isBusy,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            selectedMode = TransportMode.OFFLINE
                            permissionsGranted = hasAllOfflinePermissions()
                            refreshRadioStatus()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceDark,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "YOUR ALIAS (SAVED ON DEVICE)",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = myUsername,
                            onValueChange = {
                                if (it.length <= 20) {
                                    myUsername = it
                                    if (it.isNotBlank()) DirectVault.saveMyAlias(this@MainActivity, it)
                                }
                            },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            enabled = !isBusy,
                            placeholder = { Text("Enter your name or alias...", color = TextSecondary) },
                            leadingIcon = { Icon(Icons.Default.Person, null, tint = headerAccent) },
                            shape = RoundedCornerShape(12.dp),
                            colors = stealthFieldColors()
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                val randomName = generateCodename()
                                myUsername = randomName
                                DirectVault.saveMyAlias(this@MainActivity, randomName)
                            },
                            enabled = !isBusy,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceElevated)
                        ) {
                            Icon(
                                Icons.Default.Refresh,
                                "Random Alias",
                                tint = if (!isBusy) AccentCyan else TextSecondary.copy(alpha = 0.4f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Shake-to-Nuke Panic Wipe", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Text("Shake twice sharply in chat to wipe RAM & exit", color = TextSecondary, fontSize = 11.sp)
                        }
                        Switch(
                            checked = shakeToNukeEnabled,
                            onCheckedChange = { enabled ->
                                shakeToNukeEnabled = enabled
                                registerShakeSensor()
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = BgDark, checkedTrackColor = AccentEmerald)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            when (selectedMode) {
                TransportMode.DIRECT -> DirectLobbySection()
                TransportMode.ONLINE -> OnlineLobbySection()
                TransportMode.OFFLINE -> OfflineLobbySection()
            }
        }
    }

    // === DIRECT CONTACTS LOBBY SECTION ===
    @Composable
    private fun DirectLobbySection() {
        var showServerConfig by remember { mutableStateOf(relayUrlInput.contains("YOUR-RELAY-APP")) }
        var contactToDelete by remember { mutableStateOf<DirectContact?>(null) }

        if (isOnlineConnecting) {
            ConnectingBanner()
            return
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { startDirectContactPairing() },
                modifier = Modifier
                    .weight(1.1f)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentViolet, contentColor = BgDark)
            ) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Pair Contact", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }

            OutlinedButton(
                onClick = { launchQrScanner() },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, AccentEmerald),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentEmerald)
            ) {
                Icon(Icons.Default.Search, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Scan QR", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PAIRED CONTACTS (${directContacts.size})",
                color = AccentViolet,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Text(
                text = if (showServerConfig) "Hide Server URL" else "Server URL",
                color = TextSecondary,
                fontSize = 12.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { showServerConfig = !showServerConfig }
                    .padding(vertical = 4.dp, horizontal = 4.dp)
            )
        }

        if (showServerConfig) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = relayUrlInput,
                onValueChange = { relayUrlInput = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("wss://your-app.onrender.com", color = TextSecondary) },
                shape = RoundedCornerShape(12.dp),
                colors = stealthFieldColors()
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (directContacts.isEmpty()) {
            Surface(
                color = SurfaceDark,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("No Paired Contacts Yet", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    PrivacyFeatureRow("Tap 'Pair Contact' on Phone 1 and 'Scan QR' on Phone 2")
                    PrivacyFeatureRow("Set a fixed unique name for each contact (never overwritten)")
                    PrivacyFeatureRow("Wakes up closed phones with a stealth notification")
                    PrivacyFeatureRow("Only keys are stored in Android Keystore • Zero chat logs")
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                directContacts.forEach { contact ->
                    DirectContactCard(
                        contact = contact,
                        onOpenAndPing = {
                            openDirectContactChat(contact = contact, autoPingPeer = true, sendPairAck = false)
                        },
                        onRename = { contactBeingRenamed = contact },
                        onDelete = { contactToDelete = contact }
                    )
                }
            }
        }

        contactToDelete?.let { target ->
            AlertDialog(
                onDismissRequest = { contactToDelete = null },
                containerColor = SurfaceDark,
                titleContentColor = TextPrimary,
                textContentColor = TextSecondary,
                title = { Text("Unpair ${target.name}?", fontWeight = FontWeight.Bold) },
                text = { Text("Deletes their encryption keys from your phone's Keystore. You will need to scan QR again to reconnect.") },
                confirmButton = {
                    Button(
                        onClick = {
                            directContacts.clear()
                            directContacts.addAll(DirectVault.deleteContact(this, target.channelId))
                            contactToDelete = null
                            showStatus("Contact unpaired & keys erased.")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed, contentColor = Color.White)
                    ) { Text("Unpair") }
                },
                dismissButton = {
                    TextButton(onClick = { contactToDelete = null }) { Text("Cancel", color = TextSecondary) }
                }
            )
        }
    }

    @Composable
    private fun DirectContactCard(
        contact: DirectContact,
        onOpenAndPing: () -> Unit,
        onRename: () -> Unit,
        onDelete: () -> Unit
    ) {
        val accent = senderColorFor(contact.name)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenAndPing),
            color = SurfaceDark,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(SurfaceElevated)
                        .border(1.5.dp, accent.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = contact.name.take(1).uppercase(),
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = contact.name,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (contact.peerFcmToken.isNotBlank()) "Wake-Up Ping Ready • Tap to chat"
                        else "Awaiting peer sync • Tap to connect",
                        color = if (contact.peerFcmToken.isNotBlank()) AccentEmerald else WarnAmber,
                        fontSize = 11.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(AccentViolet.copy(alpha = 0.16f))
                        .padding(horizontal = 9.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Notifications, null, tint = AccentViolet, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ping", color = AccentViolet, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
                IconButton(onClick = onRename, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.Edit, "Set Unique Name", tint = AccentCyan, modifier = Modifier.size(17.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, "Unpair", tint = TextSecondary.copy(alpha = 0.7f), modifier = Modifier.size(17.dp))
                }
            }
        }
    }

    // === ONLINE ROOMS LOBBY SECTION ===
    @Composable
    private fun OnlineLobbySection() {
        var showServerConfig by remember { mutableStateOf(relayUrlInput.contains("YOUR-RELAY-APP")) }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SurfaceDark,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("TEMPORARY ENCRYPTED ROOM", color = AccentCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Text(
                        text = "Generate New",
                        color = AccentEmerald,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = !isOnlineConnecting) {
                                onlineRoomCodeInput = SecrexCrypto.randomToken(6)
                                onlinePasskeyInput = SecrexCrypto.randomToken(8)
                                showStatus("Fresh Room Code & Passkey generated.")
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("ROOM CODE", color = TextSecondary, fontSize = 10.sp, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = onlineRoomCodeInput,
                    onValueChange = { input ->
                        val clean = input.uppercase(Locale.US).filter { it.isLetterOrDigit() }
                        if (clean.length <= 12) onlineRoomCodeInput = clean
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !isOnlineConnecting,
                    placeholder = { Text("e.g. K7P9M2", color = TextSecondary) },
                    shape = RoundedCornerShape(12.dp),
                    colors = stealthFieldColors()
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text("SECRET PASSKEY", color = TextSecondary, fontSize = 10.sp, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = onlinePasskeyInput,
                    onValueChange = { if (it.length <= 32) onlinePasskeyInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !isOnlineConnecting,
                    placeholder = { Text("Shared secret passphrase", color = TextSecondary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    shape = RoundedCornerShape(12.dp),
                    colors = stealthFieldColors()
                )

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (showServerConfig) "Hide Server URL" else "Server URL",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { showServerConfig = !showServerConfig }.padding(vertical = 4.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Show QR",
                            color = AccentEmerald,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(AccentEmerald.copy(alpha = 0.14f))
                                .clickable { openRoomQrInvite(onlineRoomCodeInput, onlinePasskeyInput, relayUrlInput) }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                        Text(
                            text = "Copy",
                            color = AccentCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(AccentCyan.copy(alpha = 0.14f))
                                .clickable { copyOnlineInvite(onlineRoomCodeInput, onlinePasskeyInput) }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                if (showServerConfig) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = relayUrlInput,
                        onValueChange = { relayUrlInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !isOnlineConnecting,
                        placeholder = { Text("wss://your-app.onrender.com", color = TextSecondary) },
                        shape = RoundedCornerShape(12.dp),
                        colors = stealthFieldColors()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (isOnlineConnecting) {
            ConnectingBanner()
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { connectTemporaryOnlineRoom() },
                    modifier = Modifier.weight(1.3f).height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = Color(0xFF061B26))
                ) {
                    Icon(Icons.Default.Lock, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Enter Room", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                OutlinedButton(
                    onClick = { launchQrScanner() },
                    modifier = Modifier.weight(1f).height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, AccentEmerald),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentEmerald)
                ) {
                    Icon(Icons.Default.Search, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Scan QR", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }

    @Composable
    private fun ConnectingBanner() {
        Surface(
            color = SurfaceDark,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = AccentCyan, strokeWidth = 3.dp)
                Spacer(modifier = Modifier.height(14.dp))
                Text("Deriving AES-256 key & linking...", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Free servers can take 15–25s if waking from sleep.", color = TextSecondary, fontSize = 12.sp, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(onClick = { cancelOnlineConnect() }) { Text("Cancel", color = DangerRed) }
            }
        }
    }

    // === OFFLINE NEARBY GROUP LOBBY SECTION ===
    @Composable
    private fun OfflineLobbySection() {
        val allRadiosReady = isBluetoothOn && isWifiOn && isLocationOn
        val isBusy = isOfflineDiscovering || offlineConnectingToName != null

        if (!permissionsGranted) {
            WarningCard(
                title = "Permissions Required",
                body = "Allow Nearby Devices & Location so Secrex can discover local phones.",
                actionLabel = "Grant Permissions",
                onAction = { requestMissingOfflinePermissions() }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (!allRadiosReady) {
            RadioHealthCard()
            Spacer(modifier = Modifier.height(12.dp))
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SurfaceDark,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("LOCAL GROUP ROOM NAME (FOR HOSTING)", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = offlineRoomNameInput,
                    onValueChange = { if (it.length <= 24) offlineRoomNameInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !isBusy,
                    placeholder = { Text("Optional (e.g. Ops Room)", color = TextSecondary) },
                    shape = RoundedCornerShape(12.dp),
                    colors = stealthFieldColors()
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (!isBusy) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { startHostingOfflineGroup() },
                    modifier = Modifier.weight(1f).height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald, contentColor = Color(0xFF041C0F))
                ) {
                    Icon(Icons.Default.Lock, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Host Local", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                OutlinedButton(
                    onClick = { startScanningOfflineGroups() },
                    modifier = Modifier.weight(1f).height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, AccentCyan),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentCyan)
                ) {
                    Icon(Icons.Default.Search, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Join Local", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        } else {
            Button(
                onClick = { stopOfflineDiscoveryOnly() },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DangerRedBg, contentColor = DangerRed),
                border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f))
            ) {
                Icon(Icons.Default.Close, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cancel Scan", fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when {
            offlineConnectingToName != null -> {
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = WarnAmber, strokeWidth = 3.dp)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Connecting to $offlineConnectingToName...", color = TextPrimary)
                }
            }
            isOfflineDiscovering -> {
                Text("NEARBY ROOMS (${offlineDiscoveredRooms.size})", color = AccentCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(10.dp))
                if (offlineDiscoveredRooms.isEmpty()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        RadarPulse(color = AccentCyan)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Scanning nearby phones...", color = TextPrimary, fontSize = 14.sp)
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        offlineDiscoveredRooms.toList().forEach { (id, name) ->
                            DiscoveredRoomCard(endpointId = id, roomLabel = name, onClick = { requestJoinOfflineRoom(id, name) })
                        }
                    }
                }
            }
        }
    }

    // === UNIFIED CHAT SCREEN (DIRECT | ONLINE ROOM | OFFLINE GROUP) ===
    @Composable
    private fun ChatScreen() {
        var inputText by remember { mutableStateOf("") }
        var showNukeConfirm by remember { mutableStateOf(false) }
        var showMembersDialog by remember { mutableStateOf(false) }
        var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
        val listState = rememberLazyListState()

        val isDirect = activeChatMode == TransportMode.DIRECT
        val isOnlineRelay = activeChatMode != TransportMode.OFFLINE
        val activeTypers = typingPeers.filterValues { it }.keys.toList()
        val totalOnline = if (isOnlineRelay) {
            onlineTotalCount
        } else {
            if (isOfflineHost) offlineConnectedPeers.size + 1 else offlineMemberLabels.size.coerceAtLeast(2)
        }
        val canSendNow = if (isOnlineRelay) isOnlineConnected else offlineConnectedPeers.isNotEmpty()

        LaunchedEffect(isInChatRoom) {
            while (isInChatRoom) {
                val now = System.currentTimeMillis()
                nowMillis = now
                messages.removeAll { msg -> msg.expiresAtMillis != null && msg.expiresAtMillis <= now }
                delay(1000)
            }
        }

        LaunchedEffect(messages.size) {
            if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
        }

        LaunchedEffect(inputText) {
            if (!canSendNow) return@LaunchedEffect
            if (inputText.isNotEmpty()) {
                if (!localTypingSent) {
                    sendTypingState(true)
                    localTypingSent = true
                }
                delay(1500)
                if (localTypingSent) {
                    sendTypingState(false)
                    localTypingSent = false
                }
            } else if (localTypingSent) {
                sendTypingState(false)
                localTypingSent = false
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BgDark)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            Surface(color = SurfaceDark, tonalElevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val accent = when (activeChatMode) {
                        TransportMode.DIRECT -> AccentViolet
                        TransportMode.ONLINE -> AccentCyan
                        TransportMode.OFFLINE -> AccentEmerald
                    }
                    val avatarBg = when (activeChatMode) {
                        TransportMode.DIRECT -> AccentVioletDark
                        TransportMode.ONLINE -> AccentCyanDark
                        TransportMode.OFFLINE -> AccentEmeraldDark
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showMembersDialog = true }
                            .padding(vertical = 2.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(avatarBg)
                                .border(1.5.dp, accent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = activeRoomName.take(1).uppercase(),
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(9.dp))

                        Column {
                            Text(
                                text = activeRoomName,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val subtitleText = when {
                                isOnlineRelay && isOnlineReconnecting -> "Reconnecting..."
                                activeTypers.size == 1 -> "${activeTypers.first()} is typing..."
                                activeTypers.size > 1 -> "${activeTypers.take(2).joinToString(", ")} typing..."
                                isDirect && totalOnline >= 2 -> "Direct E2EE • Online • Tap to rename"
                                isDirect -> "Direct E2EE • Standby • Tap to rename"
                                activeChatMode == TransportMode.ONLINE && totalOnline <= 1 -> "Online • Tap Share for QR"
                                activeChatMode == TransportMode.ONLINE -> "Online E2EE • $totalOnline in room"
                                isOfflineHost && offlineConnectedPeers.isEmpty() -> "Local Host • Waiting..."
                                else -> "Offline • $totalOnline online"
                            }
                            val subtitleColor = when {
                                isOnlineReconnecting -> WarnAmber
                                activeTypers.isNotEmpty() -> AccentCyan
                                isDirect && totalOnline >= 2 -> AccentEmerald
                                (isOnlineRelay && totalOnline <= 1) || (!isOnlineRelay && isOfflineHost && offlineConnectedPeers.isEmpty()) -> WarnAmber
                                else -> accent
                            }
                            Text(subtitleText, color = subtitleColor, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    val ttlLabel = if (selectedTtlSeconds == 0) "TTL" else "${selectedTtlSeconds}s"
                    StatusPill(
                        text = ttlLabel,
                        color = if (selectedTtlSeconds == 0) TextSecondary else WarnAmber,
                        onClick = { cycleDisappearingTimer() }
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    when (activeChatMode) {
                        TransportMode.DIRECT -> {
                            StatusPill(
                                text = "PING",
                                color = AccentViolet,
                                onClick = { sendWakePingToActiveContact() }
                            )
                        }
                        TransportMode.ONLINE -> {
                            IconButton(
                                onClick = { openRoomQrInvite(activeOnlineRoomCode, activeOnlinePasskey, activeOnlineWsUrl) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Share, "Show QR", tint = AccentCyan, modifier = Modifier.size(19.dp))
                            }
                        }
                        TransportMode.OFFLINE -> {
                            if (isOfflineHost) {
                                StatusPill(
                                    text = if (isOfflineRoomOpen) "OPEN" else "LOCK",
                                    color = if (isOfflineRoomOpen) AccentEmerald else WarnAmber,
                                    onClick = { toggleOfflineRoomOpenState() }
                                )
                            }
                        }
                    }

                    IconButton(onClick = { showNukeConfirm = true }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Delete, "Wipe Chat", tint = WarnAmber, modifier = Modifier.size(19.dp))
                    }

                    IconButton(onClick = { leaveActiveChat() }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Close, "Leave", tint = DangerRed, modifier = Modifier.size(19.dp))
                    }
                }
            }

            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(BorderSubtle))

            if (!isOnlineRelay && isOfflineHost && offlineConnectedPeers.isEmpty() && messages.size <= 1) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    RadarPulse(color = if (isOfflineRoomOpen) AccentEmerald else WarnAmber)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (isOfflineRoomOpen) "Local Room '$activeRoomName' Open" else "Room is Locked",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Ask nearby phones to tap Offline → Join Local.", color = TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        if (msg.isSystem) {
                            SystemBanner(msg.text)
                        } else {
                            ChatBubble(msg = msg, nowMillis = nowMillis, onOpenPhoto = { openViewOncePhoto(msg) })
                        }
                    }
                }
            }

            Surface(color = SurfaceDark, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(SurfaceElevated)
                            .border(1.dp, BorderSubtle, CircleShape)
                            .clickable(enabled = canSendNow && !isCompressingPhoto) {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompressingPhoto) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = AccentCyan, strokeWidth = 2.dp)
                        } else {
                            Icon(
                                Icons.Default.Add,
                                "Send View-Once Photo",
                                tint = if (canSendNow) AccentCyan else TextSecondary.copy(alpha = 0.4f),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        modifier = Modifier.weight(1f),
                        maxLines = 4,
                        enabled = canSendNow,
                        placeholder = {
                            Text(
                                text = when {
                                    !canSendNow -> "Connecting..."
                                    selectedTtlSeconds > 0 -> "Self-destructs in ${selectedTtlSeconds}s..."
                                    else -> "Encrypted message..."
                                },
                                color = TextSecondary,
                                fontSize = 14.sp
                            )
                        },
                        shape = RoundedCornerShape(24.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (canSendNow && inputText.isNotBlank()) {
                                    sendChatMessage(inputText.trim())
                                    inputText = ""
                                }
                            }
                        ),
                        colors = stealthFieldColors()
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    val sendEnabled = canSendNow && inputText.isNotBlank()
                    val btnColor = when (activeChatMode) {
                        TransportMode.DIRECT -> AccentViolet
                        TransportMode.ONLINE -> AccentCyan
                        TransportMode.OFFLINE -> AccentEmerald
                    }
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(if (sendEnabled) btnColor else SurfaceElevated)
                            .clickable(enabled = sendEnabled) {
                                sendChatMessage(inputText.trim())
                                inputText = ""
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            "Send",
                            tint = if (sendEnabled) BgDark else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        if (showMembersDialog) {
            RoomInfoAndMembersDialog(onDismiss = { showMembersDialog = false })
        }

        if (showNukeConfirm) {
            AlertDialog(
                onDismissRequest = { showNukeConfirm = false },
                containerColor = SurfaceDark,
                titleContentColor = TextPrimary,
                textContentColor = TextSecondary,
                title = { Text("Wipe Chat History?", fontWeight = FontWeight.Bold) },
                text = { Text("Immediately erases all messages & photos from RAM on every phone in this chat.") },
                confirmButton = {
                    Button(
                        onClick = {
                            showNukeConfirm = false
                            nukeRoomChat()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed, contentColor = Color.White)
                    ) { Text("Wipe Everyone") }
                },
                dismissButton = {
                    TextButton(onClick = { showNukeConfirm = false }) { Text("Cancel", color = TextSecondary) }
                }
            )
        }
    }

    // === DIALOGS & REUSABLE UI ===

    @Composable
    private fun RenameContactDialog(contact: DirectContact, onDismiss: () -> Unit) {
        var nameDraft by remember(contact.channelId) {
            mutableStateOf(if (contact.name == "Pending Contact") "" else contact.name)
        }
        var errorMessage by remember(contact.channelId) { mutableStateOf<String?>(null) }

        val submitRename = {
            val (updatedList, err) = DirectVault.renameContact(this, contact.channelId, nameDraft)
            if (err != null) {
                errorMessage = err
            } else if (updatedList != null) {
                val oldName = contact.name
                val updatedContact = updatedList.firstOrNull { it.channelId == contact.channelId }
                val newName = updatedContact?.name ?: nameDraft.trim()
                directContacts.clear()
                directContacts.addAll(updatedList)

                if (activeDirectContact?.channelId == contact.channelId && updatedContact != null) {
                    activeDirectContact = updatedContact
                    activeRoomName = newName
                    // Refresh displayed sender labels on current session bubbles too
                    for (i in messages.indices) {
                        val m = messages[i]
                        if (!m.isMe && !m.isSystem && m.sender == oldName) {
                            messages[i] = m.copy(sender = newName)
                        }
                    }
                    if (onlineKnownMembers.isNotEmpty()) {
                        onlineKnownMembers.clear()
                        onlineKnownMembers.add(newName)
                    }
                }
                showStatus("Saved fixed unique name: $newName")
                onDismiss()
            }
        }

        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = SurfaceDark,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Edit, null, tint = AccentViolet, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Set Unique Contact Name", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "This name stays fixed on your phone and will never change when they reconnect.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = {
                            if (it.length <= 24) {
                                nameDraft = it
                                errorMessage = null
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = errorMessage != null,
                        placeholder = { Text("Enter unique name...", color = TextSecondary) },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { submitRename() }),
                        shape = RoundedCornerShape(12.dp),
                        colors = stealthFieldColors()
                    )
                    if (errorMessage != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(errorMessage ?: "", color = DangerRed, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { submitRename() },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentViolet, contentColor = BgDark)
                ) { Text("Save Name", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
            }
        )
    }

    @Composable
    private fun QrDialog(
        title: String,
        subtitle: String,
        payload: String,
        showSaveAndWait: Boolean,
        onSaveAndWait: () -> Unit,
        onDismiss: () -> Unit
    ) {
        val qrBitmap = remember(payload) { SecrexCrypto.generateQrBitmap(payload, 640) }
        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = SurfaceDark,
            titleContentColor = TextPrimary,
            title = { Text(title, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (qrBitmap != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .padding(14.dp)
                        ) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "Secrex QR",
                                modifier = Modifier.size(230.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(subtitle, color = TextSecondary, fontSize = 12.sp, textAlign = TextAlign.Center)
                    if (showSaveAndWait) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), color = AccentViolet, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Listening for peer scan...", color = AccentViolet, fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                if (showSaveAndWait) {
                    Button(
                        onClick = onSaveAndWait,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentViolet, contentColor = BgDark)
                    ) { Text("Save & Wait", fontWeight = FontWeight.Bold) }
                } else {
                    TextButton(onClick = onDismiss) { Text("Done", color = AccentCyan) }
                }
            },
            dismissButton = {
                if (showSaveAndWait) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
                }
            }
        )
    }

    @Composable
    private fun ViewOncePhotoViewer(bitmap: Bitmap, onCloseAndShred: () -> Unit) {
        Dialog(
            onDismissRequest = onCloseAndShred,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.96f))
                    .clickable { onCloseAndShred() }
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "View-Once Photo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().padding(16.dp)
                )
                Row(
                    modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(text = "VIEW ONCE • TAP TO SHRED", color = WarnAmber)
                    IconButton(onClick = onCloseAndShred) { Icon(Icons.Default.Close, "Close", tint = Color.White) }
                }
            }
        }
    }

    @Composable
    private fun RoomInfoAndMembersDialog(onDismiss: () -> Unit) {
        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = SurfaceDark,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = {
                Text(
                    text = when (activeChatMode) {
                        TransportMode.DIRECT -> activeDirectContact?.name ?: "Direct Encrypted Link"
                        TransportMode.ONLINE -> "Online E2EE Room"
                        TransportMode.OFFLINE -> "Local Room Members"
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (activeChatMode) {
                        TransportMode.DIRECT -> {
                            val c = activeDirectContact
                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    if (c != null) contactBeingRenamed = c
                                },
                                modifier = Modifier.fillMaxWidth(),
                                border = BorderStroke(1.dp, AccentCyan),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentCyan)
                            ) {
                                Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Set Unique Name", fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = if (c?.peerFcmToken?.isNotBlank() == true) {
                                    "Wake-Up Push is active. Tap PING anytime to alert ${c.name} even if Secrex is closed."
                                } else {
                                    "Once ${c?.name ?: "your peer"} opens this chat, wake-up push tokens sync automatically."
                                },
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                            Button(
                                onClick = {
                                    onDismiss()
                                    sendWakePingToActiveContact()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = AccentViolet, contentColor = BgDark)
                            ) { Text("Send Wake-Up Ping Now", fontWeight = FontWeight.Bold) }
                            Text("Devices currently online: $onlineTotalCount", color = TextSecondary, fontSize = 12.sp)
                            MemberRow(name = "$myUsername (You)", accent = AccentViolet, onKick = null)
                            if (c != null) {
                                MemberRow(name = c.name, accent = senderColorFor(c.name), onKick = null)
                            }
                        }
                        TransportMode.ONLINE -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(BgDark)
                                    .border(1.dp, AccentCyan.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Text("ROOM CODE: $activeOnlineRoomCode", color = AccentCyan, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("PASSKEY: $activeOnlinePasskey", color = AccentEmerald, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        onDismiss()
                                        openRoomQrInvite(activeOnlineRoomCode, activeOnlinePasskey, activeOnlineWsUrl)
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald, contentColor = BgDark)
                                ) { Text("Show QR", fontWeight = FontWeight.Bold) }
                                Button(
                                    onClick = { copyOnlineInvite(activeOnlineRoomCode, activeOnlinePasskey) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = BgDark)
                                ) { Text("Copy", fontWeight = FontWeight.Bold) }
                            }
                            Text("Devices in room: $onlineTotalCount", color = TextSecondary, fontSize = 12.sp)
                            MemberRow(name = "$myUsername (You)", accent = AccentCyan, onKick = null)
                            onlineKnownMembers.forEach { alias -> MemberRow(name = alias, accent = senderColorFor(alias), onKick = null) }
                        }
                        TransportMode.OFFLINE -> {
                            if (isOfflineHost) {
                                MemberRow(name = "$myUsername (Host • You)", accent = AccentEmerald, onKick = null)
                                offlineConnectedPeers.toList().forEach { (id, peerName) ->
                                    MemberRow(name = peerName, accent = senderColorFor(peerName), onKick = { kickOfflineMember(id, peerName) })
                                }
                            } else {
                                offlineMemberLabels.forEach { label ->
                                    MemberRow(name = label, accent = if (label.contains("(Host)")) AccentEmerald else senderColorFor(label), onKick = null)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = onDismiss) { Text("Close", color = AccentCyan) } }
        )
    }

    @Composable
    private fun ChatBubble(msg: ChatMessage, nowMillis: Long, onOpenPhoto: () -> Unit) {
        val alignment = if (msg.isMe) Alignment.End else Alignment.Start
        val bubbleColor = if (msg.isMe) BubbleMine else BubblePeer
        val bubbleShape = if (msg.isMe) {
            RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
        } else {
            RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
        }
        val remainingSec = msg.expiresAtMillis?.let { max(0L, (it - nowMillis + 999L) / 1000L) }

        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = alignment) {
            Box(
                modifier = Modifier
                    .widthIn(max = 290.dp)
                    .clip(bubbleShape)
                    .background(bubbleColor)
                    .border(1.dp, if (msg.isMe) AccentEmerald.copy(alpha = 0.25f) else BorderSubtle, bubbleShape)
                    .let {
                        if (msg.isPhotoCard && !msg.photoOpened && msg.photoBase64 != null) it.clickable(onClick = onOpenPhoto) else it
                    }
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Column {
                    if (!msg.isMe) {
                        Text(msg.sender, color = senderColorFor(msg.sender), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                    if (msg.isPhotoCard) {
                        val isUnopened = !msg.photoOpened && msg.photoBase64 != null
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lock, null, tint = if (isUnopened) WarnAmber else TextSecondary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(msg.text, color = if (isUnopened) WarnAmber else TextSecondary, fontSize = 14.sp, fontWeight = if (isUnopened) FontWeight.Bold else FontWeight.Normal)
                        }
                    } else {
                        Text(msg.text, color = TextPrimary, fontSize = 15.sp, lineHeight = 20.sp)
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(modifier = Modifier.align(Alignment.End), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (remainingSec != null) Text("${remainingSec}s", color = WarnAmber, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(msg.timestamp, color = TextSecondary.copy(alpha = 0.8f), fontSize = 10.sp)
                    }
                }
            }
        }
    }

    @Composable
    private fun ModeTabButton(
        title: String,
        selected: Boolean,
        accent: Color,
        enabled: Boolean,
        modifier: Modifier = Modifier,
        onClick: () -> Unit
    ) {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(10.dp))
                .background(if (selected) accent.copy(alpha = 0.18f) else Color.Transparent)
                .border(if (selected) 1.dp else 0.dp, if (selected) accent.copy(alpha = 0.5f) else Color.Transparent, RoundedCornerShape(10.dp))
                .clickable(enabled = enabled, onClick = onClick)
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(title, color = if (selected) accent else TextSecondary, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, fontSize = 13.sp)
        }
    }

    @Composable
    private fun MemberRow(name: String, accent: Color, onKick: (() -> Unit)?) {
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(BgDark).border(1.dp, BorderSubtle, RoundedCornerShape(10.dp)).padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(accent))
            Spacer(modifier = Modifier.width(10.dp))
            Text(name, color = TextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (onKick != null) {
                Text("Remove", color = DangerRed, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable(onClick = onKick).padding(horizontal = 8.dp, vertical = 4.dp))
            }
        }
    }

    @Composable
    private fun AuthPinDialog(pending: PendingAuth, waitingCount: Int) {
        val spacedPin = pending.authDigits.toCharArray().joinToString(" ")
        AlertDialog(
            onDismissRequest = { if (!pending.acceptedByMe) rejectOfflineConnection(pending) },
            containerColor = SurfaceDark,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lock, null, tint = AccentEmerald, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isOfflineHost) "Approve Member" else "Verify Room PIN", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isOfflineHost) "${pending.endpointName} wants to join '$activeRoomName'." else "Confirm you are joining '${pending.endpointName}'.",
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp
                    )
                    if (waitingCount > 0) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("+$waitingCount more waiting", color = WarnAmber, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(BgDark).border(1.dp, AccentEmerald.copy(alpha = 0.5f), RoundedCornerShape(12.dp)).padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(spacedPin, color = AccentEmerald, fontSize = 26.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                    if (pending.acceptedByMe) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = AccentCyan, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Waiting for other phone...", color = AccentCyan, fontSize = 13.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { acceptOfflineConnection(pending) },
                    enabled = !pending.acceptedByMe,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald, contentColor = Color(0xFF041C0F))
                ) { Text(if (pending.acceptedByMe) "Accepted" else "Accept") }
            },
            dismissButton = {
                TextButton(onClick = { rejectOfflineConnection(pending) }) { Text("Reject", color = DangerRed) }
            }
        )
    }

    @Composable
    private fun DiscoveredRoomCard(endpointId: String, roomLabel: String, onClick: () -> Unit) {
        Surface(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick),
            color = SurfaceDark,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(42.dp).clip(CircleShape).background(SurfaceElevated).border(1.dp, AccentCyan.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) { Text(roomLabel.take(1).uppercase(), color = AccentCyan, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(roomLabel, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Text("Room ID: $endpointId", color = TextSecondary, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                }
                Box(modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(AccentCyan.copy(alpha = 0.15f)).padding(horizontal = 12.dp, vertical = 6.dp)) {
                    Text("Join", color = AccentCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }

    @Composable
    private fun SystemBanner(text: String) {
        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), contentAlignment = Alignment.Center) {
            Box(modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(SurfaceElevated).border(1.dp, BorderSubtle, RoundedCornerShape(20.dp)).padding(horizontal = 14.dp, vertical = 6.dp)) {
                Text(text, color = TextSecondary, fontSize = 12.sp, textAlign = TextAlign.Center)
            }
        }
    }

    @Composable
    private fun StatusPill(text: String, color: Color, onClick: (() -> Unit)? = null) {
        val mod = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(horizontal = 9.dp, vertical = 5.dp)

        Row(modifier = mod, verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(color))
            Spacer(modifier = Modifier.width(5.dp))
            Text(text, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp)
        }
    }

    @Composable
    private fun WarningCard(title: String, body: String, actionLabel: String, onAction: () -> Unit) {
        Surface(color = WarnAmberBg, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, WarnAmber.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, null, tint = WarnAmber, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(title, color = WarnAmber, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(body, color = TextPrimary, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(10.dp))
                Button(onClick = onAction, colors = ButtonDefaults.buttonColors(containerColor = WarnAmber, contentColor = BgDark), shape = RoundedCornerShape(10.dp), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
                    Text(actionLabel, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }

    @Composable
    private fun RadioHealthCard() {
        Surface(color = WarnAmberBg, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, WarnAmber.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, null, tint = WarnAmber, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Turn On Required Radios", color = WarnAmber, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("Offline mode needs Bluetooth, Wi-Fi, and Location enabled.", color = TextPrimary, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!isBluetoothOn) RadioFixChip("Bluetooth") { openSettings(Settings.ACTION_BLUETOOTH_SETTINGS) }
                    if (!isWifiOn) RadioFixChip("Wi-Fi") { openSettings(Settings.ACTION_WIFI_SETTINGS) }
                    if (!isLocationOn) RadioFixChip("Location") { openSettings(Settings.ACTION_LOCATION_SOURCE_SETTINGS) }
                }
            }
        }
    }

    @Composable
    private fun RadioFixChip(label: String, onClick: () -> Unit) {
        Box(modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(WarnAmber).clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 7.dp)) {
            Text("Enable $label", color = BgDark, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }

    @Composable
    private fun PrivacyFeatureRow(text: String) {
        Row(modifier = Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Check, null, tint = AccentEmerald, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(text, color = TextSecondary, fontSize = 12.sp)
        }
    }

    @Composable
    private fun RadarPulse(color: Color) {
        val infiniteTransition = rememberInfiniteTransition(label = "radar")
        val pulse1 by infiniteTransition.animateFloat(0.2f, 1f, infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart), label = "p1")
        val pulse2 by infiniteTransition.animateFloat(0.2f, 1f, infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart, StartOffset(900)), label = "p2")
        Box(modifier = Modifier.size(120.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val maxR = size.minDimension / 2f
                drawCircle(color.copy(alpha = (1f - pulse1) * 0.65f), maxR * pulse1, style = Stroke(2.5.dp.toPx()))
                drawCircle(color.copy(alpha = (1f - pulse2) * 0.65f), maxR * pulse2, style = Stroke(2.5.dp.toPx()))
                drawCircle(color.copy(alpha = 0.18f), maxR * 0.28f)
                drawCircle(color, maxR * 0.13f)
            }
        }
    }

    @Composable
    private fun stealthFieldColors() = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AccentCyan,
        unfocusedBorderColor = BorderSubtle,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        disabledTextColor = TextSecondary,
        disabledBorderColor = BorderSubtle.copy(alpha = 0.5f),
        cursorColor = AccentCyan,
        focusedContainerColor = BgDark,
        unfocusedContainerColor = BgDark,
        disabledContainerColor = BgDark.copy(alpha = 0.6f)
    )

    // =========================================================================
    // DIRECT CONTACT PAIRING (1-STEP MUTUAL QR HANDSHAKE)
    // =========================================================================

    private fun startDirectContactPairing() {
        val wsUrl = normalizeWsUrl(relayUrlInput)
        if (wsUrl == null) {
            showStatus("Enter your Relay Server URL first.")
            return
        }
        val alias = cleanAlias()
        val channelId = SecrexCrypto.randomToken(16)
        val pairSecret = SecrexCrypto.randomToken(24)

        val finishShowingQr: (String) -> Unit = { token ->
            val payload = "SECREX_PAIR|$channelId|$pairSecret|$wsUrl|$alias|$token"
            pendingPairContact = DirectContact(
                channelId = channelId,
                name = "Pending Contact",
                pairSecret = pairSecret,
                serverUrl = wsUrl,
                peerFcmToken = "",
                isNameFixed = false
            )
            qrDialogTitle = "Pair New Direct Contact"
            qrDialogSubtitle = "Have the other phone tap 'Scan QR' in the Direct tab.\nBoth phones pair automatically once scanned."
            isPairingQrActive = true
            qrDialogPayload = payload
            startPairingListenerSocket(channelId, pairSecret, wsUrl)
        }

        if (myFcmToken.isNotBlank()) {
            finishShowingQr(myFcmToken)
        } else {
            try {
                FirebaseMessaging.getInstance().token
                    .addOnSuccessListener { token ->
                        myFcmToken = token ?: ""
                        finishShowingQr(myFcmToken)
                    }
                    .addOnFailureListener {
                        finishShowingQr("")
                    }
            } catch (_: Exception) {
                finishShowingQr("")
            }
        }
    }

    private fun startPairingListenerSocket(channelId: String, pairSecret: String, wsUrl: String) {
        closePairingListener()
        Thread {
            val pairKey = SecrexCrypto.deriveRoomKey(channelId, pairSecret)
            val hash = DirectVault.channelHashFor(channelId)
            val req = try {
                Request.Builder().url(wsUrl).build()
            } catch (_: Exception) {
                return@Thread
            }
            pairingListenerSocket = httpClient.newWebSocket(req, object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    webSocket.send(JSONObject().put("t", "JOIN").put("r", hash).toString())
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    val json = try { JSONObject(text) } catch (_: Exception) { return }
                    if (json.optString("t") != "RELAY") return
                    val plain = SecrexCrypto.decryptOrNull(json.optString("d", ""), pairKey) ?: return
                    val parts = plain.split("|", limit = 4)
                    if (parts.firstOrNull() == FRAME_PAIR_ACK || parts.firstOrNull() == FRAME_HELLO) {
                        val peerAlias = parts.getOrElse(1) { "Contact" }
                        val peerToken = parts.getOrElse(2) { "" }
                        val saved = DirectContact(
                            channelId = channelId,
                            name = peerAlias,
                            pairSecret = pairSecret,
                            serverUrl = wsUrl,
                            peerFcmToken = peerToken,
                            isNameFixed = true
                        )
                        runOnUiThread {
                            val updatedList = DirectVault.saveOrUpdateContact(this@MainActivity, saved)
                            directContacts.clear()
                            directContacts.addAll(updatedList)
                            val persisted = updatedList.firstOrNull { it.channelId == channelId } ?: saved
                            closePairingListener()
                            qrDialogPayload = null
                            isPairingQrActive = false
                            pendingPairContact = null
                            showStatus("Paired with ${persisted.name}!")
                            openDirectContactChat(contact = persisted, autoPingPeer = false, sendPairAck = false)
                        }
                    }
                }
            })
        }.start()
    }

    private fun savePendingPairAndClose() {
        pendingPairContact?.let { pending ->
            directContacts.clear()
            directContacts.addAll(DirectVault.saveOrUpdateContact(this, pending))
            showStatus("Saved slot. Tap the pencil icon anytime to give it a unique name.")
        }
        dismissQrDialog()
    }

    private fun closePairingListener() {
        val sock = pairingListenerSocket
        pairingListenerSocket = null
        try {
            sock?.close(1000, "Done pairing")
        } catch (_: Exception) {
        }
    }

    private fun dismissQrDialog() {
        closePairingListener()
        qrDialogPayload = null
        isPairingQrActive = false
        pendingPairContact = null
    }

    private fun openRoomQrInvite(roomCode: String, passkey: String, serverUrl: String) {
        val normalized = normalizeWsUrl(serverUrl)
        if (normalized == null) {
            showStatus("Enter your Relay Server URL first.")
            return
        }
        val code = roomCode.trim().uppercase(Locale.US)
        val key = passkey.trim()
        if (code.length < 4 || key.length < 4) {
            showStatus("Room Code & Passkey must be at least 4 characters.")
            return
        }
        isPairingQrActive = false
        qrDialogTitle = "Scan to Join Room"
        qrDialogSubtitle = "On the other phone, tap 'Scan QR' to join this temporary room."
        qrDialogPayload = "SECREX|$code|$key|$normalized"
    }

    private fun launchQrScanner() {
        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .enableAutoZoom()
            .build()
        GmsBarcodeScanning.getClient(this, options)
            .startScan()
            .addOnSuccessListener { barcode ->
                val raw = barcode.rawValue ?: return@addOnSuccessListener
                val parts = raw.split("|")
                when {
                    parts.size >= 6 && parts[0] == "SECREX_PAIR" -> {
                        val scanned = DirectContact(
                            channelId = parts[1],
                            pairSecret = parts[2],
                            serverUrl = parts[3],
                            name = parts[4].ifBlank { "Contact" },
                            peerFcmToken = parts[5],
                            isNameFixed = true
                        )
                        val updatedList = DirectVault.saveOrUpdateContact(this, scanned)
                        directContacts.clear()
                        directContacts.addAll(updatedList)
                        val persisted = updatedList.firstOrNull { it.channelId == scanned.channelId } ?: scanned
                        relayUrlInput = persisted.serverUrl
                        selectedMode = TransportMode.DIRECT
                        showStatus("Paired with ${persisted.name}! Tap header to set a unique name.")
                        openDirectContactChat(contact = persisted, autoPingPeer = false, sendPairAck = true)
                    }
                    parts.size == 4 && parts[0] == "SECREX" -> {
                        onlineRoomCodeInput = parts[1].uppercase(Locale.US)
                        onlinePasskeyInput = parts[2]
                        relayUrlInput = parts[3]
                        selectedMode = TransportMode.ONLINE
                        showStatus("Room QR scanned! Connecting...")
                        connectTemporaryOnlineRoom()
                    }
                    else -> showStatus("Unrecognized Secrex QR code.")
                }
            }
            .addOnFailureListener { err ->
                showStatus("QR scanner unavailable: ${err.localizedMessage ?: "Retry"}")
            }
    }

    // =========================================================================
    // DIRECT CHAT + WAKE-UP PING ENGINE
    // =========================================================================

    private fun openDirectContactChat(contact: DirectContact, autoPingPeer: Boolean, sendPairAck: Boolean) {
        activeDirectContact = contact
        autoPingOnDirectOpen = autoPingPeer
        pendingPairAckToSend = sendPairAck
        connectRelaySession(
            mode = TransportMode.DIRECT,
            wsUrl = contact.serverUrl,
            roomCodeOrChannelId = contact.channelId,
            passkeyOrSecret = contact.pairSecret,
            roomHash = contact.channelHash,
            displayTitle = contact.name,
            isReconnect = false
        )
    }

    private fun sendWakePingToActiveContact() {
        val contact = activeDirectContact ?: return
        if (contact.peerFcmToken.isBlank()) {
            showStatus("${contact.name} hasn't synced push token yet. Ask them to open this chat once.")
            return
        }
        val socket = activeOnlineSocket
        if (socket == null || !isOnlineConnected) {
            showStatus("Wait until connected to relay before pinging.")
            return
        }
        val wakeJson = JSONObject()
            .put("t", "WAKE")
            .put("token", contact.peerFcmToken)
            .put("ch", contact.channelHash)
            .toString()
        socket.send(wakeJson)
    }

    // =========================================================================
    // VIEW-ONCE ENCRYPTED PHOTOS (100% RAM-ONLY)
    // =========================================================================

    private fun sendViewOncePhotoFromUri(uri: Uri) {
        isCompressingPhoto = true
        val ttl = selectedTtlSeconds
        Thread {
            val encoded = compressImageUriToRamBase64(uri)
            runOnUiThread {
                isCompressingPhoto = false
                if (encoded == null) {
                    showStatus("Could not process photo.")
                    return@runOnUiThread
                }
                val frame = "$FRAME_PHOTO|$myUsername|$ttl|$encoded"
                if (activeChatMode == TransportMode.OFFLINE) {
                    sendOfflineFrameToEndpoints(offlineConnectedPeers.keys.toList(), frame)
                } else {
                    sendOnlineEncryptedFrame(frame)
                }
                val expiresAt = if (ttl > 0) System.currentTimeMillis() + ttl * 1000L else null
                messages.add(
                    ChatMessage(
                        sender = myUsername,
                        text = "View-once photo sent",
                        isMe = true,
                        expiresAtMillis = expiresAt,
                        isPhotoCard = true,
                        photoOpened = true
                    )
                )
            }
        }.start()
    }

    private fun compressImageUriToRamBase64(uri: Uri): String? {
        return try {
            val original = contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } ?: return null
            val maxDim = 480
            val ratio = minOf(maxDim.toFloat() / original.width, maxDim.toFloat() / original.height, 1f)
            val targetW = max(1, (original.width * ratio).toInt())
            val targetH = max(1, (original.height * ratio).toInt())
            val scaled = if (ratio < 1f) Bitmap.createScaledBitmap(original, targetW, targetH, true) else original
            if (scaled != original) original.recycle()

            val out = ByteArrayOutputStream()
            var quality = 68
            var bytes: ByteArray
            do {
                out.reset()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                bytes = out.toByteArray()
                quality -= 12
            } while (bytes.size > MAX_PHOTO_RAW_BYTES && quality >= 20)
            scaled.recycle()

            if (bytes.size > MAX_PHOTO_RAW_BYTES) return null
            Base64.encodeToString(bytes, Base64.NO_WRAP)
        } catch (_: Exception) {
            null
        }
    }

    private fun openViewOncePhoto(msg: ChatMessage) {
        val b64 = msg.photoBase64 ?: return
        val bmp = try {
            val bytes = Base64.decode(b64, Base64.NO_WRAP)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
        if (bmp == null) {
            showStatus("Unable to open encrypted photo.")
            return
        }
        viewingPhotoMessageId = msg.id
        viewingPhotoBitmap = bmp
    }

    private fun closeAndShredViewingPhoto() {
        val targetId = viewingPhotoMessageId
        viewingPhotoMessageId = null
        viewingPhotoBitmap = null
        if (targetId != null) {
            val idx = messages.indexOfFirst { it.id == targetId }
            if (idx >= 0) {
                messages[idx] = messages[idx].copy(photoBase64 = null, photoOpened = true, text = "Photo viewed & shredded")
            }
        }
    }

    // =========================================================================
    // ONLINE & DIRECT WEBSOCKET RELAY ENGINE
    // =========================================================================

    private fun normalizeWsUrl(raw: String): String? {
        val trimmed = raw.trim().trimEnd('/')
        if (trimmed.isBlank() || trimmed.contains("YOUR-RELAY-APP")) return null
        return when {
            trimmed.startsWith("wss://", ignoreCase = true) -> trimmed
            trimmed.startsWith("ws://", ignoreCase = true) -> trimmed
            trimmed.startsWith("https://", ignoreCase = true) -> "wss://" + trimmed.substring(8)
            trimmed.startsWith("http://", ignoreCase = true) -> "ws://" + trimmed.substring(7)
            else -> "wss://$trimmed"
        }
    }

    private fun pingRelayServerInBackground() {
        val wsUrl = normalizeWsUrl(relayUrlInput) ?: return
        val httpUrl = when {
            wsUrl.startsWith("wss://", ignoreCase = true) -> "https://" + wsUrl.substring(6)
            wsUrl.startsWith("ws://", ignoreCase = true) -> "http://" + wsUrl.substring(5)
            else -> return
        }
        try {
            httpClient.newCall(Request.Builder().url(httpUrl).build()).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {}
                override fun onResponse(call: Call, response: Response) { response.close() }
            })
        } catch (_: Exception) {
        }
    }

    private fun connectTemporaryOnlineRoom() {
        val wsUrl = normalizeWsUrl(relayUrlInput)
        if (wsUrl == null) {
            showStatus("Paste your deployed Relay Server URL first.")
            return
        }
        val roomCode = onlineRoomCodeInput.trim().uppercase(Locale.US)
        val passkey = onlinePasskeyInput.trim()
        if (roomCode.length < 4 || passkey.length < 4) {
            showStatus("Room Code and Passkey must be at least 4 characters.")
            return
        }
        activeDirectContact = null
        autoPingOnDirectOpen = false
        pendingPairAckToSend = false
        connectRelaySession(
            mode = TransportMode.ONLINE,
            wsUrl = wsUrl,
            roomCodeOrChannelId = roomCode,
            passkeyOrSecret = passkey,
            roomHash = SecrexCrypto.sha256Hex("secrex-room:$roomCode"),
            displayTitle = "Room $roomCode",
            isReconnect = false
        )
    }

    private fun connectRelaySession(
        mode: TransportMode,
        wsUrl: String,
        roomCodeOrChannelId: String,
        passkeyOrSecret: String,
        roomHash: String,
        displayTitle: String,
        isReconnect: Boolean
    ) {
        val alias = cleanAlias()
        onlineManualLeave = false
        if (!isReconnect) {
            isOnlineConnecting = true
            reconnectAttempts = 0
            activeOnlineRoomCode = roomCodeOrChannelId
            activeOnlinePasskey = passkeyOrSecret
            activeOnlineWsUrl = wsUrl
            activeRoomHash = roomHash
            requestNotificationPermissionIfNeeded()
        } else {
            isOnlineReconnecting = true
        }

        Thread {
            val aesKey = activeAesKey ?: SecrexCrypto.deriveRoomKey(roomCodeOrChannelId, passkeyOrSecret)
            activeAesKey = aesKey

            val request = try {
                Request.Builder().url(wsUrl).build()
            } catch (_: Exception) {
                runOnUiThread {
                    isOnlineConnecting = false
                    isOnlineReconnecting = false
                    showStatus("Invalid Relay Server URL format.")
                }
                return@Thread
            }

            activeOnlineSocket = httpClient.newWebSocket(request, object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    webSocket.send(JSONObject().put("t", "JOIN").put("r", roomHash).toString())

                    val initialFrame = if (mode == TransportMode.DIRECT && pendingPairAckToSend) {
                        pendingPairAckToSend = false
                        "$FRAME_PAIR_ACK|$alias|$myFcmToken"
                    } else {
                        "$FRAME_HELLO|$alias|$myFcmToken"
                    }
                    val encrypted = SecrexCrypto.encrypt(initialFrame, aesKey)
                    webSocket.send(JSONObject().put("t", "RELAY").put("d", encrypted).toString())

                    runOnUiThread {
                        isOnlineConnecting = false
                        isOnlineReconnecting = false
                        isOnlineConnected = true
                        reconnectAttempts = 0
                        activeChatMode = mode
                        activeRoomName = if (mode == TransportMode.DIRECT) activeDirectContact?.name ?: displayTitle else displayTitle
                        SecrexKeepAliveService.start(this@MainActivity)

                        if (!isReconnect) {
                            onlineTotalCount = 1
                            onlineKnownMembers.clear()
                            typingPeers.clear()
                            messages.clear()
                            messages.add(
                                ChatMessage(
                                    sender = "",
                                    text = if (mode == TransportMode.DIRECT) {
                                        "Direct AES-256-GCM tunnel open • Tap contact name to rename"
                                    } else {
                                        "AES-256-GCM room open • Tap Share for QR"
                                    },
                                    isMe = false,
                                    isSystem = true
                                )
                            )
                            isInChatRoom = true
                        } else {
                            messages.add(ChatMessage(sender = "", text = "Reconnected to encrypted tunnel", isMe = false, isSystem = true))
                        }
                    }
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    val json = try { JSONObject(text) } catch (_: Exception) { return }
                    when (json.optString("t")) {
                        "COUNT" -> {
                            val count = json.optInt("n", 1)
                            runOnUiThread {
                                onlineTotalCount = count
                                if (count <= 1) {
                                    onlineKnownMembers.clear()
                                    typingPeers.clear()
                                    if (activeChatMode == TransportMode.DIRECT && autoPingOnDirectOpen) {
                                        autoPingOnDirectOpen = false
                                        if (activeDirectContact?.peerFcmToken?.isNotBlank() == true) {
                                            sendWakePingToActiveContact()
                                        }
                                    }
                                } else {
                                    autoPingOnDirectOpen = false
                                }
                            }
                        }

                        "WAKE_RESULT" -> {
                            val ok = json.optBoolean("ok", false)
                            val err = json.optString("err", "Could not deliver ping")
                            runOnUiThread {
                                if (ok) {
                                    messages.add(
                                        ChatMessage(
                                            sender = "",
                                            text = "Wake-up ping sent to ${activeDirectContact?.name ?: "peer"}",
                                            isMe = false,
                                            isSystem = true
                                        )
                                    )
                                } else {
                                    showStatus(err)
                                }
                            }
                        }

                        "RELAY" -> {
                            val cipherB64 = json.optString("d", "")
                            val key = activeAesKey ?: return
                            val plain = SecrexCrypto.decryptOrNull(cipherB64, key)
                            runOnUiThread {
                                if (plain == null) {
                                    messages.add(ChatMessage(sender = "", text = "Blocked unreadable packet (wrong passkey)", isMe = false, isSystem = true))
                                } else {
                                    handleIncomingOnlinePlaintext(plain)
                                }
                            }
                        }
                    }
                }

                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                    runOnUiThread {
                        if (activeOnlineSocket == webSocket) handleUnexpectedOnlineDrop("Relay closed connection.")
                    }
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                    runOnUiThread {
                        if (activeOnlineSocket == webSocket || isOnlineConnecting || isOnlineReconnecting) {
                            handleUnexpectedOnlineDrop(t.localizedMessage ?: "Network interrupted")
                        }
                    }
                }
            })
        }.start()
    }

    private fun handleUnexpectedOnlineDrop(reason: String) {
        if (onlineManualLeave) return
        activeOnlineSocket = null
        isOnlineConnected = false

        if (isInChatRoom && activeChatMode != TransportMode.OFFLINE && reconnectAttempts < MAX_RECONNECT_ATTEMPTS) {
            reconnectAttempts++
            isOnlineReconnecting = true
            val modeSnapshot = activeChatMode
            val titleSnapshot = activeRoomName
            mainHandler.postDelayed({
                if (!onlineManualLeave && isInChatRoom && activeChatMode != TransportMode.OFFLINE) {
                    connectRelaySession(
                        mode = modeSnapshot,
                        wsUrl = activeOnlineWsUrl,
                        roomCodeOrChannelId = activeOnlineRoomCode,
                        passkeyOrSecret = activeOnlinePasskey,
                        roomHash = activeRoomHash,
                        displayTitle = titleSnapshot,
                        isReconnect = true
                    )
                }
            }, 2500L)
        } else {
            SecrexKeepAliveService.stop(this)
            teardownOnlineSocket(sendBye = false)
            if (isInChatRoom && activeChatMode != TransportMode.OFFLINE) wipeAllRamState()
            showStatus("Connection lost: $reason")
        }
    }

    private fun cancelOnlineConnect() {
        onlineManualLeave = true
        teardownOnlineSocket(sendBye = false)
        isOnlineConnecting = false
        showStatus("Connection cancelled.")
    }

    private fun sendOnlineEncryptedFrame(plaintextFrame: String) {
        val socket = activeOnlineSocket ?: return
        val key = activeAesKey ?: return
        val encrypted = SecrexCrypto.encrypt(plaintextFrame, key)
        socket.send(JSONObject().put("t", "RELAY").put("d", encrypted).toString())
    }

    /**
     * Updates peer's push token silently. Respects fixed user-chosen contact names
     * and only uses the incoming alias if this slot was still an unnamed placeholder.
     */
    private fun syncDirectContactPeerMetadata(peerAlias: String?, peerToken: String?) {
        val current = activeDirectContact ?: return
        val fallbackName = if (!current.isNameFixed && !peerAlias.isNullOrBlank()) peerAlias else null
        val cleanToken = if (!peerToken.isNullOrBlank()) peerToken else null
        if (fallbackName == null && cleanToken == null) return

        val updatedList = DirectVault.updatePeerDetails(this, current.channelId, fallbackName, cleanToken)
        directContacts.clear()
        directContacts.addAll(updatedList)
        updatedList.firstOrNull { it.channelId == current.channelId }?.let { updated ->
            activeDirectContact = updated
            activeRoomName = updated.name
        }
    }

    private fun resolvedDirectPeerLabel(fallbackFromPacket: String): String {
        return if (activeChatMode == TransportMode.DIRECT) {
            activeDirectContact?.name ?: fallbackFromPacket
        } else {
            fallbackFromPacket
        }
    }

    private fun handleIncomingOnlinePlaintext(plain: String) {
        val parts = plain.split("|", limit = 4)
        val type = parts.firstOrNull() ?: return

        when (type) {
            FRAME_MSG -> {
                val rawSender = parts.getOrElse(1) { "Peer" }
                val sender = resolvedDirectPeerLabel(rawSender)
                val ttl = if (parts.size >= 4) parts[2].toIntOrNull() ?: 0 else 0
                val body = if (parts.size >= 4) parts[3] else parts.getOrElse(2) { "" }
                if (!onlineKnownMembers.contains(sender)) onlineKnownMembers.add(sender)
                typingPeers.remove(sender)
                val expiresAt = if (ttl > 0) System.currentTimeMillis() + ttl * 1000L else null
                messages.add(ChatMessage(sender = sender, text = body, isMe = false, expiresAtMillis = expiresAt))
            }

            FRAME_PHOTO -> {
                val rawSender = parts.getOrElse(1) { "Peer" }
                val sender = resolvedDirectPeerLabel(rawSender)
                val ttl = parts.getOrElse(2) { "0" }.toIntOrNull() ?: 0
                val b64 = parts.getOrElse(3) { return }
                if (!onlineKnownMembers.contains(sender)) onlineKnownMembers.add(sender)
                typingPeers.remove(sender)
                val expiresAt = if (ttl > 0) System.currentTimeMillis() + ttl * 1000L else null
                messages.add(
                    ChatMessage(sender = sender, text = "View-Once Photo • Tap to reveal", isMe = false, expiresAtMillis = expiresAt, photoBase64 = b64, isPhotoCard = true)
                )
            }

            FRAME_TYPE_ON -> {
                val typer = resolvedDirectPeerLabel(parts.getOrElse(1) { return })
                typingPeers[typer] = true
            }

            FRAME_TYPE_OFF -> {
                val typer = resolvedDirectPeerLabel(parts.getOrElse(1) { return })
                typingPeers.remove(typer)
            }

            FRAME_NUKE -> {
                val initiator = resolvedDirectPeerLabel(parts.getOrElse(1) { "Peer" })
                closeAndShredViewingPhoto()
                typingPeers.clear()
                messages.clear()
                messages.add(ChatMessage(sender = "", text = "$initiator wiped chat from RAM", isMe = false, isSystem = true))
            }

            FRAME_HELLO, FRAME_PAIR_ACK -> {
                val rawNewcomer = parts.getOrElse(1) { return }
                val newcomerToken = parts.getOrElse(2) { "" }
                if (activeChatMode == TransportMode.DIRECT) {
                    syncDirectContactPeerMetadata(rawNewcomer, newcomerToken)
                }
                val displayName = resolvedDirectPeerLabel(rawNewcomer)
                if (!onlineKnownMembers.contains(displayName)) onlineKnownMembers.add(displayName)
                messages.add(ChatMessage(sender = "", text = "$displayName is online", isMe = false, isSystem = true))
                sendOnlineEncryptedFrame("$FRAME_PONG|$myUsername|$myFcmToken")
            }

            FRAME_PONG, FRAME_TOKEN_SYNC -> {
                val rawExisting = parts.getOrElse(1) { return }
                val peerToken = parts.getOrElse(2) { "" }
                if (activeChatMode == TransportMode.DIRECT) {
                    syncDirectContactPeerMetadata(rawExisting, peerToken)
                }
                val displayName = resolvedDirectPeerLabel(rawExisting)
                if (!onlineKnownMembers.contains(displayName)) onlineKnownMembers.add(displayName)
            }

            FRAME_BYE -> {
                val departed = resolvedDirectPeerLabel(parts.getOrElse(1) { return })
                onlineKnownMembers.remove(departed)
                typingPeers.remove(departed)
                messages.add(ChatMessage(sender = "", text = "$departed went offline", isMe = false, isSystem = true))
            }
        }
    }

    private fun teardownOnlineSocket(sendBye: Boolean) {
        if (sendBye && isOnlineConnected) {
            try { sendOnlineEncryptedFrame("$FRAME_BYE|$myUsername") } catch (_: Exception) {}
        }
        val socket = activeOnlineSocket
        activeOnlineSocket = null
        activeAesKey = null
        isOnlineConnected = false
        isOnlineConnecting = false
        isOnlineReconnecting = false
        try { socket?.close(1000, "Leaving") } catch (_: Exception) {}
    }

    // =========================================================================
    // UNIFIED CHAT ACTIONS
    // =========================================================================

    private fun cycleDisappearingTimer() {
        val nextIdx = (ttlOptions.indexOf(selectedTtlSeconds) + 1) % ttlOptions.size
        selectedTtlSeconds = ttlOptions[nextIdx]
        showStatus(if (selectedTtlSeconds == 0) "Disappearing timer OFF" else "Messages will self-destruct in ${selectedTtlSeconds}s")
    }

    private fun sendChatMessage(text: String) {
        val ttl = selectedTtlSeconds
        val frame = "$FRAME_MSG|$myUsername|$ttl|$text"
        if (frame.toByteArray(Charsets.UTF_8).size > MAX_TEXT_BYTES) {
            showStatus("Message exceeds packet size limit.")
            return
        }
        if (localTypingSent) {
            sendTypingState(false)
            localTypingSent = false
        }
        if (activeChatMode == TransportMode.OFFLINE) {
            sendOfflineFrameToEndpoints(offlineConnectedPeers.keys.toList(), frame)
        } else {
            sendOnlineEncryptedFrame(frame)
        }
        val expiresAt = if (ttl > 0) System.currentTimeMillis() + ttl * 1000L else null
        messages.add(ChatMessage(sender = myUsername, text = text, isMe = true, expiresAtMillis = expiresAt))
    }

    private fun sendTypingState(isTyping: Boolean) {
        val frame = "${if (isTyping) FRAME_TYPE_ON else FRAME_TYPE_OFF}|$myUsername"
        if (activeChatMode == TransportMode.OFFLINE) {
            sendOfflineFrameToEndpoints(offlineConnectedPeers.keys.toList(), frame)
        } else {
            sendOnlineEncryptedFrame(frame)
        }
    }

    private fun nukeRoomChat() {
        val frame = "$FRAME_NUKE|$myUsername"
        if (activeChatMode == TransportMode.OFFLINE) {
            sendOfflineFrameToEndpoints(offlineConnectedPeers.keys.toList(), frame)
        } else {
            sendOnlineEncryptedFrame(frame)
        }
        closeAndShredViewingPhoto()
        typingPeers.clear()
        messages.clear()
        messages.add(ChatMessage(sender = "", text = "You wiped chat history from RAM on all devices", isMe = false, isSystem = true))
    }

    private fun leaveActiveChat() {
        onlineManualLeave = true
        mainHandler.removeCallbacksAndMessages(null)
        SecrexKeepAliveService.stop(this)

        if (activeChatMode == TransportMode.OFFLINE) {
            Nearby.getConnectionsClient(this).apply {
                stopAdvertising()
                stopDiscovery()
                stopAllEndpoints()
            }
            val wasHost = isOfflineHost
            wipeAllRamState()
            showStatus(if (wasHost) "Local room closed & wiped." else "Left local group & wiped.")
        } else {
            teardownOnlineSocket(sendBye = true)
            wipeAllRamState()
            showStatus("Disconnected. Messages wiped from RAM.")
        }
    }

    private fun wipeAllRamState() {
        viewingPhotoMessageId = null
        viewingPhotoBitmap = null
        qrDialogPayload = null
        isPairingQrActive = false
        activeDirectContact = null
        contactBeingRenamed = null
        autoPingOnDirectOpen = false
        pendingPairAckToSend = false
        isInChatRoom = false
        isOfflineHost = false
        isOfflineRoomOpen = false
        isOfflineDiscovering = false
        offlineConnectingToName = null
        localTypingSent = false
        onlineTotalCount = 1
        activeOnlineRoomCode = ""
        activeOnlinePasskey = ""
        activeRoomHash = ""
        onlineKnownMembers.clear()
        offlineConnectedPeers.clear()
        offlineDiscoveredRooms.clear()
        offlineMemberLabels.clear()
        typingPeers.clear()
        pendingAuthQueue.clear()
        messages.clear()
    }

    // =========================================================================
    // OFFLINE NEARBY GROUP ENGINE
    // =========================================================================

    private fun startHostingOfflineGroup() {
        if (!verifyOfflineReady()) return
        requestNotificationPermissionIfNeeded()
        val alias = cleanAlias()
        val chosenRoom = offlineRoomNameInput.trim().replace("|", "_").ifBlank { "$alias's Room" }

        activeChatMode = TransportMode.OFFLINE
        isOfflineHost = true
        activeRoomName = chosenRoom
        offlineConnectedPeers.clear()
        typingPeers.clear()
        messages.clear()
        offlineMemberLabels.clear()
        offlineMemberLabels.add("$alias (Host)")
        messages.add(ChatMessage(sender = "", text = "Local room '$chosenRoom' opened • RAM only", isMe = false, isSystem = true))
        isInChatRoom = true
        SecrexKeepAliveService.start(this)
        startOfflineAdvertising()
    }

    private fun startOfflineAdvertising() {
        val options = AdvertisingOptions.Builder().setStrategy(offlineStrategy).build()
        Nearby.getConnectionsClient(this)
            .startAdvertising(activeRoomName, SERVICE_ID, offlineConnectionCallback, options)
            .addOnSuccessListener { isOfflineRoomOpen = true }
            .addOnFailureListener { err ->
                isOfflineRoomOpen = false
                showStatus("Could not broadcast local room: ${err.localizedMessage ?: "Check radios"}")
            }
    }

    private fun toggleOfflineRoomOpenState() {
        if (!isOfflineHost) return
        if (isOfflineRoomOpen) {
            Nearby.getConnectionsClient(this).stopAdvertising()
            isOfflineRoomOpen = false
            showStatus("Room locked. No new local phones can join.")
        } else {
            if (!verifyOfflineReady()) return
            startOfflineAdvertising()
            showStatus("Room reopened for local members.")
        }
    }

    private fun startScanningOfflineGroups() {
        if (!verifyOfflineReady()) return
        cleanAlias()
        isOfflineHost = false
        isOfflineDiscovering = true
        offlineDiscoveredRooms.clear()
        val options = DiscoveryOptions.Builder().setStrategy(offlineStrategy).build()
        Nearby.getConnectionsClient(this)
            .startDiscovery(SERVICE_ID, offlineDiscoveryCallback, options)
            .addOnFailureListener { err ->
                isOfflineDiscovering = false
                showStatus("Could not scan: ${err.localizedMessage ?: "Check radios"}")
            }
    }

    private fun stopOfflineDiscoveryOnly() {
        try { Nearby.getConnectionsClient(this).stopDiscovery() } catch (_: Exception) {}
        isOfflineDiscovering = false
        offlineConnectingToName = null
        offlineDiscoveredRooms.clear()
    }

    private fun requestJoinOfflineRoom(endpointId: String, roomLabel: String) {
        requestNotificationPermissionIfNeeded()
        val alias = cleanAlias()
        Nearby.getConnectionsClient(this).stopDiscovery()
        isOfflineDiscovering = false
        offlineConnectingToName = roomLabel
        activeRoomName = roomLabel

        Nearby.getConnectionsClient(this)
            .requestConnection(alias, endpointId, offlineConnectionCallback)
            .addOnFailureListener { err ->
                offlineConnectingToName = null
                showStatus("Join failed: ${err.localizedMessage ?: "Retry"}")
            }
    }

    private fun acceptOfflineConnection(pending: PendingAuth) {
        val idx = pendingAuthQueue.indexOfFirst { it.endpointId == pending.endpointId }
        if (idx >= 0) pendingAuthQueue[idx] = pending.copy(acceptedByMe = true)
        Nearby.getConnectionsClient(this)
            .acceptConnection(pending.endpointId, offlinePayloadCallback)
            .addOnFailureListener {
                pendingAuthQueue.removeAll { it.endpointId == pending.endpointId }
                showStatus("Failed to accept connection.")
            }
    }

    private fun rejectOfflineConnection(pending: PendingAuth) {
        Nearby.getConnectionsClient(this).rejectConnection(pending.endpointId)
        pendingAuthQueue.removeAll { it.endpointId == pending.endpointId }
        if (!isOfflineHost) offlineConnectingToName = null
    }

    private fun kickOfflineMember(endpointId: String, memberName: String) {
        if (!isOfflineHost) return
        Nearby.getConnectionsClient(this).disconnectFromEndpoint(endpointId)
        handleOfflineMemberDeparture(endpointId, "$memberName was removed by Host")
    }

    private fun broadcastOfflineRosterAndSystem(notice: String) {
        if (!isOfflineHost) return
        val roster = listOf("$myUsername (Host)") + offlineConnectedPeers.values.toList()
        offlineMemberLabels.clear()
        offlineMemberLabels.addAll(roster)
        val ids = offlineConnectedPeers.keys.toList()
        sendOfflineFrameToEndpoints(ids, "$FRAME_MEMBERS|${roster.joinToString(",")}")
        sendOfflineFrameToEndpoints(ids, "$FRAME_SYS|$notice")
        messages.add(ChatMessage(sender = "", text = notice, isMe = false, isSystem = true))
    }

    private fun sendOfflineFrameToEndpoints(endpointIds: List<String>, frame: String) {
        if (endpointIds.isEmpty()) return
        val bytes = frame.toByteArray(Charsets.UTF_8)
        val client = Nearby.getConnectionsClient(this)
        endpointIds.forEach { id -> client.sendPayload(id, Payload.fromBytes(bytes)) }
    }

    private fun handleOfflineMemberDeparture(endpointId: String, customNotice: String? = null) {
        val departedName = offlineConnectedPeers.remove(endpointId) ?: return
        typingPeers.remove(departedName)
        sendOfflineFrameToEndpoints(offlineConnectedPeers.keys.toList(), "$FRAME_TYPE_OFF|$departedName")
        broadcastOfflineRosterAndSystem(customNotice ?: "$departedName left the group")
    }

    private val offlineDiscoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) { offlineDiscoveredRooms[endpointId] = info.endpointName }
        override fun onEndpointLost(endpointId: String) { offlineDiscoveredRooms.remove(endpointId) }
    }

    private val offlineConnectionCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) {
            offlineConnectingToName = null
            pendingAuthQueue.removeAll { it.endpointId == endpointId }
            pendingAuthQueue.add(PendingAuth(endpointId, info.endpointName, info.authenticationDigits))
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            offlineConnectingToName = null
            val pending = pendingAuthQueue.firstOrNull { it.endpointId == endpointId }
            pendingAuthQueue.removeAll { it.endpointId == endpointId }

            if (result.status.isSuccess) {
                val peerName = pending?.endpointName ?: endpointId
                offlineConnectedPeers[endpointId] = peerName
                if (isOfflineHost) {
                    sendOfflineFrameToEndpoints(listOf(endpointId), "$FRAME_ROOM|$activeRoomName")
                    broadcastOfflineRosterAndSystem("$peerName joined the group")
                } else {
                    activeChatMode = TransportMode.OFFLINE
                    activeRoomName = peerName
                    isInChatRoom = true
                    SecrexKeepAliveService.start(this@MainActivity)
                    typingPeers.clear()
                    messages.clear()
                    messages.add(ChatMessage(sender = "", text = "Connected to '$activeRoomName' • RAM only", isMe = false, isSystem = true))
                }
            } else {
                showStatus("Connection declined or timed out.")
            }
        }

        override fun onDisconnected(endpointId: String) {
            pendingAuthQueue.removeAll { it.endpointId == endpointId }
            if (isOfflineHost) {
                handleOfflineMemberDeparture(endpointId)
            } else if (offlineConnectedPeers.containsKey(endpointId)) {
                SecrexKeepAliveService.stop(this@MainActivity)
                wipeAllRamState()
                showStatus("Host closed the local room. Chat wiped.")
            }
        }
    }

    private val offlinePayloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            if (payload.type != Payload.Type.BYTES) return
            val raw = payload.asBytes()?.toString(Charsets.UTF_8) ?: return
            val parts = raw.split("|", limit = 4)
            val type = parts.firstOrNull() ?: return

            when (type) {
                FRAME_MSG -> {
                    val sender = if (isOfflineHost) offlineConnectedPeers[endpointId] ?: parts.getOrElse(1) { endpointId } else parts.getOrElse(1) { "Peer" }
                    val ttl = if (parts.size >= 4) parts[2].toIntOrNull() ?: 0 else 0
                    val body = if (parts.size >= 4) parts[3] else parts.getOrElse(2) { "" }
                    typingPeers.remove(sender)
                    val expiresAt = if (ttl > 0) System.currentTimeMillis() + ttl * 1000L else null
                    messages.add(ChatMessage(sender = sender, text = body, isMe = false, expiresAtMillis = expiresAt))
                    if (isOfflineHost) sendOfflineFrameToEndpoints(offlineConnectedPeers.keys.filter { it != endpointId }, "$FRAME_MSG|$sender|$ttl|$body")
                }
                FRAME_PHOTO -> {
                    val sender = if (isOfflineHost) offlineConnectedPeers[endpointId] ?: parts.getOrElse(1) { endpointId } else parts.getOrElse(1) { "Peer" }
                    val ttl = parts.getOrElse(2) { "0" }.toIntOrNull() ?: 0
                    val b64 = parts.getOrElse(3) { return }
                    typingPeers.remove(sender)
                    val expiresAt = if (ttl > 0) System.currentTimeMillis() + ttl * 1000L else null
                    messages.add(ChatMessage(sender = sender, text = "View-Once Photo • Tap to reveal", isMe = false, expiresAtMillis = expiresAt, photoBase64 = b64, isPhotoCard = true))
                    if (isOfflineHost) sendOfflineFrameToEndpoints(offlineConnectedPeers.keys.filter { it != endpointId }, "$FRAME_PHOTO|$sender|$ttl|$b64")
                }
                FRAME_TYPE_ON -> {
                    val typer = if (isOfflineHost) offlineConnectedPeers[endpointId] ?: parts.getOrElse(1) { return } else parts.getOrElse(1) { return }
                    typingPeers[typer] = true
                    if (isOfflineHost) sendOfflineFrameToEndpoints(offlineConnectedPeers.keys.filter { it != endpointId }, "$FRAME_TYPE_ON|$typer")
                }
                FRAME_TYPE_OFF -> {
                    val typer = if (isOfflineHost) offlineConnectedPeers[endpointId] ?: parts.getOrElse(1) { return } else parts.getOrElse(1) { return }
                    typingPeers.remove(typer)
                    if (isOfflineHost) sendOfflineFrameToEndpoints(offlineConnectedPeers.keys.filter { it != endpointId }, "$FRAME_TYPE_OFF|$typer")
                }
                FRAME_NUKE -> {
                    val initiator = if (isOfflineHost) offlineConnectedPeers[endpointId] ?: parts.getOrElse(1) { "Member" } else parts.getOrElse(1) { "Member" }
                    closeAndShredViewingPhoto()
                    typingPeers.clear()
                    messages.clear()
                    messages.add(ChatMessage(sender = "", text = "$initiator wiped local chat from RAM", isMe = false, isSystem = true))
                    if (isOfflineHost) sendOfflineFrameToEndpoints(offlineConnectedPeers.keys.filter { it != endpointId }, "$FRAME_NUKE|$initiator")
                }
                FRAME_SYS -> messages.add(ChatMessage(sender = "", text = parts.getOrElse(1) { return }, isMe = false, isSystem = true))
                FRAME_MEMBERS -> {
                    val csv = parts.getOrElse(1) { "" }
                    offlineMemberLabels.clear()
                    if (csv.isNotBlank()) offlineMemberLabels.addAll(csv.split(","))
                }
                FRAME_ROOM -> {
                    val title = parts.getOrElse(1) { "" }
                    if (title.isNotBlank()) activeRoomName = title
                }
            }
        }

        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) {}
    }

    // === HELPERS ===

    private fun cleanAlias(): String {
        val cleaned = myUsername.trim().replace("|", "_").replace(",", "_").ifBlank { generateCodename() }
        myUsername = cleaned
        DirectVault.saveMyAlias(this, cleaned)
        return cleaned
    }

    private fun copyOnlineInvite(roomCode: String, passkey: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Secrex Invite", "Secrex Encrypted Room\nRoom Code: $roomCode\nPasskey: $passkey"))
        showStatus("Invite copied.")
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun verifyOfflineReady(): Boolean {
        permissionsGranted = hasAllOfflinePermissions()
        refreshRadioStatus()
        if (!permissionsGranted) {
            requestMissingOfflinePermissions()
            return false
        }
        if (!isBluetoothOn || !isWifiOn || !isLocationOn) {
            showStatus("Enable Bluetooth, Wi-Fi, and Location first.")
            return false
        }
        return true
    }

    private fun requiredOfflinePermissions(): Array<String> {
        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_ADVERTISE,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.NEARBY_WIFI_DEVICES,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_ADVERTISE,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
            else -> arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    private fun hasAllOfflinePermissions(): Boolean {
        return requiredOfflinePermissions().all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestMissingOfflinePermissions() {
        permissionLauncher.launch(requiredOfflinePermissions())
    }

    private fun refreshRadioStatus() {
        val btManager = getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        isBluetoothOn = btManager?.adapter?.isEnabled == true

        val wifiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        isWifiOn = wifiManager?.isWifiEnabled == true

        val locManager = getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        isLocationOn = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            locManager?.isLocationEnabled == true
        } else {
            @Suppress("DEPRECATION")
            locManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true ||
                    locManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true
        }
    }

    private fun openSettings(action: String) {
        try { startActivity(Intent(action)) } catch (_: Exception) { startActivity(Intent(Settings.ACTION_SETTINGS)) }
    }

    private fun showStatus(message: String) {
        statusEvent = System.currentTimeMillis() to message
    }

    private fun senderColorFor(name: String): Color {
        return SenderColors[abs(name.hashCode()) % SenderColors.size]
    }

    private fun generateCodename(): String {
        val prefixes = listOf("Ghost", "Cipher", "Shadow", "Phantom", "Nova", "Vortex", "Echo")
        return "${prefixes.random()}_${(100..999).random()}"
    }
}