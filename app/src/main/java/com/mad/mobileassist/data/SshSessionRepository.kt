package com.mad.mobileassist.data

import com.jcraft.jsch.ChannelExec
import com.jcraft.jsch.JSch
import com.jcraft.jsch.JSchException
import com.jcraft.jsch.Session
import com.mad.mobileassist.domain.AuthMode
import com.mad.mobileassist.domain.ConnectForm
import com.mad.mobileassist.domain.LineKind
import com.mad.mobileassist.domain.TerminalLine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.net.ConnectException
import java.net.InetSocketAddress
import java.net.Socket
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.Properties
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface SshSessionRepository {
    val terminalLines: Flow<TerminalLine>
    suspend fun connect(form: ConnectForm): ConnectResult
    suspend fun sendInput(input: String, appendNewline: Boolean = false, localEcho: String? = null)
    suspend fun disconnect()
}

data class ConnectResult(
    val fingerprint: String,
    val endpoint: String
)

private data class ExecResult(
    val lines: List<String>,
    val exitStatus: Int
)

class JschSshSessionRepository : SshSessionRepository {
    private val terminalProcessor = AnsiTerminalProcessor()
    private val _terminalLines = MutableSharedFlow<TerminalLine>(
        replay = 0,
        extraBufferCapacity = 128,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    override val terminalLines: Flow<TerminalLine> = _terminalLines.asSharedFlow()

    private var session: Session? = null
    private var workingDirectory: String? = null
    private val commandMutex = Mutex()

    override suspend fun connect(form: ConnectForm): ConnectResult = withContext(Dispatchers.IO) {
        disconnectInternal(emitLine = false)
        emit("Establishing encrypted channel to ${form.username.trim()}@${form.host.trim()}:${form.port}", LineKind.System)

        val jsch = JSch()
        jsch.removeAllIdentity()
        
        // Keep the offered auth methods narrow so the server does not count extra attempts.
        val preferredAuth = if (form.authMode == AuthMode.Password) {
            "password"
        } else {
            "publickey"
        }

        if (form.authMode == AuthMode.SshKey) {
            val keyMaterial = form.secret.trim()
            require(keyMaterial.isNotBlank()) { "Paste a private key to use key authentication." }
            jsch.addIdentity(
                form.label.ifBlank { "${form.username}@${form.host}" },
                keyMaterial.toByteArray(Charsets.UTF_8),
                null,
                null
            )
        }

        try {
            val port = form.port.toIntOrNull() ?: throw IllegalArgumentException("Port must be a valid number.")
            val host = form.host.trim()
            verifyTcpReachability(host, port)
            val sshSession = jsch.getSession(form.username.trim(), host, port)
            
            if (form.authMode == AuthMode.Password) {
                require(form.secret.isNotBlank()) { "Enter a password before connecting." }
                sshSession.setPassword(form.secret.toByteArray(Charsets.UTF_8))
            }

            val config = Properties().apply {
                put("StrictHostKeyChecking", "no")
                put("PreferredAuthentications", preferredAuth)
                put("IdentitiesOnly", "yes")
                put("gssapi-with-mic", "no")
                put("GSSAPIAuthentication", "no")
                put("NumberOfPasswordPrompts", "1")
            }
            sshSession.setConfig(config)
            sshSession.timeout = 15_000
            sshSession.connect(15_000)

            val hostKey = sshSession.hostKey ?: throw JSchException("Server did not present a host key.")
            val actualFingerprint = hostKey.getFingerPrint(jsch)
            validateFingerprint(form.fingerprint, actualFingerprint)
            session = sshSession
            workingDirectory = resolveInitialDirectory(sshSession)

            if (form.fingerprint.isNotBlank()) {
                emit("Host fingerprint verified: $actualFingerprint", LineKind.System)
            } else {
                emit("Host fingerprint: $actualFingerprint", LineKind.System)
            }
            emit("Session opened for ${form.username.trim()} on ${form.host.trim()}", LineKind.System)
            emit("Robust command mode enabled. Commands run one at a time over exec channels.", LineKind.System)
            ConnectResult(
                fingerprint = actualFingerprint,
                endpoint = "${form.username.trim()}@${form.host.trim()}:${form.port.trim()}"
            )
        } catch (error: Exception) {
            disconnectInternal(emitLine = false)
            throw error
        }
    }

    override suspend fun sendInput(input: String, appendNewline: Boolean, localEcho: String?) = withContext(Dispatchers.IO) {
        val sshSession = session ?: throw IllegalStateException("No active SSH session.")
        val command = if (appendNewline) input else input.trim()
        if (command.isBlank()) return@withContext
        if (!localEcho.isNullOrEmpty()) {
            emit(localEcho, LineKind.Input)
        }
        commandMutex.withLock {
            if (tryHandleDirectoryChange(sshSession, command)) return@withLock
            executeCommand(sshSession, command, workingDirectory)
        }
    }

    override suspend fun disconnect() = withContext(Dispatchers.IO) {
        disconnectInternal(emitLine = true)
    }

    private suspend fun disconnectInternal(emitLine: Boolean) {
        val hadActiveConnection = session != null
        runCatching { session?.disconnect() }
        session = null
        workingDirectory = null
        if (emitLine && hadActiveConnection) {
            emit("Connection closed.", LineKind.Warning)
        }
    }

    private suspend fun executeCommand(sshSession: Session, command: String, cwd: String? = null): ExecResult {
        val channel = sshSession.openChannel("exec") as ChannelExec
        val emittedLines = mutableListOf<String>()
        try {
            channel.setCommand(buildExecCommand(command, cwd))
            channel.setInputStream(null)
            val stdout = channel.inputStream
            val stderr = channel.extInputStream
            channel.connect(10_000)

            while (true) {
                var emitted = false
                emitted = drainStream(stdout, emittedLines) || emitted
                emitted = drainStream(stderr, emittedLines) || emitted

                if (channel.isClosed) {
                    drainStream(stdout, emittedLines)
                    drainStream(stderr, emittedLines)
                    break
                }
                if (!emitted) {
                    delay(25)
                }
            }

            terminalProcessor.flush().forEach {
                emittedLines += it
                emit(it, LineKind.Output)
            }
            val status = channel.exitStatus
            if (status > 0) {
                emit("Command exited with status $status.", LineKind.Warning)
            }
            return ExecResult(emittedLines, status)
        } catch (_: CancellationException) {
            return ExecResult(emittedLines, -1)
        } finally {
            runCatching { channel.disconnect() }
        }
    }

    private fun validateFingerprint(pinnedFingerprint: String, actualFingerprint: String) {
        val expected = pinnedFingerprint.trim()
        if (expected.isBlank()) return
        if (!normalizeFingerprint(expected).equals(normalizeFingerprint(actualFingerprint), ignoreCase = true)) {
            throw JSchException("Host fingerprint mismatch. Expected $expected but server presented $actualFingerprint")
        }
    }

    private fun normalizeFingerprint(value: String): String {
        return value.replace(":", "").replace("-", "").trim()
    }

    private suspend fun emit(text: String, kind: LineKind) {
        _terminalLines.emit(TerminalLine(System.nanoTime(), text, kind))
    }

    private suspend fun drainStream(stream: InputStream, emittedLines: MutableList<String>): Boolean {
        val available = stream.available()
        if (available <= 0) return false

        val buffer = ByteArray(minOf(available, 4096))
        val count = stream.read(buffer)
        if (count <= 0) return false

        terminalProcessor.process(String(buffer, 0, count, Charsets.UTF_8))
            .forEach {
                emittedLines += it
                emit(it, LineKind.Output)
            }
        return true
    }

    private fun buildExecCommand(command: String, cwd: String? = null): String {
        val changeDir = if (cwd.isNullOrBlank()) "" else "cd ${shellQuote(cwd)} && "
        val wrapped = "export TERM=dumb PAGER=cat SYSTEMD_PAGER=cat SYSTEMD_COLORS=0 LANG=C.UTF-8 LC_ALL=C.UTF-8; ${changeDir}$command 2>&1"
        return "sh -lc ${shellQuote(wrapped)}"
    }

    private fun shellQuote(value: String): String {
        return "'" + value.replace("'", "'\"'\"'") + "'"
    }

    private fun verifyTcpReachability(host: String, port: Int) {
        try {
            Socket().use { socket ->
                socket.connect(InetSocketAddress(host, port), 5_000)
            }
        } catch (_: UnknownHostException) {
            throw JSchException("Host '$host' could not be resolved. Check the address or use the laptop's LAN/VPN IP.")
        } catch (_: SocketTimeoutException) {
            throw JSchException("Timed out reaching $host:$port. The phone cannot reach the laptop's SSH port.")
        } catch (_: ConnectException) {
            throw JSchException("Connection to $host:$port was refused. SSH is not listening there or a firewall blocked it.")
        }
    }

    private suspend fun resolveInitialDirectory(sshSession: Session): String? {
        val result = executeCommand(sshSession, "pwd")
        return result.lines.lastOrNull()?.trim()?.takeIf { it.isNotBlank() }
    }

    private suspend fun tryHandleDirectoryChange(sshSession: Session, command: String): Boolean {
        val trimmed = command.trim()
        if (!trimmed.startsWith("cd")) return false
        val args = trimmed.removePrefix("cd").trim()
        if (args.contains("&&") || args.contains(";") || args.contains("|")) return false

        val target = when {
            args.isBlank() -> "~"
            else -> args
        }
        val result = executeCommand(
            sshSession,
            "cd $target && pwd",
            workingDirectory
        )
        if (result.exitStatus == 0) {
            val newDirectory = result.lines.lastOrNull()?.trim().orEmpty()
            if (newDirectory.isNotBlank()) {
                workingDirectory = newDirectory
                emit("Working directory: $newDirectory", LineKind.System)
            }
        }
        return true
    }
}
