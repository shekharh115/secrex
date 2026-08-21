package com.example.secrexapplication
import android.Manifest
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.*

class MainActivity : ComponentActivity() {

    // The network shape and the exact package name of your app
    private val STRATEGY = Strategy.P2P_CLUSTER
    private val SERVICE_ID = "com.example.secrexapplication"

    // Generates a random phone name like "Phone_482" for the logs
    private val DEVICE_NAME = "Phone_" + (100..999).random()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        askForRadioPermissions()

        // Turn on the radios to both shout and listen
        startAdvertising()
        startDiscovery()
    }

    private fun askForRadioPermissions() {
        val permissionsWeNeed = arrayOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_ADVERTISE,
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.NEARBY_WIFI_DEVICES,
            Manifest.permission.ACCESS_WIFI_STATE,
            Manifest.permission.CHANGE_WIFI_STATE
        )
        ActivityCompat.requestPermissions(this, permissionsWeNeed, 1)
    }

    // --- 1. ADVERTISING (Shouting) ---
    private fun startAdvertising() {
        val advertisingOptions = AdvertisingOptions.Builder().setStrategy(STRATEGY).build()
        Nearby.getConnectionsClient(this)
            .startAdvertising(DEVICE_NAME, SERVICE_ID, connectionLifecycleCallback, advertisingOptions)
            .addOnSuccessListener { Log.d("OfflineChat", "$DEVICE_NAME: Advertising started!") }
            .addOnFailureListener { e -> Log.e("OfflineChat", "$DEVICE_NAME: Advertising failed.", e) }
    }

    // --- 2. DISCOVERY (Listening) ---
    private fun startDiscovery() {
        val discoveryOptions = DiscoveryOptions.Builder().setStrategy(STRATEGY).build()
        Nearby.getConnectionsClient(this)
            .startDiscovery(SERVICE_ID, endpointDiscoveryCallback, discoveryOptions)
            .addOnSuccessListener { Log.d("OfflineChat", "$DEVICE_NAME: Discovery started! Listening...") }
            .addOnFailureListener { e -> Log.e("OfflineChat", "$DEVICE_NAME: Discovery failed.", e) }
    }

    // --- 3. WHAT HAPPENS WHEN WE HEAR A SHOUT? ---
    private val endpointDiscoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            Log.d("OfflineChat", "$DEVICE_NAME: Found a device named ${info.endpointName}! Requesting connection...")

            // Immediately ask to connect with them
            Nearby.getConnectionsClient(this@MainActivity)
                .requestConnection(DEVICE_NAME, endpointId, connectionLifecycleCallback)
        }

        override fun onEndpointLost(endpointId: String) {
            Log.d("OfflineChat", "$DEVICE_NAME: Lost sight of $endpointId")
        }
    }

    // --- 4. THE CONNECTION HANDSHAKE ---
    private val connectionLifecycleCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) {
            Log.d("OfflineChat", "$DEVICE_NAME: Connection initiated with ${info.endpointName}. Accepting...")
            Nearby.getConnectionsClient(this@MainActivity).acceptConnection(endpointId, payloadCallback)
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            if (result.status.isSuccess) {
                Log.d("OfflineChat", "SUCCESS! $DEVICE_NAME is now securely connected to $endpointId!")

                // As soon as the connection succeeds, fire off a test message!
                val messageToFriend = "Hello from $DEVICE_NAME!".toByteArray()
                Nearby.getConnectionsClient(this@MainActivity)
                    .sendPayload(endpointId, Payload.fromBytes(messageToFriend))

            } else {
                Log.e("OfflineChat", "$DEVICE_NAME: Connection failed with status ${result.status.statusCode}")
            }
        }

        override fun onDisconnected(endpointId: String) {
            Log.d("OfflineChat", "$DEVICE_NAME: Disconnected from $endpointId")
        }
    }

    // --- 5. HANDLING INCOMING MESSAGES ---
    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            if (payload.type == Payload.Type.BYTES) {
                // Convert the incoming bytes back into readable text
                val textMessage = String(payload.asBytes()!!)
                Log.d("OfflineChat", "\n\n📩 NEW MESSAGE RECEIVED from $endpointId: $textMessage\n\n")
            }
        }
        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) {}
    }
}