package com.example.secrexapplication

import android.Manifest
import android.bluetooth.BluetoothManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Base64
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import kotlinx.coroutines.delay
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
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

// === STEALTH COLOR PALETTE ===
private val BgDark = Color(0xFF0A0E14)
private val SurfaceDark = Color(0xFF131922)
private val SurfaceElevated = Color(0xFF1B2430)
private val BorderSubtle = Color(0xFF263242)
private val AccentEmerald = Color(0xFF00E676)
private val AccentEmeraldDark = Color(0xFF003D20)
private val AccentCyan = Color(0xFF38BDF8)
private val AccentCyanDark = Color(0xFF0B2C3D)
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
enum class TransportMode { ONLINE, OFFLINE }

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: String,
    val text: String,
    val isMe: Boolean,
    val isSystem: Boolean = false,
    val timestamp: String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
)

data class PendingAuth(
    val endpointId: String,
    val endpointName: String,
    val authDigits: String,
    val acceptedByMe: Boolean = false
)

// === ON-DEVICE AES-256-GCM CRYPTO (NEVER SENDS KEYS TO SERVER) ===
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

    fun randomRoomCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..6).map { chars[secureRandom.nextInt(chars.length)] }.joinToString("")
    }

    fun randomPasskey(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..8).map { chars[secureRandom.nextInt(chars.length)] }.joinToString("")
    }
}

class MainActivity : ComponentActivity() {

    private companion object {

        const val DEFAULT_RELAY_URL = "https://secrex-relay.onrender.com/"

        const val SERVICE_ID = "com.example.secrexapplication"
        const val FRAME_MSG = "MSG"
        const val FRAME_TYPE_ON = "TYPE_ON"
        const val FRAME_TYPE_OFF = "TYPE_OFF"
        const val FRAME_NUKE = "NUKE"
        const val FRAME_SYS = "SYS"
        const val FRAME_MEMBERS = "MEMBERS"
        const val FRAME_ROOM = "ROOM"
        const val FRAME_HELLO = "HELLO"
        const val FRAME_PONG = "PONG"
        const val FRAME_BYE = "BYE"
        const val MAX_TEXT_BYTES = 30_000
    }

