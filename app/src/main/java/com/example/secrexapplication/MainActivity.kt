package com.example.secrexapplication
import android.Manifest
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.*

data class ChatMessage(val sender: String, val text: String, val isMe: Boolean)

class MainActivity : ComponentActivity() {

    private val STRATEGY = Strategy.P2P_CLUSTER
    private val SERVICE_ID = "com.example.secrexapplication"
    private val DEVICE_NAME = "Phone_" + (100..999).random()

    // --- UI STATE MANAGEMENT ---
    private var connectedEndpointId by mutableStateOf<String?>(null)
    private var connectedEndpointName by mutableStateOf<String?>(null)
    private var messages = mutableStateListOf<ChatMessage>()

    // Radio Status States
    private var isHosting by mutableStateOf(false)
    private var isDiscovering by mutableStateOf(false)
    private var discoveredDevices = mutableStateMapOf<String, String>()

    // Authentication Dialog States
    private var pendingEndpointId by mutableStateOf<String?>(null)
    private var pendingEndpointName by mutableStateOf<String?>(null)
    private var pendingAuthToken by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        askForRadioPermissions()

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    ChatScreen()
                }
            }
        }
    }

    @Composable
    fun ChatScreen() {
        var inputText by remember { mutableStateOf("") }

        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

            // --- HEADER ---
            val headerText = when {
                connectedEndpointId != null -> "Connected to: ${connectedEndpointName ?: connectedEndpointId}"
                isHosting -> "Hosting... Waiting for someone to join."
                isDiscovering -> "Searching room for hosts..."
                else -> "Offline"
            }
            Text(text = headerText, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 16.dp))

            // --- LOBBY CONTROLS (Only visible if disconnected) ---
            if (connectedEndpointId == null) {
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Button(
                        onClick = { startAdvertising() },
                        enabled = !isHosting && !isDiscovering
                    ) { Text("Host Chat") }

                    Button(
                        onClick = { startDiscovery() },
                        enabled = !isHosting && !isDiscovering
                    ) { Text("Join Chat") }

                    if (isHosting || isDiscovering) {
                        Button(onClick = { stopRadios() }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                            Text("Stop")
                        }
                    }
                }

                // --- DISCOVERED DEVICES LIST (Only visible when Joining) ---
                if (isDiscovering && discoveredDevices.isNotEmpty()) {
                    Text("Available Devices:", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp, bottom = 8.dp))
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(discoveredDevices.toList()) { (id, name) ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable { requestConnection(id, name) }
                            ) {
                                Text("Tap to connect to $name", modifier = Modifier.padding(16.dp))
                            }
                        }
                    }
                } else if (connectedEndpointId == null) {
                    Spacer(modifier = Modifier.weight(1f)) // Push input bar to bottom if lobby is empty
                }
            }

            // --- CHAT INTERFACE (Only visible if connected) ---
            if (connectedEndpointId != null) {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(messages) { msg -> ChatBubble(msg) }
                }

                Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Type a message...") }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        if (inputText.isNotBlank()) {
                            sendMessage(inputText)
                            inputText = ""
                        }
                    }) { Text("Send") }
                }
            }
        }

        // --- AUTHENTICATION DIALOG POPUP ---
        if (pendingEndpointId != null) {
            AlertDialog(
                onDismissRequest = { rejectConnection() },
                title = { Text("Connection Request") },
                text = { Text("Accept connection from ${pendingEndpointName}?\n\nVerify this PIN matches on both phones: $pendingAuthToken") },
                confirmButton = { Button(onClick = { acceptConnection() }) { Text("Accept") } },
                dismissButton = { Button(onClick = { rejectConnection() }) { Text("Reject") } }
            )
        }
    }

    @Composable
    fun ChatBubble(msg: ChatMessage) {
        val alignment = if (msg.isMe) Alignment.End else Alignment.Start
        val bgColor = if (msg.isMe) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant

        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalAlignment = alignment) {
            Text(text = msg.sender, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 2.dp))
            Box(modifier = Modifier.background(bgColor, RoundedCornerShape(12.dp)).padding(12.dp)) {
                Text(text = msg.text)
            }
        }
    }

    // --- RADIO COMMANDS ---

    private fun startAdvertising() {
        isHosting = true
        val options = AdvertisingOptions.Builder().setStrategy(STRATEGY).build()
        Nearby.getConnectionsClient(this).startAdvertising(DEVICE_NAME, SERVICE_ID, connectionLifecycleCallback, options)
    }

    private fun startDiscovery() {
        isDiscovering = true
        discoveredDevices.clear()
        val options = DiscoveryOptions.Builder().setStrategy(STRATEGY).build()
        Nearby.getConnectionsClient(this).startDiscovery(SERVICE_ID, endpointDiscoveryCallback, options)
    }

    private fun stopRadios() {
        Nearby.getConnectionsClient(this).stopAdvertising()
        Nearby.getConnectionsClient(this).stopDiscovery()
        isHosting = false
        isDiscovering = false
        discoveredDevices.clear()
    }

    private fun requestConnection(endpointId: String, endpointName: String) {
        Nearby.getConnectionsClient(this).requestConnection(DEVICE_NAME, endpointId, connectionLifecycleCallback)
    }

    private fun acceptConnection() {
        pendingEndpointId?.let { id ->
            Nearby.getConnectionsClient(this).acceptConnection(id, payloadCallback)
        }
    }

    private fun rejectConnection() {
        pendingEndpointId?.let { id ->
            Nearby.getConnectionsClient(this).rejectConnection(id)
        }
        clearPendingAuth()
    }

    private fun clearPendingAuth() {
        pendingEndpointId = null
        pendingEndpointName = null
        pendingAuthToken = null
    }

    private fun sendMessage(text: String) {
        connectedEndpointId?.let { id ->
            val payload = Payload.fromBytes(text.toByteArray())
            Nearby.getConnectionsClient(this).sendPayload(id, payload)
            messages.add(ChatMessage("Me ($DEVICE_NAME)", text, true))
        }
    }

    // --- GOOGLE NEARBY CALLBACKS ---

    private val endpointDiscoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            // Add to our list so the UI can draw it
            discoveredDevices[endpointId] = info.endpointName
        }
        override fun onEndpointLost(endpointId: String) {
            discoveredDevices.remove(endpointId)
        }
    }

    private val connectionLifecycleCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) {
            // A connection was requested! Trigger the UI authentication popup.
            pendingEndpointId = endpointId
            pendingEndpointName = info.endpointName
            pendingAuthToken = info.authenticationToken
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            if (result.status.isSuccess) {
                // Connection locked in! Clean up the lobby.
                connectedEndpointId = endpointId
                connectedEndpointName = pendingEndpointName ?: endpointId
                stopRadios()
                clearPendingAuth()
            } else {
                // Connection failed or was rejected
                clearPendingAuth()
            }
        }

        override fun onDisconnected(endpointId: String) {
            connectedEndpointId = null
            connectedEndpointName = null
            messages.clear()
        }
    }

    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            if (payload.type == Payload.Type.BYTES) {
                val textMessage = String(payload.asBytes()!!)
                messages.add(ChatMessage(connectedEndpointName ?: endpointId, textMessage, false))
            }
        }
        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) {}
    }

    private fun askForRadioPermissions() {
        val permissionsWeNeed = arrayOf(
            Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_ADVERTISE, Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.NEARBY_WIFI_DEVICES,
            Manifest.permission.ACCESS_WIFI_STATE, Manifest.permission.CHANGE_WIFI_STATE
        )
        ActivityCompat.requestPermissions(this, permissionsWeNeed, 1)
    }
}