package com.io.github.com.ralvanos.mydose.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.io.github.com.ralvanos.mydose.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    settingsVm: SettingsViewModel
) {
    val context = LocalContext.current
    val customBubbles by settingsVm.customBubbles.collectAsState()
    val hideCommonExamples by settingsVm.hideCommonExamples.collectAsState()
    val backupInProgress by settingsVm.backupInProgress.collectAsState()
    var newBubbleName by remember { mutableStateOf("") }
    var showImportConfirm by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult

        val outputStream =
            try {
                context.contentResolver.openOutputStream(uri)
            } catch (_: Exception) {
                null
            }

        if (outputStream == null) {
            Toast.makeText(context, "Export failed. Please try again.", Toast.LENGTH_SHORT).show()
            return@rememberLauncherForActivityResult
        }

        settingsVm.exportBackup(
            outputStream = outputStream,
            onSuccess = { Toast.makeText(context, "Backup exported", Toast.LENGTH_SHORT).show() },
            onError = { Toast.makeText(context, "Export failed. Please try again.", Toast.LENGTH_SHORT).show() }
        )
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult

        val inputStream =
            try {
                context.contentResolver.openInputStream(uri)
            } catch (_: Exception) {
                null
            }

        if (inputStream == null) {
            Toast.makeText(context, "Restore failed. Check the file and try again.", Toast.LENGTH_SHORT).show()
            return@rememberLauncherForActivityResult
        }

        settingsVm.importBackup(
            inputStream = inputStream,
            onSuccess = { Toast.makeText(context, "Backup restored", Toast.LENGTH_SHORT).show() },
            onError = { Toast.makeText(context, "Restore failed. Check the file and try again.", Toast.LENGTH_SHORT).show() }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Appearance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hide Common Examples", style = MaterialTheme.typography.bodyLarge)
                        Text("Hide the predefined list of supplements in Add Dose screen.", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = hideCommonExamples,
                        onCheckedChange = { settingsVm.setHideCommonExamples(it) }
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Backup & Restore", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Export or import your data in JSON format.", style = MaterialTheme.typography.bodySmall)

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (!backupInProgress) {
                                exportLauncher.launch("mydose_backup.json")
                            }
                        },
                        enabled = !backupInProgress,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (backupInProgress) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Download, contentDescription = "Export backup")
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("Export JSON")
                    }
                    OutlinedButton(
                        onClick = {
                            if (!backupInProgress) {
                                showImportConfirm = true
                            }
                        },
                        enabled = !backupInProgress,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (backupInProgress) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Upload, contentDescription = "Import backup")
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("Import JSON")
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Custom Quick-Log Bubbles", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("These will always appear in your Add Dose screen.", style = MaterialTheme.typography.bodySmall)

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    customBubbles.forEach { bubble ->
                        InputChip(
                            selected = false,
                            onClick = { },
                            label = { Text(bubble) },
                            trailingIcon = {
                                IconButton(onClick = { settingsVm.removeCustomBubble(bubble) }, modifier = Modifier.padding(0.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = "Remove", modifier = Modifier.padding(4.dp))
                                }
                            }
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newBubbleName,
                        onValueChange = { newBubbleName = it },
                        label = { Text("New bubble name") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    IconButton(
                        onClick = {
                            if (newBubbleName.isNotBlank()) {
                                settingsVm.addCustomBubble(newBubbleName.trim())
                                newBubbleName = ""
                            }
                        },
                        enabled = newBubbleName.isNotBlank()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add")
                    }
                }
            }
        }
    }

    if (showImportConfirm) {
        AlertDialog(
            onDismissRequest = { showImportConfirm = false },
            title = { Text("Restore backup?") },
            text = {
                Text(
                    "Importing will replace all doses, reminders, and custom quick-log bubbles with the backup data. This cannot be undone.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showImportConfirm = false
                        importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                    },
                ) {
                    Text("Import")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportConfirm = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}
