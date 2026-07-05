@file:OptIn(ExperimentalMaterial3Api::class)

package com.io.github.com.ralvanos.mydose.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.io.github.com.ralvanos.mydose.data.ReminderEntity
import com.io.github.com.ralvanos.mydose.notifications.ReminderPermissions
import com.io.github.com.ralvanos.mydose.ui.quickSelectDoseNames
import com.io.github.com.ralvanos.mydose.viewmodel.ReminderViewModel
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun rememberReminderPermissionRequest(
    onGranted: () -> Unit,
    onDenied: () -> Unit = {},
): () -> Unit {
    val context = LocalContext.current
    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) onGranted() else onDenied()
        }
    return {
        if (ReminderPermissions.needsNotificationPermissionRequest() &&
            !ReminderPermissions.hasNotificationPermission(context)
        ) {
            permissionLauncher.launch(ReminderPermissions.NOTIFICATION_PERMISSION)
        } else {
            onGranted()
        }
    }
}

@Composable
fun ReminderScreen(
    onBack: () -> Unit,
    reminderVm: ReminderViewModel,
    recentDoseNames: List<String> = emptyList(),
) {
    val reminders by reminderVm.reminders.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingReminder by remember { mutableStateOf<ReminderEntity?>(null) }
    var pendingEnableReminder by remember { mutableStateOf<ReminderEntity?>(null) }
    var exactAlarmBannerDismissed by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var hasNotificationPermission by remember {
        mutableStateOf(ReminderPermissions.hasNotificationPermission(context))
    }
    var canScheduleExact by remember {
        mutableStateOf(ReminderPermissions.canScheduleExactAlarms(context))
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    hasNotificationPermission = ReminderPermissions.hasNotificationPermission(context)
                    canScheduleExact = ReminderPermissions.canScheduleExactAlarms(context)
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val requestPermission =
        rememberReminderPermissionRequest(
            onGranted = { showAddDialog = true },
            onDenied = {
                scope.launch {
                    snackbarHostState.showSnackbar("Notification permission is required for reminders")
                }
            },
        )

    val requestPermissionForToggle =
        rememberReminderPermissionRequest(
            onGranted = {
                pendingEnableReminder?.let { reminder ->
                    reminderVm.updateReminder(reminder.copy(enabled = true))
                    pendingEnableReminder = null
                }
            },
            onDenied = {
                pendingEnableReminder = null
                scope.launch {
                    snackbarHostState.showSnackbar("Notification permission is required for reminders")
                }
            },
        )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dose Reminders") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = requestPermission) {
                Icon(Icons.Default.Add, contentDescription = "Add Reminder")
            }
        },
    ) { padding ->
        LazyColumn(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                ReminderHealthCard(
                    hasNotificationPermission = hasNotificationPermission,
                    canScheduleExactAlarms = canScheduleExact,
                    onRequestNotificationPermission = requestPermission,
                    onOpenExactAlarmSettings = { ReminderPermissions.openExactAlarmSettings(context) },
                )
            }

            if (!canScheduleExact && !exactAlarmBannerDismissed) {
                item {
                    ExactAlarmBanner(
                        onOpenSettings = { ReminderPermissions.openExactAlarmSettings(context) },
                        onDismiss = { exactAlarmBannerDismissed = true },
                    )
                }
            }

            if (reminders.isEmpty()) {
                item {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                        )
                        Text(
                            "No reminders set",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                items(reminders, key = { it.id }) { reminder ->
                    val dismissState =
                        rememberSwipeToDismissBoxState(
                            confirmValueChange = {
                                if (it == SwipeToDismissBoxValue.EndToStart) {
                                    reminderVm.deleteReminder(reminder)
                                    true
                                } else {
                                    false
                                }
                            },
                        )

                    SwipeToDismissBox(
                        state = dismissState,
                        enableDismissFromStartToEnd = false,
                        backgroundContent = {
                            val color by animateColorAsState(
                                when (dismissState.targetValue) {
                                    SwipeToDismissBoxValue.Settled -> Color.Transparent
                                    else -> MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                                },
                                label = "dismissColor",
                            )
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(color)
                                    .padding(horizontal = 20.dp),
                                contentAlignment = Alignment.CenterEnd,
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.White)
                            }
                        },
                    ) {
                        ReminderItem(
                            reminder = reminder,
                            onClick = { editingReminder = reminder },
                            onToggle = { enabled ->
                                if (enabled) {
                                    pendingEnableReminder = reminder
                                    requestPermissionForToggle()
                                } else {
                                    reminderVm.updateReminder(reminder.copy(enabled = false))
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddReminderDialog(
            recentDoseNames = recentDoseNames,
            onDismiss = { showAddDialog = false },
            onConfirm = { name, hour, minute ->
                reminderVm.addReminder(
                    name,
                    hour,
                    minute,
                    onDuplicate = {
                        scope.launch {
                            snackbarHostState.showSnackbar("A reminder for '$name' at that time already exists.")
                        }
                    },
                )
                showAddDialog = false
            },
        )
    }

    editingReminder?.let { reminder ->
        AddReminderDialog(
            dialogTitle = "Edit Dose Reminder",
            initialName = reminder.doseName,
            initialHour = reminder.hour,
            initialMinute = reminder.minute,
            recentDoseNames = recentDoseNames,
            onDismiss = { editingReminder = null },
            onConfirm = { name, hour, minute ->
                reminderVm.editReminder(
                    reminder,
                    name,
                    hour,
                    minute,
                    onDuplicate = {
                        scope.launch {
                            snackbarHostState.showSnackbar("A reminder for '$name' at that time already exists.")
                        }
                    },
                )
                editingReminder = null
            },
        )
    }
}

@Composable
private fun ReminderHealthCard(
    hasNotificationPermission: Boolean,
    canScheduleExactAlarms: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Reminder Health", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            HealthStatusRow(
                label = "Notifications",
                ok = hasNotificationPermission,
                okText = "Allowed",
                issueText = "Permission needed",
                actionLabel = if (!hasNotificationPermission) "Grant" else null,
                onAction = onRequestNotificationPermission,
            )
            HealthStatusRow(
                label = "Exact alarms",
                ok = canScheduleExactAlarms,
                okText = "Allowed",
                issueText = "May fire late",
                actionLabel = if (!canScheduleExactAlarms) "Settings" else null,
                onAction = onOpenExactAlarmSettings,
            )
            if (!hasNotificationPermission || !canScheduleExactAlarms) {
                Text(
                    "Enable both for reliable dose reminders.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun HealthStatusRow(
    label: String,
    ok: Boolean,
    okText: String,
    issueText: String,
    actionLabel: String?,
    onAction: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                if (ok) okText else issueText,
                style = MaterialTheme.typography.bodySmall,
                color = if (ok) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            )
            if (actionLabel != null) {
                TextButton(onClick = onAction) { Text(actionLabel) }
            }
        }
    }
}

@Composable
private fun ExactAlarmBanner(
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(end = 8.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Exact alarms not allowed",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Text(
                    "Reminders may be delayed. Allow exact alarms in system settings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
                OutlinedButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.padding(top = 8.dp),
                ) {
                    Text("Open settings")
                }
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Dismiss")
            }
        }
    }
}