    private val offlineStrategy = Strategy.P2P_STAR

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(45, TimeUnit.SECONDS) // Allows free-tier cold start wakeup
            .readTimeout(0, TimeUnit.MILLISECONDS)
            .pingInterval(25, TimeUnit.SECONDS)
            .build()
    }

    // === SHARED RAM-ONLY STATE ===
    private var selectedMode by mutableStateOf(TransportMode.ONLINE)
    private var activeChatMode by mutableStateOf(TransportMode.ONLINE)
    private var isInChatRoom by mutableStateOf(false)
    private var myUsername by mutableStateOf(generateCodename())
    private var activeRoomName by mutableStateOf("Secrex Room")
    private val messages = mutableStateListOf<ChatMessage>()
    private val typingPeers = mutableStateMapOf<String, Boolean>()
    private var localTypingSent = false
    private var statusEvent by mutableStateOf<Pair<Long, String>?>(null)

    // === ONLINE E2EE RELAY STATE ===
    private var relayUrlInput by mutableStateOf(DEFAULT_RELAY_URL)
    private var onlineRoomCodeInput by mutableStateOf(SecrexCrypto.randomRoomCode())
    private var onlinePasskeyInput by mutableStateOf(SecrexCrypto.randomPasskey())
    private var isOnlineConnecting by mutableStateOf(false)
    private var isOnlineConnected by mutableStateOf(false)
    private var onlineTotalCount by mutableIntStateOf(1)
    private val onlineKnownMembers = mutableStateListOf<String>()
    private var activeOnlineSocket: WebSocket? = null
    @Volatile
    private var activeAesKey: SecretKeySpec? = null
    private var activeOnlineRoomCode = ""
    private var activeOnlinePasskey = ""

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

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        permissionsGranted = results.values.all { it } || hasAllOfflinePermissions()
        if (!permissionsGranted) {
            showStatus("Nearby & Location permissions are required for Offline Mode.")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Block screenshots, screen recording, and Recent Apps previews
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        permissionsGranted = hasAllOfflinePermissions()
        refreshRadioStatus()

        setContent {
            MaterialTheme(colorScheme = SecrexColorScheme) {
                SecrexApp()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        permissionsGranted = hasAllOfflinePermissions()
        refreshRadioStatus()
    }

    override fun onDestroy() {
        super.onDestroy()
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
    }

    // === LOBBY SCREEN ===
    @Composable
    private fun LobbyScreen() {
        val isBusy = isOnlineConnecting || isOfflineDiscovering || offlineConnectingToName != null

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Top Brand Header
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
                            .background(if (selectedMode == TransportMode.ONLINE) AccentCyanDark else AccentEmeraldDark)
                            .border(
                                1.dp,
                                (if (selectedMode == TransportMode.ONLINE) AccentCyan else AccentEmerald).copy(alpha = 0.45f),
                                RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Secrex",
                            tint = if (selectedMode == TransportMode.ONLINE) AccentCyan else AccentEmerald,
                            modifier = Modifier.size(20.dp)
                        )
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
                            text = if (selectedMode == TransportMode.ONLINE) {
                                "ONLINE E2EE • ZERO LOGS"
                            } else {
                                "OFFLINE MESH • RAM ONLY"
                            },
                            color = TextSecondary,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp
                        )
                    }
                }

                val (pillText, pillColor) = when {
                    isOnlineConnecting -> "LINKING" to WarnAmber
                    offlineConnectingToName != null -> "PAIRING" to WarnAmber
                    isOfflineDiscovering -> "SCANNING" to AccentCyan
                    selectedMode == TransportMode.ONLINE -> "INTERNET" to AccentCyan
                    else -> "LOCAL" to AccentEmerald
                }
                StatusPill(text = pillText, color = pillColor)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Mode Switcher: ONLINE E2EE vs OFFLINE MESH
            Surface(
                color = SurfaceDark,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    ModeTabButton(
                        title = "Online E2EE",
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
                        title = "Offline Local",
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

            Spacer(modifier = Modifier.height(16.dp))

            // Shared Stealth Alias Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceDark,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "TEMPORARY ALIAS",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = myUsername,
                            onValueChange = { if (it.length <= 20) myUsername = it },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            enabled = !isBusy,
                            placeholder = { Text("Enter stealth alias...", color = TextSecondary) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = if (selectedMode == TransportMode.ONLINE) AccentCyan else AccentEmerald
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = stealthFieldColors()
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = { myUsername = generateCodename() },
                            enabled = !isBusy,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceElevated)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Random Alias",
                                tint = if (!isBusy) AccentCyan else TextSecondary.copy(alpha = 0.4f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (selectedMode == TransportMode.ONLINE) {
                OnlineLobbySection()
            } else {
                OfflineLobbySection()
            }
        }
    }

    // === ONLINE E2EE LOBBY SECTION ===
    @Composable
    private fun OnlineLobbySection() {
        var showServerConfig by remember {
            mutableStateOf(relayUrlInput.contains("YOUR-RELAY-APP"))
        }

        // Room Code + Secret Passkey Card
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
                    Text(
                        text = "ENCRYPTED INTERNET ROOM",
                        color = AccentCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = "Generate New",
                        color = AccentEmerald,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = !isOnlineConnecting) {
                                onlineRoomCodeInput = SecrexCrypto.randomRoomCode()
                                onlinePasskeyInput = SecrexCrypto.randomPasskey()
                                showStatus("Fresh Room Code & Passkey generated.")
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "ROOM CODE (HASHED BEFORE SENDING)",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp
                )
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

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "SECRET PASSKEY (NEVER LEAVES YOUR PHONE)",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = onlinePasskeyInput,
                    onValueChange = { if (it.length <= 32) onlinePasskeyInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !isOnlineConnecting,
                    placeholder = { Text("Shared secret passphrase", color = TextSecondary) },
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
                        text = if (showServerConfig) "Hide Relay Server URL" else "Relay Server Settings",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showServerConfig = !showServerConfig }
                            .padding(vertical = 4.dp)
                    )

                    Text(
                        text = "Copy Invite",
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

                if (showServerConfig) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "RELAY SERVER URL (WSS://)",
                        color = WarnAmber,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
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

        Spacer(modifier = Modifier.height(16.dp))

        if (isOnlineConnecting) {
            Surface(
                color = SurfaceDark,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = AccentCyan, strokeWidth = 3.dp)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Deriving AES-256 key & linking...",
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Free servers can take 20–30 seconds on first wake-up.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    TextButton(onClick = { cancelOnlineConnect() }) {
                        Text("Cancel", color = DangerRed)
                    }
                }
            }
        } else {
            Button(
                onClick = { connectOnlineRoom() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentCyan,
                    contentColor = Color(0xFF061B26)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Enter Encrypted Room", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            color = SurfaceDark,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Online Zero-Trace Guarantee",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                PrivacyFeatureRow("AES-256-GCM encrypted before leaving your phone")
                PrivacyFeatureRow("Server sees only hashed room IDs & unreadable gibberish")
                PrivacyFeatureRow("Works for 1-to-1 & Groups on Jio/Airtel 4G/5G/Wi-Fi")
                PrivacyFeatureRow("Zero accounts, zero DB, peers never see your IP")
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
                Text(
                    text = "LOCAL GROUP ROOM NAME (FOR HOSTING)",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp
                )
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

        Spacer(modifier = Modifier.height(16.dp))

        if (!isBusy) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { startHostingOfflineGroup() },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentEmerald,
                        contentColor = Color(0xFF041C0F)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Host Local", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                OutlinedButton(
                    onClick = { startScanningOfflineGroups() },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, AccentCyan),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentCyan)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Join Local", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        } else {
            Button(
                onClick = { stopOfflineDiscoveryOnly() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DangerRedBg,
                    contentColor = DangerRed
                ),
                border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cancel Scan", fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when {
            offlineConnectingToName != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = WarnAmber, strokeWidth = 3.dp)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Connecting to $offlineConnectingToName...", color = TextPrimary)
                }
            }

            isOfflineDiscovering -> {
                Text(
                    text = "NEARBY ROOMS (${offlineDiscoveredRooms.size})",
                    color = AccentCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (offlineDiscoveredRooms.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        RadarPulse(color = AccentCyan)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Scanning nearby phones...", color = TextPrimary, fontSize = 14.sp)
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        offlineDiscoveredRooms.toList().forEach { (id, name) ->
                            DiscoveredRoomCard(
                                endpointId = id,
                                roomLabel = name,
                                onClick = { requestJoinOfflineRoom(id, name) }
                            )
                        }
                    }
                }
            }
        }
    }

    // === UNIFIED CHAT SCREEN (ONLINE E2EE + OFFLINE GROUP) ===
    @Composable
    private fun ChatScreen() {
        var inputText by remember { mutableStateOf("") }
        var showNukeConfirm by remember { mutableStateOf(false) }
        var showMembersDialog by remember { mutableStateOf(false) }
        val listState = rememberLazyListState()

        val isOnline = activeChatMode == TransportMode.ONLINE
        val activeTypers = typingPeers.filterValues { it }.keys.toList()
        val totalOnline = if (isOnline) {
            onlineTotalCount
        } else {
            if (isOfflineHost) offlineConnectedPeers.size + 1 else offlineMemberLabels.size.coerceAtLeast(2)
        }
        val canSendNow = if (isOnline) isOnlineConnected else offlineConnectedPeers.isNotEmpty()

        LaunchedEffect(messages.size) {
            if (messages.isNotEmpty()) {
                listState.animateScrollToItem(messages.size - 1)
            }
        }

        // Live typing indicator debounce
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
            // Top Bar
            Surface(
                color = SurfaceDark,
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val accent = if (isOnline) AccentCyan else AccentEmerald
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
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (isOnline) AccentCyanDark else AccentEmeraldDark)
                                .border(1.5.dp, accent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = activeRoomName.take(1).uppercase(),
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = if (isOnline) "Room $activeOnlineRoomCode" else activeRoomName,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val subtitleText = when {
                                activeTypers.size == 1 -> "${activeTypers.first()} is typing..."
                                activeTypers.size > 1 -> "${activeTypers.take(2).joinToString(", ")} are typing..."
                                isOnline && totalOnline <= 1 -> "Online E2EE • Waiting for peer (Tap for invite)"
                                isOnline -> "Online E2EE • $totalOnline in room"
                                isOfflineHost && offlineConnectedPeers.isEmpty() -> "Local Host • Waiting for members..."
                                else -> "Offline • $totalOnline online"
                            }
                            val subtitleColor = when {
                                activeTypers.isNotEmpty() -> AccentCyan
                                (isOnline && totalOnline <= 1) || (!isOnline && isOfflineHost && offlineConnectedPeers.isEmpty()) -> WarnAmber
                                else -> accent
                            }
                            Text(
                                text = subtitleText,
                                color = subtitleColor,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (!isOnline && isOfflineHost) {
                        Spacer(modifier = Modifier.width(4.dp))
                        StatusPill(
                            text = if (isOfflineRoomOpen) "OPEN" else "LOCKED",
                            color = if (isOfflineRoomOpen) AccentEmerald else WarnAmber,
                            onClick = { toggleOfflineRoomOpenState() }
                        )
                    }

                    IconButton(onClick = { showNukeConfirm = true }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Wipe Chat",
                            tint = WarnAmber
                        )
                    }

                    IconButton(onClick = { leaveActiveChat() }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Leave",
                            tint = DangerRed
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(BorderSubtle)
            )

            // Waiting state for Offline Host before first member joins
            if (!isOnline && isOfflineHost && offlineConnectedPeers.isEmpty() && messages.size <= 1) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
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
                    Text(
                        text = "Ask nearby phones to switch to Offline Local → Join Local.",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        if (msg.isSystem) {
                            SystemBanner(msg.text)
                        } else {
                            ChatBubble(msg)
                        }
                    }
                }
            }

            // Message Input Bar
            Surface(
                color = SurfaceDark,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        modifier = Modifier.weight(1f),
                        maxLines = 4,
                        enabled = canSendNow,
                        placeholder = {
                            Text(
                                text = if (canSendNow) "Encrypted message..." else "Waiting for connection...",
                                color = TextSecondary
                            )
                        },
                        shape = RoundedCornerShape(24.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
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
                    val btnColor = if (isOnline) AccentCyan else AccentEmerald
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (sendEnabled) btnColor else SurfaceElevated)
                            .clickable(enabled = sendEnabled) {
                                sendChatMessage(inputText.trim())
                                inputText = ""
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = if (sendEnabled) BgDark else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        if (showMembersDialog) {
            RoomInfoAndMembersDialog(isOnline = isOnline, onDismiss = { showMembersDialog = false })
        }

        if (showNukeConfirm) {
            AlertDialog(
                onDismissRequest = { showNukeConfirm = false },
                containerColor = SurfaceDark,
                titleContentColor = TextPrimary,
                textContentColor = TextSecondary,
                title = { Text("Wipe Chat History?", fontWeight = FontWeight.Bold) },
                text = { Text("Immediately erases all messages from RAM on every phone in this room.") },
                confirmButton = {
                    Button(
                        onClick = {
                            showNukeConfirm = false
                            nukeRoomChat()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed, contentColor = Color.White)
                    ) {
                        Text("Wipe Everyone")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showNukeConfirm = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                }
            )
        }
    }

    // === SHARED DIALOGS & REUSABLE COMPONENTS ===

    @Composable
    private fun RoomInfoAndMembersDialog(isOnline: Boolean, onDismiss: () -> Unit) {
        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = SurfaceDark,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = {
                Text(
                    text = if (isOnline) "Online E2EE Room" else "Local Room Members",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isOnline) {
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
                        Button(
                            onClick = { copyOnlineInvite(activeOnlineRoomCode, activeOnlinePasskey) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = BgDark)
                        ) {
                            Text("Copy Invite Details", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Devices in room: $onlineTotalCount", color = TextSecondary, fontSize = 12.sp)
                        MemberRow(name = "$myUsername (You)", accent = AccentCyan, onKick = null)
                        onlineKnownMembers.forEach { alias ->
                            MemberRow(name = alias, accent = senderColorFor(alias), onKick = null)
                        }
                    } else if (isOfflineHost) {
                        MemberRow(name = "$myUsername (Host • You)", accent = AccentEmerald, onKick = null)
                        offlineConnectedPeers.toList().forEach { (id, peerName) ->
                            MemberRow(
                                name = peerName,
                                accent = senderColorFor(peerName),
                                onKick = { kickOfflineMember(id, peerName) }
                            )
                        }
                    } else {
                        offlineMemberLabels.forEach { label ->
                            MemberRow(
                                name = label,
                                accent = if (label.contains("(Host)")) AccentEmerald else senderColorFor(label),
                                onKick = null
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismiss) {
                    Text("Close", color = AccentCyan)
                }
            }
        )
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
                .border(
                    width = if (selected) 1.dp else 0.dp,
                    color = if (selected) accent.copy(alpha = 0.5f) else Color.Transparent,
                    shape = RoundedCornerShape(10.dp)
                )
                .clickable(enabled = enabled, onClick = onClick)
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                color = if (selected) accent else TextSecondary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 13.sp
            )
        }
    }

    @Composable
    private fun MemberRow(name: String, accent: Color, onKick: (() -> Unit)?) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(BgDark)
                .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = name,
                color = TextPrimary,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (onKick != null) {
                Text(
                    text = "Remove",
                    color = DangerRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onKick)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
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
                        text = if (isOfflineHost) "${pending.endpointName} wants to join '$activeRoomName'."
                        else "Confirm you are joining '${pending.endpointName}'.",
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(BgDark)
                            .border(1.dp, AccentEmerald.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = spacedPin,
                            color = AccentEmerald,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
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
                ) {
                    Text(if (pending.acceptedByMe) "Accepted" else "Accept")
                }
            },
            dismissButton = {
                TextButton(onClick = { rejectOfflineConnection(pending) }) {
                    Text("Reject", color = DangerRed)
                }
            }
        )
    }

    @Composable
    private fun DiscoveredRoomCard(endpointId: String, roomLabel: String, onClick: () -> Unit) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onClick),
            color = SurfaceDark,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(SurfaceElevated)
                        .border(1.dp, AccentCyan.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(roomLabel.take(1).uppercase(), color = AccentCyan, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(roomLabel, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Text("Room ID: $endpointId", color = TextSecondary, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(AccentCyan.copy(alpha = 0.15f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("Join", color = AccentCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }

    @Composable
    private fun ChatBubble(msg: ChatMessage) {
        val alignment = if (msg.isMe) Alignment.End else Alignment.Start
        val bubbleColor = if (msg.isMe) BubbleMine else BubblePeer
        val bubbleShape = if (msg.isMe) {
            RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
        } else {
            RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
        }

        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = alignment) {
            Box(
                modifier = Modifier
                    .widthIn(max = 290.dp)
                    .clip(bubbleShape)
                    .background(bubbleColor)
                    .border(
                        1.dp,
                        if (msg.isMe) AccentEmerald.copy(alpha = 0.25f) else BorderSubtle,
                        bubbleShape
                    )
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Column {
                    if (!msg.isMe) {
                        Text(msg.sender, color = senderColorFor(msg.sender), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                    Text(msg.text, color = TextPrimary, fontSize = 15.sp, lineHeight = 20.sp)
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = msg.timestamp,
                        color = TextSecondary.copy(alpha = 0.8f),
                        fontSize = 10.sp,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }
    }

    @Composable
    private fun SystemBanner(text: String) {
        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(SurfaceElevated)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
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
            .padding(horizontal = 10.dp, vertical = 5.dp)

        Row(modifier = mod, verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(color))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
        }
    }

    @Composable
    private fun WarningCard(title: String, body: String, actionLabel: String, onAction: () -> Unit) {
        Surface(
            color = WarnAmberBg,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, WarnAmber.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, null, tint = WarnAmber, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(title, color = WarnAmber, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(body, color = TextPrimary, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = WarnAmber, contentColor = BgDark),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(actionLabel, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }

    @Composable
    private fun RadioHealthCard() {
        Surface(
            color = WarnAmberBg,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, WarnAmber.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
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
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(WarnAmber)
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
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
        val pulse1 by infiniteTransition.animateFloat(
            initialValue = 0.2f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
            label = "p1"
        )
        val pulse2 by infiniteTransition.animateFloat(
            initialValue = 0.2f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart, StartOffset(900)),
            label = "p2"
        )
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
    // ONLINE E2EE RELAY ENGINE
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

    private fun connectOnlineRoom() {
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

        val alias = cleanAlias()
        isOnlineConnecting = true
        activeOnlineRoomCode = roomCode
        activeOnlinePasskey = passkey

        // Derive AES-256 key on a background thread so UI stays silky smooth
        Thread {
            val aesKey = SecrexCrypto.deriveRoomKey(roomCode, passkey)
            val roomHash = SecrexCrypto.sha256Hex("secrex-room:$roomCode")
            activeAesKey = aesKey

            val request = try {
                Request.Builder().url(wsUrl).build()
            } catch (_: Exception) {
                runOnUiThread {
                    isOnlineConnecting = false
                    showStatus("Invalid Relay Server URL format.")
                }
                return@Thread
            }

            activeOnlineSocket = httpClient.newWebSocket(request, object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    // Send ONLY the SHA-256 hash of the room code to the relay
                    val joinJson = JSONObject()
                        .put("t", "JOIN")
                        .put("r", roomHash)
                        .toString()
                    webSocket.send(joinJson)

                    // Announce encrypted presence to peers holding the matching passkey
                    val helloEncrypted = SecrexCrypto.encrypt("$FRAME_HELLO|$alias", aesKey)
                    val helloJson = JSONObject()
                        .put("t", "RELAY")
                        .put("d", helloEncrypted)
                        .toString()
                    webSocket.send(helloJson)

                    runOnUiThread {
                        isOnlineConnecting = false
                        isOnlineConnected = true
                        activeChatMode = TransportMode.ONLINE
                        activeRoomName = "Room $roomCode"
                        onlineTotalCount = 1
                        onlineKnownMembers.clear()
                        typingPeers.clear()
                        messages.clear()
                        messages.add(
                            ChatMessage(
                                sender = "",
                                text = "AES-256-GCM tunnel active • Share Room $roomCode + Passkey",
                                isMe = false,
                                isSystem = true
                            )
                        )
                        isInChatRoom = true
                    }
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    val json = try {
                        JSONObject(text)
                    } catch (_: Exception) {
                        return
                    }
                    when (json.optString("t")) {
                        "COUNT" -> {
                            val count = json.optInt("n", 1)
                            runOnUiThread {
                                onlineTotalCount = count
                                if (count <= 1) {
                                    onlineKnownMembers.clear()
                                    typingPeers.clear()
                                }
                            }
                        }

                        "RELAY" -> {
                            val cipherB64 = json.optString("d", "")
                            val key = activeAesKey ?: return
                            val plain = SecrexCrypto.decryptOrNull(cipherB64, key)
                            runOnUiThread {
                                if (plain == null) {
                                    messages.add(
                                        ChatMessage(
                                            sender = "",
                                            text = "Blocked unreadable packet (a peer used a different passkey)",
                                            isMe = false,
                                            isSystem = true
                                        )
                                    )
                                } else {
                                    handleIncomingOnlinePlaintext(plain)
                                }
                            }
                        }
                    }
                }

                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                    runOnUiThread {
                        if (activeOnlineSocket == webSocket) {
                            handleOnlineDisconnect("Disconnected from relay. Chat wiped from RAM.")
                        }
                    }
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                    runOnUiThread {
                        if (activeOnlineSocket == webSocket || isOnlineConnecting) {
                            handleOnlineDisconnect("Connection failed: ${t.localizedMessage ?: "Check server URL & internet"}")
                        }
                    }
                }
            })
        }.start()
    }

    private fun cancelOnlineConnect() {
        teardownOnlineSocket(sendBye = false)
        isOnlineConnecting = false
        showStatus("Connection cancelled.")
    }

    private fun sendOnlineEncryptedFrame(plaintextFrame: String) {
        val socket = activeOnlineSocket ?: return
        val key = activeAesKey ?: return
        val encrypted = SecrexCrypto.encrypt(plaintextFrame, key)
        val envelope = JSONObject()
            .put("t", "RELAY")
            .put("d", encrypted)
            .toString()
        socket.send(envelope)
    }

    private fun handleIncomingOnlinePlaintext(plain: String) {
        val parts = plain.split("|", limit = 3)
        val type = parts.firstOrNull() ?: return

        when (type) {
            FRAME_MSG -> {
                val sender = parts.getOrElse(1) { "Peer" }
                val body = parts.getOrElse(2) { "" }
                if (!onlineKnownMembers.contains(sender)) onlineKnownMembers.add(sender)
                typingPeers.remove(sender)
                messages.add(ChatMessage(sender = sender, text = body, isMe = false))
            }

            FRAME_TYPE_ON -> {
                val typer = parts.getOrElse(1) { return }
                typingPeers[typer] = true
            }

            FRAME_TYPE_OFF -> {
                val typer = parts.getOrElse(1) { return }
                typingPeers.remove(typer)
            }

            FRAME_NUKE -> {
                val initiator = parts.getOrElse(1) { "Peer" }
                typingPeers.clear()
                messages.clear()
                messages.add(
                    ChatMessage(
                        sender = "",
                        text = "$initiator wiped room chat from RAM",
                        isMe = false,
                        isSystem = true
                    )
                )
            }

            FRAME_HELLO -> {
                val newcomer = parts.getOrElse(1) { return }
                if (!onlineKnownMembers.contains(newcomer)) {
                    onlineKnownMembers.add(newcomer)
                }
                messages.add(
                    ChatMessage(sender = "", text = "$newcomer joined the encrypted room", isMe = false, isSystem = true)
                )
                // Quietly reply with our alias so the newcomer populates their member list
                sendOnlineEncryptedFrame("$FRAME_PONG|$myUsername")
            }

            FRAME_PONG -> {
                val existingMember = parts.getOrElse(1) { return }
                if (!onlineKnownMembers.contains(existingMember)) {
                    onlineKnownMembers.add(existingMember)
                }
            }

            FRAME_BYE -> {
                val departed = parts.getOrElse(1) { return }
                onlineKnownMembers.remove(departed)
                typingPeers.remove(departed)
                messages.add(
                    ChatMessage(sender = "", text = "$departed left the room", isMe = false, isSystem = true)
                )
            }
        }
    }

    private fun teardownOnlineSocket(sendBye: Boolean) {
        if (sendBye && isOnlineConnected) {
            try {
                sendOnlineEncryptedFrame("$FRAME_BYE|$myUsername")
            } catch (_: Exception) {
            }
        }
        val socket = activeOnlineSocket
        activeOnlineSocket = null
        activeAesKey = null
        isOnlineConnected = false
        isOnlineConnecting = false
        try {
            socket?.close(1000, "Leaving room")
        } catch (_: Exception) {
        }
    }

    private fun handleOnlineDisconnect(notice: String) {
        val wasInRoom = isInChatRoom && activeChatMode == TransportMode.ONLINE
        teardownOnlineSocket(sendBye = false)
        if (wasInRoom) {
            wipeAllRamState()
        }
        showStatus(notice)
    }

    // =========================================================================
    // UNIFIED CHAT ACTIONS (ROUTES TO ONLINE OR OFFLINE)
    // =========================================================================

    private fun sendChatMessage(text: String) {
        val frame = "$FRAME_MSG|$myUsername|$text"
        if (frame.toByteArray(Charsets.UTF_8).size > MAX_TEXT_BYTES) {
            showStatus("Message exceeds packet size limit.")
            return
        }
        if (localTypingSent) {
            sendTypingState(false)
            localTypingSent = false
        }

        if (activeChatMode == TransportMode.ONLINE) {
            sendOnlineEncryptedFrame(frame)
        } else {
            sendOfflineFrameToEndpoints(offlineConnectedPeers.keys.toList(), frame)
        }
        messages.add(ChatMessage(sender = myUsername, text = text, isMe = true))
    }

    private fun sendTypingState(isTyping: Boolean) {
        val frame = "${if (isTyping) FRAME_TYPE_ON else FRAME_TYPE_OFF}|$myUsername"
        if (activeChatMode == TransportMode.ONLINE) {
            sendOnlineEncryptedFrame(frame)
        } else {
            sendOfflineFrameToEndpoints(offlineConnectedPeers.keys.toList(), frame)
        }
    }

    private fun nukeRoomChat() {
        val frame = "$FRAME_NUKE|$myUsername"
        if (activeChatMode == TransportMode.ONLINE) {
            sendOnlineEncryptedFrame(frame)
        } else {
            sendOfflineFrameToEndpoints(offlineConnectedPeers.keys.toList(), frame)
        }
        typingPeers.clear()
        messages.clear()
        messages.add(
            ChatMessage(sender = "", text = "You wiped chat history from RAM on all devices", isMe = false, isSystem = true)
        )
    }

    private fun leaveActiveChat() {
        if (activeChatMode == TransportMode.ONLINE) {
            teardownOnlineSocket(sendBye = true)
            wipeAllRamState()
            showStatus("Disconnected. Keys & chat wiped from RAM.")
        } else {
            Nearby.getConnectionsClient(this).apply {
                stopAdvertising()
                stopDiscovery()
                stopAllEndpoints()
            }
            val wasHost = isOfflineHost
            wipeAllRamState()
            showStatus(if (wasHost) "Local room closed & wiped." else "Left local group & wiped.")
        }
    }

    private fun wipeAllRamState() {
        isInChatRoom = false
        isOfflineHost = false
        isOfflineRoomOpen = false
        isOfflineDiscovering = false
        offlineConnectingToName = null
        localTypingSent = false
        onlineTotalCount = 1
        activeOnlineRoomCode = ""
        activeOnlinePasskey = ""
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
        messages.add(
            ChatMessage(sender = "", text = "Local room '$chosenRoom' opened • RAM only", isMe = false, isSystem = true)
        )
        isInChatRoom = true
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
        try {
            Nearby.getConnectionsClient(this).stopDiscovery()
        } catch (_: Exception) {
        }
        isOfflineDiscovering = false
        offlineConnectingToName = null
        offlineDiscoveredRooms.clear()
    }

    private fun requestJoinOfflineRoom(endpointId: String, roomLabel: String) {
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
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            offlineDiscoveredRooms[endpointId] = info.endpointName
        }

        override fun onEndpointLost(endpointId: String) {
            offlineDiscoveredRooms.remove(endpointId)
        }
    }

    private val offlineConnectionCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) {
            offlineConnectingToName = null
            pendingAuthQueue.removeAll { it.endpointId == endpointId }
            pendingAuthQueue.add(
                PendingAuth(endpointId, info.endpointName, info.authenticationDigits)
            )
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
                    typingPeers.clear()
                    messages.clear()
                    messages.add(
                        ChatMessage(sender = "", text = "Connected to '$activeRoomName' • RAM only", isMe = false, isSystem = true)
                    )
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
                wipeAllRamState()
                showStatus("Host closed the local room. Chat wiped.")
            }
        }
    }

    private val offlinePayloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            if (payload.type != Payload.Type.BYTES) return
            val raw = payload.asBytes()?.toString(Charsets.UTF_8) ?: return
            val parts = raw.split("|", limit = 3)
            val type = parts.firstOrNull() ?: return

            when (type) {
                FRAME_MSG -> {
                    val sender = if (isOfflineHost) offlineConnectedPeers[endpointId] ?: parts.getOrElse(1) { endpointId }
                    else parts.getOrElse(1) { "Peer" }
                    val body = parts.getOrElse(2) { "" }
                    typingPeers.remove(sender)
                    messages.add(ChatMessage(sender = sender, text = body, isMe = false))
                    if (isOfflineHost) {
                        sendOfflineFrameToEndpoints(offlineConnectedPeers.keys.filter { it != endpointId }, "$FRAME_MSG|$sender|$body")
                    }
                }

                FRAME_TYPE_ON -> {
                    val typer = if (isOfflineHost) offlineConnectedPeers[endpointId] ?: parts.getOrElse(1) { return }
                    else parts.getOrElse(1) { return }
                    typingPeers[typer] = true
                    if (isOfflineHost) {
                        sendOfflineFrameToEndpoints(offlineConnectedPeers.keys.filter { it != endpointId }, "$FRAME_TYPE_ON|$typer")
                    }
                }

                FRAME_TYPE_OFF -> {
                    val typer = if (isOfflineHost) offlineConnectedPeers[endpointId] ?: parts.getOrElse(1) { return }
                    else parts.getOrElse(1) { return }
                    typingPeers.remove(typer)
                    if (isOfflineHost) {
                        sendOfflineFrameToEndpoints(offlineConnectedPeers.keys.filter { it != endpointId }, "$FRAME_TYPE_OFF|$typer")
                    }
                }

                FRAME_NUKE -> {
                    val initiator = if (isOfflineHost) offlineConnectedPeers[endpointId] ?: parts.getOrElse(1) { "Member" }
                    else parts.getOrElse(1) { "Member" }
                    typingPeers.clear()
                    messages.clear()
                    messages.add(ChatMessage(sender = "", text = "$initiator wiped local chat from RAM", isMe = false, isSystem = true))
                    if (isOfflineHost) {
                        sendOfflineFrameToEndpoints(offlineConnectedPeers.keys.filter { it != endpointId }, "$FRAME_NUKE|$initiator")
                    }
                }

                FRAME_SYS -> {
                    val notice = parts.getOrElse(1) { return }
                    messages.add(ChatMessage(sender = "", text = notice, isMe = false, isSystem = true))
                }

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
        return cleaned
    }

    private fun copyOnlineInvite(roomCode: String, passkey: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val text = "Secrex Encrypted Room\nRoom Code: $roomCode\nPasskey: $passkey"
        clipboard.setPrimaryClip(ClipData.newPlainText("Secrex Invite", text))
        showStatus("Invite copied. Share it securely with your peer.")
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
            else -> arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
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
        try {
            startActivity(Intent(action))
        } catch (_: Exception) {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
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