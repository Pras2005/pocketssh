package com.mad.mobileassist.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.fragment.app.FragmentActivity
import com.jcraft.jsch.JSchException
import com.mad.mobileassist.data.BiometricSecretVault
import com.mad.mobileassist.data.SecureHostStorage
import com.mad.mobileassist.data.SshSessionRepository
import com.mad.mobileassist.domain.AuthMode
import com.mad.mobileassist.domain.ConnectForm
import com.mad.mobileassist.domain.HostProfile
import com.mad.mobileassist.domain.LineKind
import com.mad.mobileassist.domain.SshUiState
import com.mad.mobileassist.domain.TerminalLine
import com.mad.mobileassist.domain.sampleHosts
import com.mad.mobileassist.domain.toForm
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import com.jcraft.jsch.KeyPair
import com.jcraft.jsch.JSch

class SshViewModel(
    private val repository: SshSessionRepository,
    private val storage: SecureHostStorage,
    private val biometricVault: BiometricSecretVault
) : ViewModel() {

    var uiState by mutableStateOf(initialState(storage, biometricVault))
        private set

    init {
        viewModelScope.launch {
            repository.terminalLines.collect { line ->
                uiState = uiState.copy(timeline = uiState.timeline + line)
            }
        }
    }

    fun applyHost(host: HostProfile) {
        val hasStoredSecret = biometricVault.hasSecret(host.id)
        uiState = uiState.copy(
            form = host.toForm().copy(
                secret = "",
                rememberSecret = hasStoredSecret,
                hasStoredSecret = hasStoredSecret
            ),
            statusMessage = "Host ${host.label} loaded"
        )
        appendLine("Loaded configuration for ${host.label}.", LineKind.System)
        if (hasStoredSecret) {
            appendLine("This host has a stored secret. Tap 'Unlock Secret' or 'Connect' to use it.", LineKind.System)
        }
    }

    fun updateLabel(value: String) {
        uiState = uiState.copy(form = uiState.form.copy(label = value))
    }

    fun updateHost(value: String) {
        uiState = uiState.copy(form = uiState.form.copy(host = value))
    }

    fun updatePort(value: String) {
        uiState = uiState.copy(form = uiState.form.copy(port = value.filter(Char::isDigit).take(5)))
    }

    fun updateUsername(value: String) {
        uiState = uiState.copy(form = uiState.form.copy(username = value))
    }

    fun updateFingerprint(value: String) {
        uiState = uiState.copy(form = uiState.form.copy(fingerprint = value))
    }

    fun updateSecret(value: String) {
        uiState = uiState.copy(form = uiState.form.copy(secret = value))
    }

    fun toggleSaveHost() {
        uiState = uiState.copy(form = uiState.form.copy(saveHost = !uiState.form.saveHost))
    }

    fun toggleRememberSecret() {
        val nextValue = !uiState.form.rememberSecret
        uiState = uiState.copy(
            form = uiState.form.copy(
                rememberSecret = nextValue,
                hasStoredSecret = if (nextValue) uiState.form.hasStoredSecret else false
            )
        )
    }

    fun saveCurrentHost(activity: FragmentActivity?) {
        viewModelScope.launch {
            runCatching {
                persistCurrentHost(uiState.form, uiState.form.fingerprint, activity)
            }.onSuccess { persisted ->
                uiState = uiState.copy(
                    hosts = storage.loadHosts().ifEmpty { sampleHosts },
                    form = uiState.form.copy(
                        selectedHostId = persisted.id,
                        hasStoredSecret = biometricVault.hasSecret(persisted.id)
                    ),
                    statusMessage = "Host saved"
                )
                appendLine("Saved host ${persisted.label.ifBlank { persisted.host }} securely on device.", LineKind.System)
            }.onFailure { error ->
                appendLine(error.userMessage(), LineKind.Warning)
            }
        }
    }

    fun deleteSelectedHost() {
        val selectedHostId = uiState.form.selectedHostId ?: return
        storage.removeHost(selectedHostId)
        biometricVault.clearSecret(selectedHostId)
        val hosts = storage.loadHosts().ifEmpty { sampleHosts }
        uiState = uiState.copy(
            hosts = hosts,
            form = hosts.firstOrNull()?.toForm() ?: ConnectForm(),
            statusMessage = "Host removed"
        )
        appendLine("Removed saved host from local secure storage.", LineKind.Warning)
    }

    fun unlockStoredSecret(activity: FragmentActivity) {
        val hostId = uiState.form.selectedHostId ?: return
        viewModelScope.launch {
            runCatching {
                biometricVault.unlockSecret(hostId, activity)
            }.onSuccess { secret ->
                uiState = uiState.copy(
                    form = uiState.form.copy(secret = secret, hasStoredSecret = true),
                    statusMessage = "Secret unlocked"
                )
                appendLine("Saved secret released after biometric verification.", LineKind.System)
            }.onFailure { error ->
                appendLine(error.userMessage(), LineKind.Warning)
            }
        }
    }

    fun setAuthMode(mode: AuthMode) {
        uiState = uiState.copy(form = uiState.form.copy(authMode = mode))
    }

    fun updateFontSize(delta: Int) {
        val next = (uiState.terminalFontSize + delta).coerceIn(8, 30)
        uiState = uiState.copy(terminalFontSize = next)
    }

    fun loadSecretFromUri(contentResolver: android.content.ContentResolver, uri: android.net.Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                contentResolver.openInputStream(uri)?.use { it.bufferedReader().readText() }
            }.onSuccess { content ->
                if (content != null) {
                    withContext(Dispatchers.Main) {
                        updateSecret(content)
                        appendLine("Key material imported from file.", LineKind.System)
                    }
                }
            }.onFailure { error ->
                withContext(Dispatchers.Main) {
                    appendLine("Failed to load key: ${error.message}", LineKind.Warning)
                }
            }
        }
    }

    fun generateKeyPair() {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val jsch = JSch()
                val keyPair = KeyPair.genKeyPair(jsch, KeyPair.RSA, 2048)
                val privateKeyOut = ByteArrayOutputStream()
                keyPair.writePrivateKey(privateKeyOut)
                val publicKeyOut = ByteArrayOutputStream()
                keyPair.writePublicKey(publicKeyOut, "PocketSSH Generated Key")

                Pair(privateKeyOut.toString(), publicKeyOut.toString())
            }.onSuccess { (priv, pub) ->
                withContext(Dispatchers.Main) {
                    updateSecret(priv)
                    appendLine("Generated new RSA-2048 key pair.", LineKind.System)
                    appendLine("Public key (Add this to your server's authorized_keys):", LineKind.System)
                    appendLine(pub, LineKind.Output)
                }
            }.onFailure { error ->
                withContext(Dispatchers.Main) {
                    appendLine("Key generation failed: ${error.message}", LineKind.Warning)
                }
            }
        }
    }

    fun insertCommandPart(part: String) {
        uiState = uiState.copy(commandDraft = uiState.commandDraft + part)
    }

    fun updateCommandDraft(value: String) {
        uiState = uiState.copy(commandDraft = value)
    }

    fun copyPublicKeyToClipboard(context: android.content.Context) {
        val secret = uiState.form.secret
        if (secret.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val jsch = JSch()
                val kp = KeyPair.load(jsch, secret.toByteArray(), null as ByteArray?)
                val out = ByteArrayOutputStream()
                kp.writePublicKey(out, "PocketSSH")
                out.toString()
            }.onSuccess { pub ->
                withContext(Dispatchers.Main) {
                    val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    clipboard.setPrimaryClip(android.content.ClipData.newPlainText("PocketSSH Public Key", pub))
                    appendLine("Public key copied to clipboard.", LineKind.System)
                }
            }.onFailure { error ->
                withContext(Dispatchers.Main) {
                    appendLine("Failed to extract public key: ${error.message}", LineKind.Warning)
                }
            }
        }
    }

    fun connect(activity: FragmentActivity?) {
        val form = uiState.form
        if (form.host.isBlank() || form.username.isBlank() || form.port.isBlank()) {
            appendLine("Host, port, and username are required before connecting.", LineKind.Warning)
            return
        }

        viewModelScope.launch {
            var secretToUse = form.secret
            if (secretToUse.isBlank() && form.hasStoredSecret && activity != null) {
                appendLine("Attempting to auto-unlock stored credentials...", LineKind.System)
                val unlocked = runCatching {
                    biometricVault.unlockSecret(form.selectedHostId ?: "", activity)
                }.getOrNull()
                
                if (unlocked != null) {
                    secretToUse = unlocked
                    uiState = uiState.copy(form = uiState.form.copy(secret = unlocked))
                    appendLine("Credentials unlocked via biometrics.", LineKind.System)
                }
            }

            if (secretToUse.isBlank()) {
                appendLine("Authentication secret (password or key) is required.", LineKind.Warning)
                return@launch
            }

            uiState = uiState.copy(connecting = true)
            appendLine("Connecting as ${form.username} to ${form.host}:${form.port}...", LineKind.System)
            runCatching {
                repository.connect(uiState.form.copy(secret = secretToUse))
            }.onSuccess { result ->
                val persistedHost = if (form.saveHost) persistCurrentHost(form, result.fingerprint, activity) else null
                uiState = uiState.copy(
                    connecting = false,
                    connected = true,
                    activeHostLabel = form.label.ifBlank { form.host },
                    activeEndpoint = result.endpoint,
                    statusMessage = "Connected",
                    hosts = storage.loadHosts().ifEmpty { sampleHosts },
                    form = form.copy(
                        selectedHostId = persistedHost?.id ?: form.selectedHostId,
                        fingerprint = result.fingerprint,
                        hasStoredSecret = persistedHost?.id?.let(biometricVault::hasSecret) ?: form.hasStoredSecret
                    )
                )
            }.onFailure { error ->
                uiState = uiState.copy(
                    connecting = false,
                    connected = false,
                    activeHostLabel = null,
                    activeEndpoint = null,
                    statusMessage = "Connection failed"
                )
                appendLine(error.userMessage(), LineKind.Warning)
            }
        }
    }

    fun runCommand(command: String = uiState.commandDraft) {
        if (!uiState.connected) {
            appendLine("Connect to a host before sending commands.", LineKind.Warning)
            return
        }

        viewModelScope.launch {
            val input = command
            uiState = uiState.copy(commandDraft = "")
            runCatching {
                repository.sendInput(
                    input = input,
                    appendNewline = true,
                    localEcho = when {
                        input.isBlank() -> ""
                        else -> "$ $input"
                    }
                )
            }.onFailure { error ->
                appendLine(error.userMessage(), LineKind.Warning)
            }
        }
    }

    fun disconnect() {
        if (!uiState.connected) return
        viewModelScope.launch {
            repository.disconnect()
            uiState = uiState.copy(
                connected = false,
                connecting = false,
                activeHostLabel = null,
                activeEndpoint = null,
                statusMessage = "Disconnected"
            )
        }
    }

    override fun onCleared() {
        viewModelScope.launch(kotlinx.coroutines.NonCancellable) {
            runCatching { repository.disconnect() }
        }
        super.onCleared()
    }

    private fun appendLine(text: String, kind: LineKind) {
        uiState = uiState.copy(
            timeline = uiState.timeline + TerminalLine(System.nanoTime(), text, kind)
        )
    }

    companion object {
        fun factory(
            repository: SshSessionRepository,
            storage: SecureHostStorage,
            biometricVault: BiometricSecretVault
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SshViewModel(repository, storage, biometricVault) as T
                }
            }
        }
    }

    private suspend fun persistCurrentHost(
        form: ConnectForm,
        actualFingerprint: String,
        activity: FragmentActivity?
    ): HostProfile {
        val host = HostProfile(
            id = form.selectedHostId ?: storage.newHostId(),
            label = form.label.ifBlank { form.host },
            host = form.host.trim(),
            port = form.port.trim(),
            username = form.username.trim(),
            authMode = form.authMode,
            fingerprint = actualFingerprint,
            accent = uiState.hosts.firstOrNull { it.id == form.selectedHostId }?.accent ?: defaultAccentFor(form.authMode),
            summary = buildSummary(form, actualFingerprint)
        )
        storage.upsertHost(host)
        if (form.rememberSecret && form.secret.isNotBlank() && activity != null) {
            biometricVault.saveSecret(host.id, form.secret, activity)
        } else if (!form.rememberSecret) {
            biometricVault.clearSecret(host.id)
        }
        return host
    }
}

private fun Throwable.userMessage(): String {
    val raw = message?.trim()
    if (!raw.isNullOrBlank()) return raw
    return when (this) {
        is JSchException -> "SSH connection failed."
        else -> "Operation failed."
    }
}

private fun initialState(storage: SecureHostStorage, biometricVault: BiometricSecretVault): SshUiState {
    val hosts = storage.loadHosts().ifEmpty { sampleHosts }
    val first = hosts.first()
    val hasStoredSecret = biometricVault.hasSecret(first.id)
    return SshUiState(
        hosts = hosts,
        form = first.toForm().copy(
            secret = "",
            rememberSecret = hasStoredSecret,
            hasStoredSecret = hasStoredSecret
        )
    )
}

private fun defaultAccentFor(mode: AuthMode): Long {
    return if (mode == AuthMode.SshKey) 0xFFB8FF6D else 0xFF6DE1FF
}

private fun buildSummary(form: ConnectForm, fingerprint: String): String {
    val trustMode = if (fingerprint.isBlank()) "host key unpinned" else "host key recorded"
    val auth = if (form.authMode == AuthMode.SshKey) "key auth" else "password auth"
    return "$auth, $trustMode"
}