@Composable
fun ReminderItem(
    reminder: ReminderEntity,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit = {},
) {
    val timeLabel = String.format("%02d:%02d", reminder.hour, reminder.minute)
    val switchDescription =
        if (reminder.enabled) {
            "Disable reminder for ${reminder.doseName} at $timeLabel"
        } else {
            "Enable reminder for ${reminder.doseName} at $timeLabel"
        }

    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(
            modifier =
                Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(reminder.doseName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    timeLabel,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Switch(
                checked = reminder.enabled,
                onCheckedChange = onToggle,
                modifier = Modifier.semantics { contentDescription = switchDescription },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddReminderDialog(
    initialName: String = "",
    initialHour: Int? = null,
    initialMinute: Int? = null,
    dialogTitle: String = "Set Dose Reminder",
    recentDoseNames: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onConfirm: (String, Int, Int) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    val now = Calendar.getInstance()
    val timeState =
        rememberTimePickerState(
            initialHour = initialHour ?: now.get(Calendar.HOUR_OF_DAY),
            initialMinute = initialMinute ?: now.get(Calendar.MINUTE),
            is24Hour = false,
        )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(dialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Medication/Supplement Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )

                val displayNames =
                    remember(recentDoseNames) {
                        quickSelectDoseNames(recentDoseNames)
                    }

                Text("Quick Select:", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(displayNames) { qName ->
                        AssistChip(
                            onClick = { name = qName },
                            label = { Text(qName) },
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimePicker(state = timeState)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name, timeState.hour, timeState.minute) },
                enabled = name.isNotBlank(),
            ) {
                Text("Save Reminder")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
