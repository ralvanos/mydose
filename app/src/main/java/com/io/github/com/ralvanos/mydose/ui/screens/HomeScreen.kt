package com.io.github.com.ralvanos.mydose.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.io.github.com.ralvanos.mydose.data.DoseLogEntity
import com.io.github.com.ralvanos.mydose.ui.util.formatDoseTime
import com.io.github.com.ralvanos.mydose.viewmodel.ReminderViewModel
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    logs: List<DoseLogEntity>,
    onOpenDose: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenHistory: () -> Unit,
    onDeleteDose: (DoseLogEntity) -> Unit,
    reminderVm: ReminderViewModel,
    modifier: Modifier = Modifier,
    recentDoseNames: List<String> = emptyList(),
) {
    val todayStartMillis = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    var startDateMillis by remember { mutableStateOf<Long?>(todayStartMillis) }
    var endDateMillis by remember { mutableStateOf<Long?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var isRangeMode by remember { mutableStateOf(false) }

    var reminderData by remember { mutableStateOf<Pair<String, Long>?>(null) }
    var pendingReminderData by remember { mutableStateOf<Pair<String, Long>?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val requestReminderPermission =
        rememberReminderPermissionRequest(
            onGranted = {
                reminderData = pendingReminderData
                pendingReminderData = null
            },
            onDenied = {
                pendingReminderData = null
                scope.launch {
                    snackbarHostState.showSnackbar("Notification permission is required for reminders")
                }
            },
        )

    val consolidatedLogs = remember(logs, startDateMillis, endDateMillis) {
        consolidateDoseLogs(logs, startDateMillis, endDateMillis)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { },
                actions = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = "Filter by date")
                    }

                    IconButton(onClick = onOpenHistory) {
                        Icon(
                            Icons.Default.History,
                            contentDescription = "Show All History",
                        )
                    }

                    IconButton(onClick = onOpenStats) {
                        Icon(Icons.Default.BarChart, contentDescription = "Statistics")
                    }
                    IconButton(onClick = onOpenReminders) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = "Reminders")
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                    IconButton(onClick = onOpenSupport) {
                        Icon(Icons.AutoMirrored.Outlined.HelpOutline, contentDescription = "Support")
                    }
                }
            )
        }
    ) { padding ->
        if (consolidatedLogs.isEmpty()) {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    Icons.Outlined.Medication,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "No doses for this period",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Keep track of your supplements and medications easily.",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        } else {
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 80.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(consolidatedLogs, key = { it.mainLog.id }) { item ->
                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = {
                            if (it == SwipeToDismissBoxValue.EndToStart) {
                                onDeleteDose(item.mainLog)
                                true
                            } else false
                        }
                    )

                    SwipeToDismissBox(
                        state = dismissState,
                        enableDismissFromStartToEnd = false,
                        backgroundContent = {
                            val color by animateColorAsState(
                                when (dismissState.targetValue) {
                                    SwipeToDismissBoxValue.Settled -> Color.Transparent
                                    else -> MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                                }, label = ""
                            )
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(color)
                                    .padding(horizontal = 20.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.White)
                            }
                        }
                    ) {
                        DoseCard(
                            item = item,
                            onClick = { onOpenDose(item.mainLog.id) },
                            onAddReminder = {
                                pendingReminderData = item.mainLog.name to item.mainLog.takenAtMillis
                                requestReminderPermission()
                            }
                        )
                    }
                }
            }
        }
    }

    reminderData?.let { data ->
        val cal = Calendar.getInstance().apply { timeInMillis = data.second }
        AddReminderDialog(
            initialName = data.first,
            initialHour = cal.get(Calendar.HOUR_OF_DAY),
            initialMinute = cal.get(Calendar.MINUTE),
            recentDoseNames = recentDoseNames,
            onDismiss = { reminderData = null },
            onConfirm = { name, hour, minute ->
                reminderVm.addReminder(name, hour, minute, onDuplicate = {
                    scope.launch {
                        snackbarHostState.showSnackbar("A reminder for '$name' at that time already exists.")
                    }
                })
                reminderData = null
            }
        )
    }

    if (showDatePicker) {
        if (isRangeMode) {
            val dateRangePickerState = rememberDateRangePickerState(
                initialSelectedStartDateMillis = startDateMillis,
                initialSelectedEndDateMillis = endDateMillis
            )
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        startDateMillis = dateRangePickerState.selectedStartDateMillis
                        endDateMillis = dateRangePickerState.selectedEndDateMillis
                        showDatePicker = false
                    }) { Text("Filter") }
                },
                dismissButton = {
                    TextButton(onClick = { isRangeMode = false }) { Text("Switch to Single Date") }
                }
            ) {
                DateRangePicker(state = dateRangePickerState, modifier = Modifier.weight(1f))
            }
        } else {
            val datePickerState = rememberDatePickerState(initialSelectedDateMillis = startDateMillis ?: System.currentTimeMillis())
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        startDateMillis = datePickerState.selectedDateMillis
                        endDateMillis = null
                        showDatePicker = false
                    }) { Text("Filter") }
                },
                dismissButton = {
                    TextButton(onClick = { isRangeMode = true }) { Text("Switch to Range") }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }
}

