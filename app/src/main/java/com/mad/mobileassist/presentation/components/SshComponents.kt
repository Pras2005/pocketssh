package com.mad.mobileassist.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.input.pointer.pointerInput
import com.mad.mobileassist.domain.Snippet
import kotlin.math.roundToInt
import com.mad.mobileassist.domain.AuthMode
import com.mad.mobileassist.domain.ConnectForm
import com.mad.mobileassist.domain.HostProfile
import com.mad.mobileassist.domain.LineKind
import com.mad.mobileassist.domain.TerminalLine

@Composable
fun HostCarousel(
    hosts: List<HostProfile>,
    onSelect: (HostProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        hosts.forEach { host ->
            Card(
                onClick = { onSelect(host) },
                modifier = Modifier.width(260.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF4F0E8))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(host.accent))
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = host.label,
                            color = Color(0xFF101312),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Text(
                        text = "${host.username}@${host.host}:${host.port}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF18201C)
                    )
                    Text(
                        text = host.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF535F57)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(
                            onClick = { onSelect(host) },
                            label = { Text(if (host.authMode == AuthMode.SshKey) "SSH Key" else "Password") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Memory,
                                    contentDescription = null
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = Color(0xFFE7E2D8),
                                labelColor = Color(0xFF243029)
                            )
                        )
                        AssistChip(
                            onClick = { onSelect(host) },
                            label = { Text("Use") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowOutward,
                                    contentDescription = null
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ConnectFields(
    form: ConnectForm,
    onLabelChange: (String) -> Unit,
    onHostChange: (String) -> Unit,
    onPortChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onFingerprintChange: (String) -> Unit,
    onSecretChange: (String) -> Unit,
    onToggleSaveHost: () -> Unit,
    onToggleRememberSecret: () -> Unit,
    onAuthModeChange: (AuthMode) -> Unit,
    onImportKey: () -> Unit,
    onGenerateKey: () -> Unit,
    onCopyPublicKey: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedTextField(
            value = form.label,
            onValueChange = onLabelChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Name") },
            singleLine = true
        )
        OutlinedTextField(
            value = form.host,
            onValueChange = onHostChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Host or IP") },
            singleLine = true
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = form.port,
                onValueChange = onPortChange,
                modifier = Modifier.weight(0.33f),
                label = { Text("Port") },
                singleLine = true
            )
            OutlinedTextField(
                value = form.username,
                onValueChange = onUsernameChange,
                modifier = Modifier.weight(0.67f),
                label = { Text("Username") },
                singleLine = true
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AuthMode.entries.forEach { mode ->
                AssistChip(
                    onClick = { onAuthModeChange(mode) },
                    label = { Text(if (mode == AuthMode.SshKey) "SSH Key" else "Password") },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (form.authMode == mode) Color(0xFF18211C) else Color(0xFFEDE7DE),
                        labelColor = if (form.authMode == mode) Color(0xFFF2FFEF) else Color(0xFF233129)
                    )
                )
            }
        }
        if (form.authMode == AuthMode.SshKey) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AssistChip(
                    onClick = onImportKey,
                    label = { Text("Import File") }
                )
                AssistChip(
                    onClick = onGenerateKey,
                    label = { Text("Generate New") }
                )
                AssistChip(
                    onClick = onCopyPublicKey,
                    enabled = form.secret.isNotBlank(),
                    label = { Text("Copy Public Key") }
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AssistChip(
                onClick = onToggleSaveHost,
                label = { Text(if (form.saveHost) "Save Host" else "Do Not Save") },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = if (form.saveHost) Color(0xFF1D2A22) else Color(0xFFEDE7DE),
                    labelColor = if (form.saveHost) Color(0xFFF2FFEF) else Color(0xFF233129)
                )
            )
            AssistChip(
                onClick = onToggleRememberSecret,
                label = { Text(if (form.rememberSecret) "Remember Secret" else "Do Not Remember Secret") },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = if (form.rememberSecret) Color(0xFF1D2A22) else Color(0xFFEDE7DE),
                    labelColor = if (form.rememberSecret) Color(0xFFF2FFEF) else Color(0xFF233129)
                )
            )
        }
        OutlinedTextField(
            value = form.fingerprint,
            onValueChange = onFingerprintChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Host Fingerprint") },
            supportingText = { Text("Optional. If set, the server key must match this value.") }
        )
        OutlinedTextField(
            value = form.secret,
            onValueChange = onSecretChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(if (form.authMode == AuthMode.SshKey) "Private Key" else "Password") },
            visualTransformation = if (form.authMode == AuthMode.Password) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = if (form.authMode == AuthMode.Password) {
                KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    capitalization = KeyboardCapitalization.None,
                    autoCorrectEnabled = false
                )
            } else {
                KeyboardOptions.Default
            },
            minLines = if (form.authMode == AuthMode.SshKey) 6 else 1,
            maxLines = if (form.authMode == AuthMode.SshKey) 8 else 1,
            supportingText = {
                Text(
                    if (form.authMode == AuthMode.SshKey) {
                        "Paste OpenSSH or PEM private key material."
                    } else {
                        if (form.rememberSecret) {
                            "Stored locally. Biometric unlock is required before use."
                        } else {
                            "Used for the current session only."
                        }
                    }
                )
            }
        )
    }
}

