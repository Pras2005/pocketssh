package com.mad.mobileassist.domain

enum class AuthMode {
    SshKey,
    Password
}

data class HostProfile(
    val id: String,
    val label: String,
    val host: String,
    val port: String,
    val username: String,
    val authMode: AuthMode,
    val fingerprint: String,
    val accent: Long,
    val summary: String
)

data class ConnectForm(
    val selectedHostId: String? = null,
    val label: String = "",
    val host: String = "",
    val port: String = "22",
    val username: String = "",
    val authMode: AuthMode = AuthMode.SshKey,
    val fingerprint: String = "",
    val secret: String = "",
    val saveHost: Boolean = true,
    val rememberSecret: Boolean = false,
    val hasStoredSecret: Boolean = false
)

enum class LineKind {
    System,
    Input,
    Output,
    Warning
}

data class TerminalLine(
    val id: Long,
    val text: String,
    val kind: LineKind
)

data class SshUiState(
    val hosts: List<HostProfile> = sampleHosts,
    val form: ConnectForm = sampleHosts.first().toForm(),
    val activeHostLabel: String? = null,
    val activeEndpoint: String? = null,
    val connected: Boolean = false,
    val connecting: Boolean = false,
    val backendRequired: Boolean = false,
    val statusMessage: String = "Ready",
    val quickCommands: List<String> = listOf(
        "pwd",
        "ls -la",
        "git status",
        "docker ps",
        "journalctl -n 50"
    ),
    val commandDraft: String = "",
    val terminalFontSize: Int = 14,
    val snippets: List<Snippet> = defaultSnippets(),
    val timeline: List<TerminalLine> = defaultTerminalLines(),
    val backendSummary: String = "Direct SSH from the device."
)

data class Snippet(
    val label: String,
    val command: String,
    val icon: String // Just a label/category for now
)

fun defaultSnippets(): List<Snippet> = listOf(
    Snippet("Health Check", "df -h && top -b -n1 | head -n 20 && docker ps", "MedicalServices"),
    Snippet("Logs (Tail)", "journalctl -f -u ", "List"),
    Snippet("System Info", "uname -a && uptime", "Info"),
    Snippet("Network", "ip addr && ss -tulpn", "Router")
)

fun HostProfile.toForm(): ConnectForm = ConnectForm(
    selectedHostId = id,
    label = label,
    host = host,
    port = port,
    username = username,
    authMode = authMode,
    fingerprint = fingerprint,
    secret = "",
    saveHost = true,
    rememberSecret = false,
    hasStoredSecret = false
)

fun defaultTerminalLines(): List<TerminalLine> = listOf(
    TerminalLine(1, "PocketSSH ready.", LineKind.System),
    TerminalLine(2, "Direct device-to-server SSH is the default architecture.", LineKind.System),
    TerminalLine(3, "Connect to a host to begin a terminal session.", LineKind.Warning)
)

val sampleHosts = listOf(
    HostProfile(
        id = "fedora-lab",
        label = "Fedora Lab",
        host = "100.102.8.14",
        port = "22",
        username = "admin",
        authMode = AuthMode.SshKey,
        fingerprint = "SHA256:nD0a4Vw6aW7TQ2gQj6mS9oVjB6y5n2nTQx4Lk4mQz2I",
        accent = 0xFFB8FF6D,
        summary = "VPN reachable workstation with stable host key"
    ),
    HostProfile(
        id = "raspi-edge",
        label = "Raspberry Pi",
        host = "192.168.0.42",
        port = "22",
        username = "pi",
        authMode = AuthMode.Password,
        fingerprint = "SHA256:3Q4QEz5Lx38u0B1Y5S7nM9fWf5qgN0rU0Lj3vNQ7S7Q",
        accent = 0xFF6DE1FF,
        summary = "LAN node for quick service checks and deploys"
    ),
    HostProfile(
        id = "build-box",
        label = "Build Box",
        host = "ssh.example.net",
        port = "2222",
        username = "deploy",
        authMode = AuthMode.SshKey,
        fingerprint = "SHA256:sE8yTg2eX5Qw5fM5E7bL2dD2f9oH4vE1pN1bJ4cKz3Q",
        accent = 0xFFFFC56D,
        summary = "Internet-facing host behind firewall allowlist"
    )
)