data class ConsolidatedDose(
    val mainLog: DoseLogEntity,
    val allLogs: List<DoseLogEntity>,
    val count: Int,
    val totalAmount: Double,
)

fun consolidateDoseLogs(
    logs: List<DoseLogEntity>,
    startDateMillis: Long?,
    endDateMillis: Long?,
): List<ConsolidatedDose> {
    val filtered = when {
        startDateMillis == null -> logs
        endDateMillis == null -> {
            val startCal = Calendar.getInstance().apply {
                timeInMillis = startDateMillis
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val start = startCal.timeInMillis
            val endCal = Calendar.getInstance().apply {
                timeInMillis = startDateMillis
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }
            val end = endCal.timeInMillis
            logs.filter { it.takenAtMillis in start..end }
        }
        else -> {
            val startCal = Calendar.getInstance().apply {
                timeInMillis = startDateMillis
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val start = startCal.timeInMillis
            val endCal = Calendar.getInstance().apply {
                timeInMillis = endDateMillis
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }
            val end = endCal.timeInMillis
            logs.filter { it.takenAtMillis in start..end }
        }
    }

    val cal = Calendar.getInstance()
    return filtered.groupBy { log ->
        cal.timeInMillis = log.takenAtMillis
        val dateKey = "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
        "$dateKey|${log.name.lowercase().trim()}|${log.amount.lowercase().trim()}|${log.unit.lowercase().trim()}"
    }.map { (_, group) ->
        ConsolidatedDose(
            mainLog = group.maxBy { it.takenAtMillis },
            allLogs = group.sortedByDescending { it.takenAtMillis },
            count = group.size,
            totalAmount = group.sumOf { it.amount.toDoubleOrNull() ?: 0.0 },
        )
    }.sortedByDescending { it.mainLog.takenAtMillis }
}

@Composable
internal fun DoseCard(
    item: ConsolidatedDose,
    onClick: () -> Unit,
    onAddReminder: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val entry = item.mainLog
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = { if (item.count > 1) expanded = !expanded else onClick() }),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column {
            Row(
                Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Medication,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Text(
                                entry.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (item.count > 1) {
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                    shape = CircleShape
                                ) {
                                    Text(
                                        "x${item.count}",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Text(
                            formatDoseTime(entry.takenAtMillis),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Text(
                                "${entry.amount} ${entry.unit}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                            if (item.count > 1) {
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Total: ${formatTotal(item.totalAmount)} ${entry.unit}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onAddReminder,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    Icons.Default.Notifications,
                                    contentDescription = "Set Reminder",
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            if (item.count > 1) {
                                Icon(
                                    if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                    contentDescription = if (expanded) "Collapse details" else "Expand details",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Box(
                                    Modifier
                                        .size(width = 16.dp, height = 3.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                )
                            }
                        }
                    }

                    if (entry.note.isNotBlank() && !expanded) {
                        Text(
                            entry.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(Modifier.padding(bottom = 8.dp)) {
                    HorizontalDivider(
                        Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                    item.allLogs.forEach { log ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { onClick() }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.History,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                formatDoseTime(log.takenAtMillis),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (log.note.isNotBlank()) {
                                Text(
                                    " - ${log.note}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                                )
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                            IconButton(
                                onClick = { onAddReminder() }, // Same logic for simplicity
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.Notifications,
                                    contentDescription = "Set Reminder",
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        TextButton(
                            onClick = onClick,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            Text("Edit Most Recent", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

private fun formatTotal(value: Double): String {
    return if (value % 1 == 0.0) value.toInt().toString() else "%.2f".format(value)
}
