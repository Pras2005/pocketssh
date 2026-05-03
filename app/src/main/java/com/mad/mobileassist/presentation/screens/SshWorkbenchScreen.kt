package com.mad.mobileassist.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mad.mobileassist.presentation.SshViewModel
import com.mad.mobileassist.presentation.components.ConnectFields
import com.mad.mobileassist.presentation.components.HostActions
import com.mad.mobileassist.presentation.components.HostCarousel
import com.mad.mobileassist.presentation.components.SectionTitle
import com.mad.mobileassist.presentation.components.TerminalPanel
import com.mad.mobileassist.presentation.components.TouchBar

@Composable
fun SshWorkbenchScreen(
    viewModel: SshViewModel,
    hostActivity: FragmentActivity?
) {
    val uiState = viewModel.uiState
    val context = LocalContext.current

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            uri?.let { viewModel.loadSecretFromUri(context.contentResolver, it) }
        }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFEDE7DD), Color(0xFFD6E1D5), Color(0xFFE9E2D5))
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF101614))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Dns,
                                contentDescription = null,
                                tint = Color(0xFFB7CDBF)
                            )
                            Text(
                                text = "SSH Console",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFFF3F7F4),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = uiState.activeEndpoint ?: "No active session",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFB7CDBF)
                        )
                        Text(
                            text = "Status: ${uiState.statusMessage}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFE4ECE7)
                        )
                    }
                }
            }
            item {
                SectionTitle(
                    title = "Saved Hosts",
                    subtitle = "Select a saved host to load its connection settings."
                )
            }
            item {
                HostCarousel(
                    hosts = uiState.hosts,
                    onSelect = viewModel::applyHost
                )
            }
            item {
                Card(
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF4F1EA))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        SectionTitle(
                            title = "Connection",
                            subtitle = "Enter host, authentication, and optional host key verification."
                        )
                        ConnectFields(
                            form = uiState.form,
                            onLabelChange = viewModel::updateLabel,
                            onHostChange = viewModel::updateHost,
                            onPortChange = viewModel::updatePort,
                            onUsernameChange = viewModel::updateUsername,
                            onFingerprintChange = viewModel::updateFingerprint,
                            onSecretChange = viewModel::updateSecret,
                            onToggleSaveHost = viewModel::toggleSaveHost,
                            onToggleRememberSecret = viewModel::toggleRememberSecret,
                            onAuthModeChange = viewModel::setAuthMode,
                            onImportKey = { filePicker.launch(arrayOf("*/*")) },
                            onGenerateKey = viewModel::generateKeyPair,
                            onCopyPublicKey = { viewModel.copyPublicKeyToClipboard(context) }
                        )
                        HostActions(
                            canDelete = uiState.form.selectedHostId != null,
                            hasStoredSecret = uiState.form.hasStoredSecret && hostActivity != null,
                            onSave = { viewModel.saveCurrentHost(hostActivity) },
                            onUnlockStoredSecret = {
                                if (hostActivity != null) {
                                    viewModel.unlockStoredSecret(hostActivity)
                                }
                            },
                            onDelete = viewModel::deleteSelectedHost
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = { viewModel.connect(hostActivity) },
                                enabled = !uiState.connecting,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Link, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(if (uiState.connecting) "Connecting..." else "Connect")
                            }
                            Button(
                                onClick = viewModel::disconnect,
                                enabled = uiState.connected,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Disconnect")
                            }
                        }
                    }
                }
            }
            item {
                TerminalPanel(
                    lines = uiState.timeline,
                    fontSize = uiState.terminalFontSize,
                    onFontSizeChange = viewModel::updateFontSize
                )
            }
            item {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF4F1EA))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        SectionTitle(
                            title = "Command Runner",
                            subtitle = "Run robust remote commands over SSH. Each command executes in a fresh channel."
                        )
                        TouchBar(onInsertText = viewModel::insertCommandPart)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = uiState.commandDraft,
                                onValueChange = viewModel::updateCommandDraft,
                                modifier = Modifier.weight(1f),
                                label = { Text("Command") },
                                singleLine = true
                            )
                            Button(onClick = { viewModel.runCommand() }) {
                                Icon(Icons.Rounded.Send, contentDescription = null)
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            uiState.quickCommands.forEach { command ->
                                AssistChip(
                                    onClick = { viewModel.runCommand(command) },
                                    label = { Text(command) }
                                )
                            }
                        }
                    }
                }
            }
            item {
                Spacer(
                    modifier = Modifier
                        .height(18.dp)
                        .navigationBarsPadding()
                )
            }
        }
    }
}