@Composable
fun HostActions(
    canDelete: Boolean,
    hasStoredSecret: Boolean,
    onSave: () -> Unit,
    onUnlockStoredSecret: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onSave,
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Rounded.Save, contentDescription = null)
            Text("Save Host")
        }
        Button(
            onClick = onUnlockStoredSecret,
            enabled = hasStoredSecret,
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Rounded.Fingerprint, contentDescription = null)
            Text("Unlock Secret")
        }
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onDelete,
            enabled = canDelete,
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Rounded.Delete, contentDescription = null)
            Text("Delete Host")
        }
    }
}

@Composable
fun TouchBar(
    onInsertText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val insertKeys = listOf("|", "&&", " > ", " < ", ";", "/", "\\", "_", "-", "*", "~")
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        insertKeys.forEach { key ->
            AssistChip(
                onClick = { onInsertText(key) },
                label = { Text(key, fontFamily = FontFamily.Monospace) },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = Color(0xFF1D2A22),
                    labelColor = Color(0xFFB9FF87)
                )
            )
        }
    }
}

@Composable
fun SnippetRow(
    snippets: List<Snippet>,
    onSnippetClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        snippets.forEach { snippet ->
            Card(
                onClick = { onSnippetClick(snippet.command) },
                modifier = Modifier.width(180.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE7E2D8))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Memory, // Placeholder icon
                        contentDescription = null,
                        tint = Color(0xFF2E3D34)
                    )
                    Text(
                        text = snippet.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFF101312),
                        maxLines = 1
                    )
                    Text(
                        text = snippet.command,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF535F57),
                        maxLines = 2,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
fun TerminalPanel(
    lines: List<TerminalLine>,
    fontSize: Int,
    onFontSizeChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(lines.size) {
        if (lines.isNotEmpty()) {
            listState.animateScrollToItem(lines.lastIndex)
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(400.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0D1210))
    ) {
        Column(
            modifier = Modifier
                .padding(18.dp)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Terminal",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFFE8FFF0)
                )
                Text(
                    text = "${fontSize}pt",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF7ED7AC)
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF08100D))
                    .border(1.dp, Color(0xFF1D3025), RoundedCornerShape(22.dp))
                    .pointerInput(Unit) {
                        detectTransformGestures { _, _, zoom, _ ->
                            if (zoom != 1f) {
                                onFontSizeChange(if (zoom > 1f) 1 else -1)
                            }
                        }
                    }
                    .padding(12.dp)
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(lines) { line ->
                        Text(
                            text = line.text,
                            color = when (line.kind) {
                                LineKind.System -> Color(0xFF7ED7AC)
                                LineKind.Input -> Color(0xFFE9F9A2)
                                LineKind.Output -> Color(0xFFE4F2E8)
                                LineKind.Warning -> Color(0xFFFFB480)
                            },
                            fontFamily = FontFamily.Monospace,
                            fontSize = fontSize.sp,
                            style = MaterialTheme.typography.bodySmall,
                            lineHeight = (fontSize * 1.2).sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SectionTitle(
    title: String,
    subtitle: String,
    titleColor: Color = Color(0xFF1A211D),
    subtitleColor: Color = Color(0xFF5A645F)
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = titleColor
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = subtitleColor
        )
    }
}
