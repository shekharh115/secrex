package com.example.secrexapplication

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

enum class UnlockOutcome { MASTER, DURESS, INVALID }
enum class BiometricStatus { READY, NONE_ENROLLED, UNAVAILABLE }

object SecrexSecurityHelper {
    // BIOMETRIC_WEAK accepts both Class 3 (Strong) and Class 2 (Weak) fingerprint/face sensors
    private const val ALLOWED_BIOMETRIC = BiometricManager.Authenticators.BIOMETRIC_WEAK

    fun hashPin(pin: String): String = SecrexCrypto.sha256Hex("secrex-pin-v1:$pin")

    fun evaluatePin(pin: String, config: SecurityConfig): UnlockOutcome {
        if (pin.isBlank()) return UnlockOutcome.INVALID
        val h = hashPin(pin)
        return when {
            config.masterPinHash.isNotBlank() && h == config.masterPinHash -> UnlockOutcome.MASTER
            config.duressPinHash.isNotBlank() && h == config.duressPinHash -> UnlockOutcome.DURESS
            else -> UnlockOutcome.INVALID
        }
    }

    fun biometricStatus(context: Context): BiometricStatus {
        return try {
            val bm = BiometricManager.from(context)
            when (bm.canAuthenticate(ALLOWED_BIOMETRIC)) {
                BiometricManager.BIOMETRIC_SUCCESS -> BiometricStatus.READY
                BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricStatus.NONE_ENROLLED
                else -> {
                    when (bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)) {
                        BiometricManager.BIOMETRIC_SUCCESS -> BiometricStatus.READY
                        BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricStatus.NONE_ENROLLED
                        else -> BiometricStatus.UNAVAILABLE
                    }
                }
            }
        } catch (_: Throwable) {
            BiometricStatus.UNAVAILABLE
        }
    }

    fun canUseBiometrics(context: Context): Boolean =
        biometricStatus(context) == BiometricStatus.READY

    fun promptBiometric(
        activity: FragmentActivity,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            val executor = ContextCompat.getMainExecutor(activity)
            val prompt = BiometricPrompt(
                activity,
                executor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = onSuccess()
                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        if (errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON &&
                            errorCode != BiometricPrompt.ERROR_USER_CANCELED
                        ) {
                            onError(errString.toString())
                        }
                    }
                }
            )
            val info = BiometricPrompt.PromptInfo.Builder()
                .setTitle("Unlock Secrex")
                .setSubtitle("Use your fingerprint to unlock")
                .setNegativeButtonText("Use PIN")
                .setAllowedAuthenticators(ALLOWED_BIOMETRIC)
                .build()
            prompt.authenticate(info)
        } catch (t: Throwable) {
            onError("Fingerprint prompt unavailable: ${t.localizedMessage ?: "Use PIN"}")
        }
    }

    fun applyLauncherCamouflage(context: Context, enabled: Boolean) {
        val pm = context.packageManager
        val normal = ComponentName(context.packageName, "com.example.secrexapplication.SecrexLauncherAlias")
        val calc = ComponentName(context.packageName, "com.example.secrexapplication.CalculatorLauncherAlias")
        pm.setComponentEnabledSetting(
            normal,
            if (enabled) PackageManager.COMPONENT_ENABLED_STATE_DISABLED else PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )
        pm.setComponentEnabledSetting(
            calc,
            if (enabled) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP
        )
    }
}

