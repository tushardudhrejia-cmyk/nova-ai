package com.novaai.assistant

import android.content.Context
import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

private class NovaSecurityStore(context: Context) {
    private val prefs = EncryptedSharedPreferences.create(
        context,
        "nova_security",
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun hasPin() = prefs.contains("pin_hash")
    fun biometricEnabled() = prefs.getBoolean("biometric_enabled", false)
    fun setBiometricEnabled(enabled: Boolean) { prefs.edit().putBoolean("biometric_enabled", enabled).apply() }
    fun lockoutUntil() = prefs.getLong("lockout_until", 0L)
    fun failures() = prefs.getInt("failures", 0)

    fun setPin(pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        prefs.edit().putString("pin_salt", salt.joinToString("") { "%02x".format(it) })
            .putString("pin_hash", hash(pin, salt)).putInt("failures", 0).apply()
    }

    fun verify(pin: String): Boolean {
        val saltHex = prefs.getString("pin_salt", null) ?: return false
        val salt = saltHex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        val expected = prefs.getString("pin_hash", "") ?: ""
        val valid = hash(pin, salt) == expected
        if (valid) prefs.edit().putInt("failures", 0).putLong("lockout_until", 0L).apply()
        else {
            val count = failures() + 1
            prefs.edit().putInt("failures", count).apply()
            if (count >= 5) prefs.edit().putLong("lockout_until", System.currentTimeMillis() + 30_000L).putInt("failures", 0).apply()
        }
        return valid
    }

    private fun hash(pin: String, salt: ByteArray): String {
        val spec = PBEKeySpec(pin.toCharArray(), salt, 120_000, 256)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
                .joinToString("") { "%02x".format(it) }
        } finally { spec.clearPassword() }
    }
}

@Composable
fun NovaSecurityGate(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val store = remember { NovaSecurityStore(context) }
    val lifecycleOwner = LocalLifecycleOwner.current
    var configured by remember { mutableStateOf(store.hasPin()) }
    var unlocked by remember { mutableStateOf(false) }
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var lockoutUntil by remember { mutableLongStateOf(store.lockoutUntil()) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && configured) {
                unlocked = false
                pin = ""
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun authenticateBiometric() {
        if (activity == null) return
        val manager = BiometricManager.from(context)
        if (manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) != BiometricManager.BIOMETRIC_SUCCESS) {
            error = "इस फोन में सुरक्षित fingerprint उपलब्ध नहीं है। PIN इस्तेमाल करें।"
            return
        }
        val prompt = BiometricPrompt(activity, ContextCompat.getMainExecutor(context),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    unlocked = true
                    error = ""
                }
                override fun onAuthenticationError(code: Int, message: CharSequence) {
                    error = message.toString()
                }
            })
        prompt.authenticate(BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock NOVA AI")
            .setSubtitle("अपने फोन के fingerprint से पुष्टि करें")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .setNegativeButtonText("Use PIN")
            .build())
    }

    if (configured && unlocked) {
        content()
        return
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center) {
            Text("NOVA AI", style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(10.dp))
            Text(if (!configured) "अपना 6 अंकों का PIN बनाएँ" else "NOVA AI लॉक है")
            Spacer(Modifier.height(20.dp))
            OutlinedTextField(
                value = pin, onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pin = it },
                label = { Text(if (!configured) "नया 6-digit PIN" else "6-digit PIN") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true
            )
            if (!configured) {
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = confirmPin,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) confirmPin = it },
                    label = { Text("PIN दोबारा लिखें") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true)
            }
            Spacer(Modifier.height(16.dp))
            Button(onClick = {
                error = ""
                if (!configured) {
                    if (pin.length != 6) error = "PIN ठीक 6 अंकों का होना चाहिए।"
                    else if (pin != confirmPin) error = "दोनों PIN मेल नहीं खाते।"
                    else { store.setPin(pin); configured = true; unlocked = true; pin = ""; confirmPin = "" }
                } else {
                    lockoutUntil = store.lockoutUntil()
                    if (System.currentTimeMillis() < lockoutUntil) error = "बहुत प्रयास हुए। 30 सेकंड बाद कोशिश करें।"
                    else if (pin.length != 6) error = "6 अंकों का PIN डालें।"
                    else if (store.verify(pin)) { unlocked = true; error = "" }
                    else { lockoutUntil = store.lockoutUntil(); error = "गलत PIN। पाँच गलत प्रयासों पर 30 सेकंड लॉक होगा।" }
                    pin = ""
                }
            }, modifier = Modifier.fillMaxWidth()) {
                Text(if (!configured) "Set PIN" else "Unlock")
            }
            if (configured && store.biometricEnabled()) {
                TextButton(onClick = { authenticateBiometric() }) { Text("Fingerprint से खोलें") }
            }
            if (error.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(error, color = MaterialTheme.colorScheme.error)
            }
            if (!configured) {
                Text("PIN सुरक्षित encrypted storage में रखा जाएगा। इसे किसी से साझा न करें।",
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun NovaBiometricSetting() {
    val context = LocalContext.current
    val store = remember { NovaSecurityStore(context) }
    var enabled by remember { mutableStateOf(store.biometricEnabled()) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Fingerprint unlock")
                Text("फोन में enrolled fingerprint का उपयोग करें", style = MaterialTheme.typography.bodySmall)
            }
            Switch(checked = enabled, onCheckedChange = { value ->
                val available = BiometricManager.from(context).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS
                if (!value || available) { enabled = value; store.setBiometricEnabled(value) }
            })
        }
    }
}


@Composable
fun NovaChangePinSetting() {
    val context = LocalContext.current
    val store = remember { NovaSecurityStore(context) }
    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Change app PIN", style = MaterialTheme.typography.titleSmall)
        OutlinedTextField(
            value = currentPin,
            onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) currentPin = it },
            label = { Text("Current PIN") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true
        )
        OutlinedTextField(
            value = newPin,
            onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) newPin = it },
            label = { Text("New 6-digit PIN") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true
        )
        OutlinedTextField(
            value = confirmPin,
            onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) confirmPin = it },
            label = { Text("Confirm new PIN") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true
        )
        Button(onClick = {
            message = when {
                currentPin.length != 6 -> "Current PIN में 6 अंक डालें।"
                newPin.length != 6 -> "नया PIN ठीक 6 अंकों का होना चाहिए।"
                newPin != confirmPin -> "नया PIN मेल नहीं खाता।"
                !store.verify(currentPin) -> "Current PIN गलत है।"
                else -> {
                    store.setPin(newPin)
                    currentPin = ""
                    newPin = ""
                    confirmPin = ""
                    "PIN सफलतापूर्वक बदल दिया गया।"
                }
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Update PIN")
        }
        if (message.isNotBlank()) {
            Text(message, color = MaterialTheme.colorScheme.secondary)
        }
    }
}
