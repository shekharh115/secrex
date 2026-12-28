package com.example.secrexapplication

import android.Manifest
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.abs

// === STEALTH COLOR PALETTE ===
private val BgDark = Color(0xFF0A0E14)
private val SurfaceDark = Color(0xFF131922)
private val SurfaceElevated = Color(0xFF1B2430)
private val BorderSubtle = Color(0xFF263242)
private val AccentEmerald = Color(0xFF00E676)
private val AccentEmeraldDark = Color(0xFF003D20)
private val AccentCyan = Color(0xFF38BDF8)
private val DangerRed = Color(0xFFFF5252)
private val DangerRedBg = Color(0xFF2E1418)
private val WarnAmber = Color(0xFFFFB74D)
private val WarnAmberBg = Color(0xFF2B2110)
private val TextPrimary = Color(0xFFF1F5F9)
private val TextSecondary = Color(0xFF94A3B8)
private val BubbleMine = Color(0xFF0F3D2E)
private val BubblePeer = Color(0xFF1C2533)

private val SenderColors = listOf(
    Color(0xFF38BDF8), // Cyan
    Color(0xFFA78BFA), // Violet
    Color(0xFFF472B6), // Pink
    Color(0xFFFBBF24), // Amber
    Color(0xFF34D399), // Mint
    Color(0xFFFB923C)  // Orange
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

// === DATA MODELS ===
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

class MainActivity : ComponentActivity() {

    // P2P_STAR = 1 Host (hub) + N Members (spokes), ideal for offline group rooms
    private val strategy = Strategy.P2P_STAR
    private val serviceId = "com.example.secrexapplication"

    // Wire protocol frames (pipe-delimited; body is never split)
    private companion object {
        const val FRAME_MSG = "MSG"
        const val FRAME_TYPE_ON = "TYPE_ON"
        const val FRAME_TYPE_OFF = "TYPE_OFF"
        const val FRAME_NUKE = "NUKE"
        const val FRAME_SYS = "SYS"
        const val FRAME_MEMBERS = "MEMBERS"
        const val FRAME_ROOM = "ROOM"
        const val MAX_TEXT_BYTES = 30_000
    }

    // === RAM-ONLY APP STATE ===
    private var myUsername by mutableStateOf(generateCodename())
    private var roomNameInput by mutableStateOf("")

    // Room & Connection States
    private var isInChatRoom by mutableStateOf(false)
    private var isHost by mutableStateOf(false)
    private var isRoomOpen by mutableStateOf(false) // Host advertising toggle
    private var activeRoomName by mutableStateOf("Secrex Group")

    // Host: map of all joined members (endpointId -> alias)
    // Member: single entry pointing to the Host (hostEndpointId -> room/host label)
    private val connectedPeers = mutableStateMapOf<String, String>()
    private val groupMemberLabels = mutableStateListOf<String>()
    private val messages = mutableStateListOf<ChatMessage>()

    // Lobby & Discovery States
    private var isDiscovering by mutableStateOf(false)
    private var connectingToName by mutableStateOf<String?>(null)
    private val discoveredRooms = mutableStateMapOf<String, String>()

    // Live Typing States
    private val typingPeers = mutableStateMapOf<String, Boolean>()
    private var localTypingSent = false

    // Authentication Queue (supports multiple members requesting to join at once)
    private val pendingAuthQueue = mutableStateListOf<PendingAuth>()

    // System Health & Permissions States
    private var permissionsGranted by mutableStateOf(false)
    private var isBluetoothOn by mutableStateOf(true)
    private var isWifiOn by mutableStateOf(true)
    private var isLocationOn by mutableStateOf(true)

    // Snackbar feedback event
    private var statusEvent by mutableStateOf<Pair<Long, String>?>(null)

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        permissionsGranted = results.values.all { it } || hasAllPermissions()
        if (!permissionsGranted) {
            showStatus("Nearby & Location permissions are required to find devices.")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Block screenshots, screen recording, and Recent Apps preview thumbnails
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        permissionsGranted = hasAllPermissions()
        if (!permissionsGranted) {
            requestMissingPermissions()
        }
        refreshRadioStatus()

        setContent {
            MaterialTheme(colorScheme = SecrexColorScheme) {
                SecrexApp()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        permissionsGranted = hasAllPermissions()
        refreshRadioStatus()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            Nearby.getConnectionsClient(this).apply {
                stopAdvertising()
                stopDiscovery()
                stopAllEndpoints()
            }
        } catch (_: Exception) {
        }
        messages.clear()
        connectedPeers.clear()
        groupMemberLabels.clear()
    }

    // === MAIN APP ROOT ===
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

        // Security PIN Verification Dialog (works in Lobby AND while Host is already in Chat)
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
        val allRadiosReady = isBluetoothOn && isWifiOn && isLocationOn
        val isBusy = isDiscovering || connectingToName != null

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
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
                            .background(AccentEmeraldDark)
                            .border(1.dp, AccentEmerald.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Secrex",
                            tint = AccentEmerald,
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
                            text = "OFFLINE GROUP P2P • RAM ONLY",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp
                        )
                    }
                }

                val (pillText, pillColor) = when {
                    connectingToName != null -> "PAIRING" to WarnAmber
                    isDiscovering -> "SCANNING" to AccentCyan
                    else -> "IDLE" to TextSecondary
                }
                StatusPill(text = pillText, color = pillColor)
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!permissionsGranted) {
                WarningCard(
                    title = "Permissions Required",
                    body = "Allow Nearby Devices & Location so Secrex can discover local phones.",
                    actionLabel = "Grant Permissions",
                    onAction = { requestMissingPermissions() }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (!allRadiosReady) {
                RadioHealthCard()
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Alias & Optional Room Name Card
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
                                    tint = AccentEmerald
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

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "GROUP ROOM NAME (FOR HOSTING)",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = roomNameInput,
                        onValueChange = { if (it.length <= 24) roomNameInput = it },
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

            // Host / Join Controls
            if (!isBusy) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { startHostingGroup() },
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
                        Text("Host Group", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }

                    OutlinedButton(
                        onClick = { startScanningForGroups() },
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
                        Text("Join Group", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            } else {
                Button(
                    onClick = { stopDiscoveryOnly() },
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

            Spacer(modifier = Modifier.height(18.dp))

            // Dynamic Center Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when {
                    connectingToName != null -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(color = WarnAmber, strokeWidth = 3.dp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Requesting entry...",
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Connecting to $connectingToName",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }

                    isDiscovering -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "NEARBY ROOMS (${discoveredRooms.size})",
                                    color = AccentCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = AccentCyan,
                                    strokeWidth = 2.dp
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))

                            if (discoveredRooms.isEmpty()) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    RadarPulse(color = AccentCyan)
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "Scanning for nearby group rooms...",
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 15.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Ask one person to tap 'Host Group' nearby",
                                        color = TextSecondary,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            } else {
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    contentPadding = PaddingValues(bottom = 16.dp)
                                ) {
                                    items(discoveredRooms.toList(), key = { it.first }) { (id, name) ->
                                        DiscoveredRoomCard(
                                            endpointId = id,
                                            roomLabel = name,
                                            onClick = { requestJoinRoom(id, name) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Surface(
                                color = SurfaceDark,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, BorderSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Text(
                                        text = "How Offline Groups Work",
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    PrivacyFeatureRow("One phone taps 'Host Group' to open a room")
                                    PrivacyFeatureRow("Others tap 'Join Group' & verify matching PIN")
                                    PrivacyFeatureRow("Host can lock the room once everyone is inside")
                                    PrivacyFeatureRow("Zero internet • RAM-only • Screenshots blocked")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // === GROUP CHAT SCREEN ===
    @Composable
    private fun ChatScreen() {
        var inputText by remember { mutableStateOf("") }
        var showNukeConfirm by remember { mutableStateOf(false) }
        var showMembersDialog by remember { mutableStateOf(false) }
        val listState = rememberLazyListState()

        val activeTypers = typingPeers.filterValues { it }.keys.toList()
        val totalOnline = if (isHost) connectedPeers.size + 1 else groupMemberLabels.size.coerceAtLeast(2)

        LaunchedEffect(messages.size) {
            if (messages.isNotEmpty()) {
                listState.animateScrollToItem(messages.size - 1)
            }
        }

        // Typing indicator broadcast with debounce
        LaunchedEffect(inputText) {
            if (connectedPeers.isEmpty()) return@LaunchedEffect
            if (inputText.isNotEmpty()) {
                if (!localTypingSent) {
                    broadcastTyping(true)
                    localTypingSent = true
                }
                delay(1500)
                if (localTypingSent) {
                    broadcastTyping(false)
                    localTypingSent = false
                }
            } else if (localTypingSent) {
                broadcastTyping(false)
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
            // Top Group Header Bar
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
                    // Tappable Room Identity & Member Count (opens Members List)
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
                                .background(AccentEmeraldDark)
                                .border(1.5.dp, AccentEmerald, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = activeRoomName.take(1).uppercase(),
                                color = AccentEmerald,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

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
                                activeTypers.size == 1 -> "${activeTypers.first()} is typing..."
                                activeTypers.size > 1 -> "${activeTypers.take(2).joinToString(", ")} are typing..."
                                isHost && connectedPeers.isEmpty() -> "Waiting for members to join..."
                                else -> "$totalOnline online • Tap for members"
                            }
                            val subtitleColor = when {
                                activeTypers.isNotEmpty() -> AccentCyan
                                isHost && connectedPeers.isEmpty() -> WarnAmber
                                else -> AccentEmerald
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

                    // Host-only OPEN / LOCKED room toggle pill
                    if (isHost) {
                        Spacer(modifier = Modifier.width(4.dp))
                        StatusPill(
                            text = if (isRoomOpen) "OPEN" else "LOCKED",
                            color = if (isRoomOpen) AccentEmerald else WarnAmber,
                            onClick = { toggleRoomOpenState() }
                        )
                    }

                    // Mutual Wipe (Nuke) Button
                    IconButton(onClick = { showNukeConfirm = true }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Wipe Chat",
                            tint = WarnAmber
                        )
                    }

                    // Leave / Close Room Button
                    IconButton(onClick = { leaveOrCloseRoom() }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Leave Room",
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

            // Waiting Radar Overlay for Host before first member arrives
            if (isHost && connectedPeers.isEmpty() && messages.size <= 1) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    RadarPulse(color = if (isRoomOpen) AccentEmerald else WarnAmber)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (isRoomOpen) "Room '$activeRoomName' is Open" else "Room is Locked",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isRoomOpen) {
                            "Ask your group to tap 'Join Group' on their phones.\nYou can approve each person with a matching PIN."
                        } else {
                            "Tap the LOCKED badge at the top right to allow members to join."
                        },
                        color = TextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp
                    )
                }
            } else {
                // Messages List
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

            // Bottom Input Bar
            Surface(
                color = SurfaceDark,
                modifier = Modifier.fillMaxWidth()
            ) {
                val hasPeers = connectedPeers.isNotEmpty()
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
                        enabled = hasPeers,
                        placeholder = {
                            Text(
                                text = if (hasPeers) "Message group..." else "Waiting for members...",
                                color = TextSecondary
                            )
                        },
                        shape = RoundedCornerShape(24.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (hasPeers && inputText.isNotBlank()) {
                                    sendGroupMessage(inputText.trim())
                                    inputText = ""
                                }
                            }
                        ),
                        colors = stealthFieldColors()
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    val canSend = hasPeers && inputText.isNotBlank()
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (canSend) AccentEmerald else SurfaceElevated)
                            .clickable(enabled = canSend) {
                                sendGroupMessage(inputText.trim())
                                inputText = ""
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = if (canSend) Color(0xFF041C0F) else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Members Dialog
        if (showMembersDialog) {
            MembersDialog(onDismiss = { showMembersDialog = false })
        }

        // Confirm Mutual RAM Wipe Dialog
        if (showNukeConfirm) {
            AlertDialog(
                onDismissRequest = { showNukeConfirm = false },
                containerColor = SurfaceDark,
                titleContentColor = TextPrimary,
                textContentColor = TextSecondary,
                title = { Text("Wipe Group Chat?", fontWeight = FontWeight.Bold) },
                text = { Text("This immediately erases all messages from RAM on every connected phone while keeping the group open.") },
                confirmButton = {
                    Button(
                        onClick = {
                            showNukeConfirm = false
                            nukeGroupChat()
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

    // === UI COMPONENTS ===

    @Composable
    private fun MembersDialog(onDismiss: () -> Unit) {
        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = SurfaceDark,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = {
                Text(
                    text = "Room Members (${if (isHost) connectedPeers.size + 1 else groupMemberLabels.size})",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isHost) {
                        // Show Host first
                        MemberRow(name = "$myUsername (Host • You)", accent = AccentEmerald, onKick = null)
                        // Show connected peers with optional Kick button
                        connectedPeers.toList().forEach { (id, peerName) ->
                            MemberRow(
                                name = peerName,
                                accent = senderColorFor(peerName),
                                onKick = { kickMember(id, peerName) }
                            )
                        }
                        if (connectedPeers.isEmpty()) {
                            Text(
                                text = "No other members connected yet.",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    } else {
                        groupMemberLabels.forEach { label ->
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
            onDismissRequest = { if (!pending.acceptedByMe) rejectConnection(pending) },
            containerColor = SurfaceDark,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = AccentEmerald,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isHost) "Approve Member" else "Verify Room PIN",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isHost) {
                            "${pending.endpointName} wants to join '$activeRoomName'."
                        } else {
                            "Confirm you are joining '${pending.endpointName}'."
                        },
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp
                    )
                    if (waitingCount > 0) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "+$waitingCount more waiting in queue",
                            color = WarnAmber,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "CONFIRM MATCHING PIN",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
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
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = AccentCyan,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Waiting for other phone to accept...",
                                color = AccentCyan,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { acceptConnection(pending) },
                    enabled = !pending.acceptedByMe,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentEmerald,
                        contentColor = Color(0xFF041C0F)
                    )
                ) {
                    Text(if (pending.acceptedByMe) "Accepted" else "Accept")
                }
            },
            dismissButton = {
                TextButton(onClick = { rejectConnection(pending) }) {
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
                    Text(
                        text = roomLabel.take(1).uppercase(),
                        color = AccentCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = roomLabel,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Room ID: $endpointId",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(AccentCyan.copy(alpha = 0.15f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Join",
                        color = AccentCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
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

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = alignment
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 290.dp)
                    .clip(bubbleShape)
                    .background(bubbleColor)
                    .border(
                        width = 1.dp,
                        color = if (msg.isMe) AccentEmerald.copy(alpha = 0.25f) else BorderSubtle,
                        shape = bubbleShape
                    )
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Column {
                    // Show color-coded sender alias on incoming group messages
                    if (!msg.isMe) {
                        Text(
                            text = msg.sender,
                            color = senderColorFor(msg.sender),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                    Text(
                        text = msg.text,
                        color = TextPrimary,
                        fontSize = 15.sp,
                        lineHeight = 20.sp
                    )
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(SurfaceElevated)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = text,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    @Composable
    private fun StatusPill(text: String, color: Color, onClick: (() -> Unit)? = null) {
        val baseModifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(horizontal = 10.dp, vertical = 5.dp)

        Row(
            modifier = baseModifier,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                color = color,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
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
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = WarnAmber,
                        modifier = Modifier.size(18.dp)
                    )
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
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = WarnAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Turn On Required Radios",
                        color = WarnAmber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Offline P2P needs Bluetooth, Wi-Fi, and Location enabled on every phone.",
                    color = TextPrimary,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!isBluetoothOn) {
                        RadioFixChip("Bluetooth") { openSettings(Settings.ACTION_BLUETOOTH_SETTINGS) }
                    }
                    if (!isWifiOn) {
                        RadioFixChip("Wi-Fi") { openSettings(Settings.ACTION_WIFI_SETTINGS) }
                    }
                    if (!isLocationOn) {
                        RadioFixChip("Location") { openSettings(Settings.ACTION_LOCATION_SOURCE_SETTINGS) }
                    }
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
        Row(
            modifier = Modifier.padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = AccentEmerald,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(text = text, color = TextSecondary, fontSize = 13.sp)
        }
    }

    @Composable
    private fun RadarPulse(color: Color) {
        val infiniteTransition = rememberInfiniteTransition(label = "radar")
        val pulse1 by infiniteTransition.animateFloat(
            initialValue = 0.2f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "pulse1"
        )
        val pulse2 by infiniteTransition.animateFloat(
            initialValue = 0.2f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
                initialStartOffset = StartOffset(900)
            ),
            label = "pulse2"
        )

        Box(
            modifier = Modifier.size(130.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val maxRadius = size.minDimension / 2f
                drawCircle(
                    color = color.copy(alpha = (1f - pulse1) * 0.65f),
                    radius = maxRadius * pulse1,
                    style = Stroke(width = 2.5.dp.toPx())
                )
                drawCircle(
                    color = color.copy(alpha = (1f - pulse2) * 0.65f),
                    radius = maxRadius * pulse2,
                    style = Stroke(width = 2.5.dp.toPx())
                )
                drawCircle(
                    color = color.copy(alpha = 0.18f),
                    radius = maxRadius * 0.28f
                )
                drawCircle(
                    color = color,
                    radius = maxRadius * 0.13f
                )
            }
        }
    }

    @Composable
    private fun stealthFieldColors() = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AccentEmerald,
        unfocusedBorderColor = BorderSubtle,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        disabledTextColor = TextSecondary,
        disabledBorderColor = BorderSubtle.copy(alpha = 0.5f),
        cursorColor = AccentEmerald,
        focusedContainerColor = BgDark,
        unfocusedContainerColor = BgDark,
        disabledContainerColor = BgDark.copy(alpha = 0.6f)
    )

    // === GROUP HOST / JOIN LOGIC ===

    private fun cleanAlias(): String {
        val sanitized = myUsername.trim().replace("|", "_").replace(",", "_")
        val result = sanitized.ifBlank { generateCodename() }
        myUsername = result
        return result
    }

    private fun startHostingGroup() {
        if (!verifyReadyToConnect()) return
        val alias = cleanAlias()
        val chosenRoom = roomNameInput.trim().replace("|", "_").ifBlank { "$alias's Room" }

        isHost = true
        activeRoomName = chosenRoom
        connectedPeers.clear()
        typingPeers.clear()
        messages.clear()
        groupMemberLabels.clear()
        groupMemberLabels.add("$alias (Host)")
        messages.add(
            ChatMessage(
                sender = "",
                text = "Group room '$chosenRoom' opened • RAM only",
                isMe = false,
                isSystem = true
            )
        )
        isInChatRoom = true
        startHostAdvertising()
    }

    private fun startHostAdvertising() {
        val options = AdvertisingOptions.Builder().setStrategy(strategy).build()
        Nearby.getConnectionsClient(this)
            .startAdvertising(activeRoomName, serviceId, connectionLifecycleCallback, options)
            .addOnSuccessListener {
                isRoomOpen = true
            }
            .addOnFailureListener { error ->
                isRoomOpen = false
                showStatus("Could not broadcast room: ${error.localizedMessage ?: "Check radios"}")
            }
    }

    private fun toggleRoomOpenState() {
        if (!isHost) return
        if (isRoomOpen) {
            Nearby.getConnectionsClient(this).stopAdvertising()
            isRoomOpen = false
            showStatus("Room locked. No new phones can join.")
        } else {
            if (!verifyReadyToConnect()) return
            startHostAdvertising()
            showStatus("Room reopened for new members.")
        }
    }

    private fun startScanningForGroups() {
        if (!verifyReadyToConnect()) return
        cleanAlias()

        isHost = false
        isDiscovering = true
        discoveredRooms.clear()
        val options = DiscoveryOptions.Builder().setStrategy(strategy).build()
        Nearby.getConnectionsClient(this)
            .startDiscovery(serviceId, endpointDiscoveryCallback, options)
            .addOnFailureListener { error ->
                isDiscovering = false
                showStatus("Could not scan for rooms: ${error.localizedMessage ?: "Check radios"}")
            }
    }

    private fun stopDiscoveryOnly() {
        Nearby.getConnectionsClient(this).stopDiscovery()
        isDiscovering = false
        connectingToName = null
        discoveredRooms.clear()
    }

    private fun requestJoinRoom(endpointId: String, roomLabel: String) {
        val alias = cleanAlias()
        Nearby.getConnectionsClient(this).stopDiscovery()
        isDiscovering = false
        connectingToName = roomLabel
        activeRoomName = roomLabel

        Nearby.getConnectionsClient(this)
            .requestConnection(alias, endpointId, connectionLifecycleCallback)
            .addOnFailureListener { error ->
                connectingToName = null
                showStatus("Join request failed: ${error.localizedMessage ?: "Retry"}")
            }
    }

    private fun acceptConnection(pending: PendingAuth) {
        val idx = pendingAuthQueue.indexOfFirst { it.endpointId == pending.endpointId }
        if (idx >= 0) {
            pendingAuthQueue[idx] = pending.copy(acceptedByMe = true)
        }
        Nearby.getConnectionsClient(this)
            .acceptConnection(pending.endpointId, payloadCallback)
            .addOnFailureListener {
                pendingAuthQueue.removeAll { it.endpointId == pending.endpointId }
                showStatus("Failed to accept connection.")
            }
    }

    private fun rejectConnection(pending: PendingAuth) {
        Nearby.getConnectionsClient(this).rejectConnection(pending.endpointId)
        pendingAuthQueue.removeAll { it.endpointId == pending.endpointId }
        if (!isHost) {
            connectingToName = null
        }
    }

    private fun kickMember(endpointId: String, memberName: String) {
        if (!isHost) return
        Nearby.getConnectionsClient(this).disconnectFromEndpoint(endpointId)
        handleMemberDeparture(endpointId, "$memberName was removed by Host")
    }

    private fun leaveOrCloseRoom() {
        Nearby.getConnectionsClient(this).apply {
            stopAdvertising()
            stopDiscovery()
            stopAllEndpoints()
        }
        val wasHost = isHost
        resetAllRoomState()
        showStatus(
            if (wasHost) "Room closed. All sessions wiped from RAM."
            else "Left group. Chat wiped from RAM."
        )
    }

    private fun resetAllRoomState() {
        isInChatRoom = false
        isHost = false
        isRoomOpen = false
        isDiscovering = false
        connectingToName = null
        localTypingSent = false
        connectedPeers.clear()
        discoveredRooms.clear()
        groupMemberLabels.clear()
        typingPeers.clear()
        pendingAuthQueue.clear()
        messages.clear()
    }

    // === GROUP MESSAGING & RELAY ===

    private fun sendGroupMessage(text: String) {
        val frame = "$FRAME_MSG|$myUsername|$text"
        if (frame.toByteArray(Charsets.UTF_8).size > MAX_TEXT_BYTES) {
            showStatus("Message is too long for offline packet limit.")
            return
        }

        if (localTypingSent) {
            broadcastTyping(false)
            localTypingSent = false
        }

        // Host sends to all members; Member sends to Host (who relays to everyone else)
        sendFrameToEndpoints(connectedPeers.keys.toList(), frame)
        messages.add(ChatMessage(sender = myUsername, text = text, isMe = true))
    }

    private fun broadcastTyping(isTyping: Boolean) {
        val prefix = if (isTyping) FRAME_TYPE_ON else FRAME_TYPE_OFF
        sendFrameToEndpoints(connectedPeers.keys.toList(), "$prefix|$myUsername")
    }

    private fun nukeGroupChat() {
        sendFrameToEndpoints(connectedPeers.keys.toList(), "$FRAME_NUKE|$myUsername")
        typingPeers.clear()
        messages.clear()
        messages.add(
            ChatMessage(
                sender = "",
                text = "You wiped group chat from RAM on all devices",
                isMe = false,
                isSystem = true
            )
        )
    }

    private fun broadcastRosterAndSystem(systemNotice: String) {
        if (!isHost) return
        val roster = listOf("$myUsername (Host)") + connectedPeers.values.toList()
        groupMemberLabels.clear()
        groupMemberLabels.addAll(roster)

        val peerIds = connectedPeers.keys.toList()
        sendFrameToEndpoints(peerIds, "$FRAME_MEMBERS|${roster.joinToString(",")}")
        sendFrameToEndpoints(peerIds, "$FRAME_SYS|$systemNotice")
        messages.add(ChatMessage(sender = "", text = systemNotice, isMe = false, isSystem = true))
    }

    private fun sendFrameToEndpoints(endpointIds: List<String>, frame: String) {
        if (endpointIds.isEmpty()) return
        val bytes = frame.toByteArray(Charsets.UTF_8)
        val client = Nearby.getConnectionsClient(this)
        endpointIds.forEach { id ->
            client.sendPayload(id, Payload.fromBytes(bytes))
        }
    }

    private fun handleMemberDeparture(endpointId: String, customNotice: String? = null) {
        val departedName = connectedPeers.remove(endpointId) ?: return
        typingPeers.remove(departedName)
        sendFrameToEndpoints(connectedPeers.keys.toList(), "$FRAME_TYPE_OFF|$departedName")
        broadcastRosterAndSystem(customNotice ?: "$departedName left the group")
    }

    // === NEARBY CALLBACKS ===

    private val endpointDiscoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            discoveredRooms[endpointId] = info.endpointName
        }

        override fun onEndpointLost(endpointId: String) {
            discoveredRooms.remove(endpointId)
        }
    }

    private val connectionLifecycleCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) {
            connectingToName = null
            // Uses non-deprecated authenticationDigits (4-digit matching code)
            val pin = info.authenticationDigits
            pendingAuthQueue.removeAll { it.endpointId == endpointId }
            pendingAuthQueue.add(
                PendingAuth(
                    endpointId = endpointId,
                    endpointName = info.endpointName,
                    authDigits = pin
                )
            )
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            connectingToName = null
            val pending = pendingAuthQueue.firstOrNull { it.endpointId == endpointId }
            pendingAuthQueue.removeAll { it.endpointId == endpointId }

            if (result.status.isSuccess) {
                val peerName = pending?.endpointName ?: endpointId
                connectedPeers[endpointId] = peerName

                if (isHost) {
                    // Send room name to the newcomer and sync updated roster to everyone
                    sendFrameToEndpoints(listOf(endpointId), "$FRAME_ROOM|$activeRoomName")
                    broadcastRosterAndSystem("$peerName joined the group")
                } else {
                    // Member entered the Host's room
                    activeRoomName = peerName
                    isInChatRoom = true
                    typingPeers.clear()
                    messages.clear()
                    messages.add(
                        ChatMessage(
                            sender = "",
                            text = "Connected to '$activeRoomName' • RAM only",
                            isMe = false,
                            isSystem = true
                        )
                    )
                }
            } else {
                showStatus("Connection declined or timed out.")
            }
        }

        override fun onDisconnected(endpointId: String) {
            pendingAuthQueue.removeAll { it.endpointId == endpointId }
            if (isHost) {
                handleMemberDeparture(endpointId)
            } else if (connectedPeers.containsKey(endpointId)) {
                resetAllRoomState()
                showStatus("Host closed the room. Chat wiped from RAM.")
            }
        }
    }

    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            if (payload.type != Payload.Type.BYTES) return
            val raw = payload.asBytes()?.toString(Charsets.UTF_8) ?: return
            val parts = raw.split("|", limit = 3)
            val type = parts.firstOrNull() ?: return

            when (type) {
                FRAME_MSG -> {
                    val sender = if (isHost) {
                        connectedPeers[endpointId] ?: parts.getOrElse(1) { endpointId }
                    } else {
                        parts.getOrElse(1) { "Peer" }
                    }
                    val body = parts.getOrElse(2) { "" }
                    typingPeers.remove(sender)
                    messages.add(ChatMessage(sender = sender, text = body, isMe = false))

                    // Host relays the message in RAM to all OTHER members
                    if (isHost) {
                        val otherMembers = connectedPeers.keys.filter { it != endpointId }
                        sendFrameToEndpoints(otherMembers, "$FRAME_MSG|$sender|$body")
                    }
                }

                FRAME_TYPE_ON -> {
                    val typer = if (isHost) {
                        connectedPeers[endpointId] ?: parts.getOrElse(1) { return }
                    } else {
                        parts.getOrElse(1) { return }
                    }
                    typingPeers[typer] = true
                    if (isHost) {
                        val otherMembers = connectedPeers.keys.filter { it != endpointId }
                        sendFrameToEndpoints(otherMembers, "$FRAME_TYPE_ON|$typer")
                    }
                }

                FRAME_TYPE_OFF -> {
                    val typer = if (isHost) {
                        connectedPeers[endpointId] ?: parts.getOrElse(1) { return }
                    } else {
                        parts.getOrElse(1) { return }
                    }
                    typingPeers.remove(typer)
                    if (isHost) {
                        val otherMembers = connectedPeers.keys.filter { it != endpointId }
                        sendFrameToEndpoints(otherMembers, "$FRAME_TYPE_OFF|$typer")
                    }
                }

                FRAME_NUKE -> {
                    val initiator = if (isHost) {
                        connectedPeers[endpointId] ?: parts.getOrElse(1) { "Member" }
                    } else {
                        parts.getOrElse(1) { "Member" }
                    }
                    typingPeers.clear()
                    messages.clear()
                    messages.add(
                        ChatMessage(
                            sender = "",
                            text = "$initiator wiped group chat from RAM",
                            isMe = false,
                            isSystem = true
                        )
                    )
                    if (isHost) {
                        val otherMembers = connectedPeers.keys.filter { it != endpointId }
                        sendFrameToEndpoints(otherMembers, "$FRAME_NUKE|$initiator")
                    }
                }

                FRAME_SYS -> {
                    val notice = parts.getOrElse(1) { return }
                    messages.add(ChatMessage(sender = "", text = notice, isMe = false, isSystem = true))
                }

                FRAME_MEMBERS -> {
                    val csv = parts.getOrElse(1) { "" }
                    groupMemberLabels.clear()
                    if (csv.isNotBlank()) {
                        groupMemberLabels.addAll(csv.split(","))
                    }
                }

                FRAME_ROOM -> {
                    val roomTitle = parts.getOrElse(1) { "" }
                    if (roomTitle.isNotBlank()) {
                        activeRoomName = roomTitle
                    }
                }
            }
        }

        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) {}
    }

    // === PERMISSIONS & RADIO HELPERS ===

    private fun verifyReadyToConnect(): Boolean {
        permissionsGranted = hasAllPermissions()
        refreshRadioStatus()

        if (!permissionsGranted) {
            requestMissingPermissions()
            return false
        }
        if (!isBluetoothOn || !isWifiOn || !isLocationOn) {
            showStatus("Enable Bluetooth, Wi-Fi, and Location first.")
            return false
        }
        return true
    }

    private fun requiredPermissions(): Array<String> {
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

    private fun hasAllPermissions(): Boolean {
        return requiredPermissions().all { perm ->
            ContextCompat.checkSelfPermission(this, perm) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestMissingPermissions() {
        permissionLauncher.launch(requiredPermissions())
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