@Composable
fun StandardPinLockScreen(
    biometricAvailable: Boolean,
    onSubmitPin: (String) -> Boolean,
    onBiometricTap: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0E14))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Lock, null, tint = Color(0xFF00E676), modifier = Modifier.size(44.dp))
        Spacer(Modifier.height(12.dp))
        Text("SECREX LOCKED", color = Color(0xFFF1F5F9), fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (wrong) "Incorrect PIN" else "Enter PIN or use Fingerprint",
            color = if (wrong) Color(0xFFFF5252) else Color(0xFF94A3B8),
            fontSize = 13.sp
        )
        Spacer(Modifier.height(20.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(pin.length.coerceAtLeast(4).coerceAtMost(8)) { i ->
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(if (i < pin.length) Color(0xFF00E676) else Color(0xFF263242))
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("⌫", "0", "OK")
        )
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(vertical = 7.dp)) {
                row.forEach { key ->
                    val isOk = key == "OK"
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(if (isOk) Color(0xFF00E676) else Color(0xFF131922))
                            .border(1.dp, Color(0xFF263242), CircleShape)
                            .clickable {
                                wrong = false
                                when (key) {
                                    "⌫" -> if (pin.isNotEmpty()) pin = pin.dropLast(1)
                                    "OK" -> if (!onSubmitPin(pin)) { wrong = true; pin = "" }
                                    else -> if (pin.length < 8) pin += key
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = key,
                            color = if (isOk) Color(0xFF041C0F) else Color(0xFFF1F5F9),
                            fontSize = if (isOk) 17.sp else 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (biometricAvailable) {
            Spacer(Modifier.height(18.dp))
            OutlinedButton(
                onClick = onBiometricTap,
                border = BorderStroke(1.5.dp, Color(0xFF38BDF8)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF38BDF8))
            ) {
                Text("Unlock with Fingerprint", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CalculatorCamouflageScreen(
    biometricAvailable: Boolean = false,
    onBiometricTap: () -> Unit = {},
    onCheckSecretCode: (String) -> Boolean
) {
    var display by remember { mutableStateOf("0") }
    var firstOperand by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var freshInput by remember { mutableStateOf(true) }

    fun pressKey(key: String) {
        when (key) {
            "C" -> { display = "0"; firstOperand = null; pendingOp = null; freshInput = true }
            "⌫" -> display = if (display.length > 1) display.dropLast(1) else "0"
            "+", "-", "×", "÷" -> {
                firstOperand = display.toDoubleOrNull() ?: 0.0
                pendingOp = key
                freshInput = true
            }
            "=" -> {
                if (pendingOp == null && onCheckSecretCode(display)) return
                val a = firstOperand ?: return
                val b = display.toDoubleOrNull() ?: 0.0
                val res = when (pendingOp) {
                    "+" -> a + b
                    "-" -> a - b
                    "×" -> a * b
                    "÷" -> if (b != 0.0) a / b else Double.NaN
                    else -> b
                }
                display = if (res.isNaN()) "Error"
                else if (res % 1.0 == 0.0) res.toLong().toString()
                else "%.4f".format(res).trimEnd('0').trimEnd('.')
                firstOperand = null
                pendingOp = null
                freshInput = true
            }
            "." -> {
                if (freshInput) { display = "0."; freshInput = false }
                else if (!display.contains(".")) display += "."
            }
            else -> {
                display = if (freshInput || display == "0" || display == "Error") {
                    freshInput = false; key
                } else if (display.length < 12) display + key else display
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        // Secret trigger: tapping the calculator readout opens Fingerprint prompt if enabled
        Text(
            text = display,
            color = Color.White,
            fontSize = 52.sp,
            fontWeight = FontWeight.Light,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = biometricAvailable) { onBiometricTap() }
                .padding(horizontal = 12.dp, vertical = 24.dp)
        )

        val grid = listOf(
            listOf("C", "⌫", "÷", "×"),
            listOf("7", "8", "9", "-"),
            listOf("4", "5", "6", "+"),
            listOf("1", "2", "3", "="),
            listOf("0", ".")
        )
        grid.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { key ->
                    val isAccent = key in listOf("+", "-", "×", "÷", "=")
                    val weight = if (key == "0") 2f else 1f
                    Box(
                        modifier = Modifier
                            .weight(weight)
                            .height(68.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (key == "=") Color(0xFF38BDF8) else if (isAccent) Color(0xFF1E293B) else Color(0xFF1E293B).copy(alpha = 0.7f))
                            .clickable { pressKey(key) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = key,
                            color = if (key == "=") Color(0xFF0F172A) else if (isAccent) Color(0xFF38BDF8) else Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SecuritySettingsDialog(
    currentConfig: SecurityConfig,
    biometricStatus: BiometricStatus,
    onOpenBiometricSettings: () -> Unit,
    onLockNow: () -> Unit,
    onSave: (SecurityConfig, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var lockEnabled by remember { mutableStateOf(currentConfig.isLockEnabled) }
    var masterPin by remember { mutableStateOf("") }
    var duressPin by remember { mutableStateOf("") }
    var bioEnabled by remember { mutableStateOf(currentConfig.biometricEnabled) }
    var camoEnabled by remember { mutableStateOf(currentConfig.camouflageEnabled) }
    var duressWipe by remember { mutableStateOf(currentConfig.duressWipesVault) }
    var timeoutSec by remember { mutableIntStateOf(currentConfig.autoLockSeconds) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF131922),
        titleContentColor = Color(0xFFF1F5F9),
        textContentColor = Color(0xFF94A3B8),
        title = { Text("Stealth & Security Lock", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Enable App Lock (PIN / Fingerprint)", color = Color(0xFFF1F5F9), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Switch(
                        checked = lockEnabled,
                        onCheckedChange = {
                            lockEnabled = it
                            if (!it) {
                                camoEnabled = false
                                bioEnabled = false
                            } else if (biometricStatus == BiometricStatus.READY) {
                                bioEnabled = true
                            }
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF0A0E14), checkedTrackColor = Color(0xFF00E676))
                    )
                }

                // Fingerprint Unlock is ALWAYS visible so it is never hidden
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text("Fingerprint Unlock", color = Color(0xFF38BDF8), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = when (biometricStatus) {
                                BiometricStatus.READY -> "Fingerprint sensor ready"
                                BiometricStatus.NONE_ENROLLED -> "No fingerprint added in Phone Settings"
                                BiometricStatus.UNAVAILABLE -> "Sensor unavailable on this device"
                            },
                            color = if (biometricStatus == BiometricStatus.READY) Color(0xFF00E676) else Color(0xFFFFB74D),
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = bioEnabled,
                        enabled = biometricStatus == BiometricStatus.READY,
                        onCheckedChange = {
                            bioEnabled = it
                            if (it) lockEnabled = true
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF0A0E14), checkedTrackColor = Color(0xFF38BDF8))
                    )
                }

                if (biometricStatus == BiometricStatus.NONE_ENROLLED) {
                    OutlinedButton(
                        onClick = onOpenBiometricSettings,
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, Color(0xFFFFB74D)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFFB74D))
                    ) {
                        Text("Enroll Fingerprint in Settings", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (lockEnabled) {
                    OutlinedTextField(
                        value = masterPin,
                        onValueChange = { if (it.length <= 8 && it.all { c -> c.isDigit() }) { masterPin = it; error = null } },
                        label = { Text(if (currentConfig.masterPinHash.isNotBlank()) "Backup PIN (leave blank to keep)" else "Backup PIN (4–8 digits)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = duressPin,
                        onValueChange = { if (it.length <= 8 && it.all { c -> c.isDigit() }) { duressPin = it; error = null } },
                        label = { Text("Duress PIN (optional, 4–8 digits)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text("Duress PIN Wipes Contacts", color = Color(0xFFF1F5F9), fontSize = 13.sp)
                            Text("OFF = empty Decoy mode • ON = erases vault", fontSize = 11.sp)
                        }
                        Switch(checked = duressWipe, onCheckedChange = { duressWipe = it })
                    }

                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text("Calculator Disguise", color = Color(0xFF38BDF8), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Type PIN + '=' (or tap display for Fingerprint)", fontSize = 11.sp)
                        }
                        Switch(checked = camoEnabled, onCheckedChange = { camoEnabled = it })
                    }

                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Auto-Lock Delay", color = Color(0xFFF1F5F9), fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(0, 30, 60).forEach { sec ->
                                val active = timeoutSec == sec
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) Color(0xFF00E676) else Color(0xFF1B2430))
                                        .clickable { timeoutSec = sec }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(if (sec == 0) "Now" else "${sec}s", color = if (active) Color(0xFF041C0F) else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    if (currentConfig.isLockEnabled) {
                        OutlinedButton(
                            onClick = { onDismiss(); onLockNow() },
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, Color(0xFF00E676)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF00E676))
                        ) {
                            Text("Lock App Now (Test Lock)", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (error != null) Text(error ?: "", color = Color(0xFFFF5252), fontSize = 12.sp)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalMasterHash = when {
                        !lockEnabled -> currentConfig.masterPinHash
                        masterPin.isNotBlank() -> {
                            if (masterPin.length < 4) { error = "Backup PIN must be 4–8 digits."; return@Button }
                            SecrexSecurityHelper.hashPin(masterPin)
                        }
                        currentConfig.masterPinHash.isNotBlank() -> currentConfig.masterPinHash
                        else -> { error = "Set a 4–8 digit Backup PIN first."; return@Button }
                    }

                    val finalDuressHash = when {
                        duressPin.isBlank() -> currentConfig.duressPinHash
                        duressPin.length < 4 -> { error = "Duress PIN must be 4–8 digits."; return@Button }
                        SecrexSecurityHelper.hashPin(duressPin) == finalMasterHash -> {
                            error = "Duress PIN must differ from Backup PIN."; return@Button
                        }
                        else -> SecrexSecurityHelper.hashPin(duressPin)
                    }

                    val updated = SecurityConfig(
                        masterPinHash = finalMasterHash,
                        duressPinHash = finalDuressHash,
                        isLockEnabled = lockEnabled,
                        biometricEnabled = lockEnabled && bioEnabled,
                        camouflageEnabled = lockEnabled && camoEnabled,
                        duressWipesVault = duressWipe,
                        autoLockSeconds = timeoutSec
                    )
                    val camoChanged = updated.camouflageEnabled != currentConfig.camouflageEnabled
                    onSave(updated, camoChanged)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676), contentColor = Color(0xFF041C0F))
            ) { Text("Save Security", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Color(0xFF94A3B8)) } }
    )
}