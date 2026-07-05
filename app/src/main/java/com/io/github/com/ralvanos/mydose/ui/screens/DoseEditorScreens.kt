@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.io.github.com.ralvanos.mydose.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.io.github.com.ralvanos.mydose.data.DoseLogEntity
import com.io.github.com.ralvanos.mydose.ui.CommonDoses
import com.io.github.com.ralvanos.mydose.ui.util.formatDoseTime
import com.io.github.com.ralvanos.mydose.viewmodel.DoseViewModel
import com.io.github.com.ralvanos.mydose.viewmodel.SettingsViewModel
import java.util.Calendar
import java.util.TimeZone

val DoseUnits =
    listOf(
        "mg",
        "mcg",
        "g",
        "IU",
        "mL",
        "tablet(s)",
        "capsule(s)",
        "drop(s)",
        "puff(s)",
        "scoop(s)",
        "unit(s)",
        "Tad (1/4 tsp)",
        "Dash (1/8 tsp)",
        "Pinch (1/16 tsp)",
        "Smidgen (1/32 tsp)",
        "Drop (1/64 tsp)",
    )

private fun mergeDateIntoMillis(
    pickedDateUtcMillis: Long,
    previousMillis: Long,
): Long {
    val picked = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = pickedDateUtcMillis }
    val base = Calendar.getInstance().apply { timeInMillis = previousMillis }
    return Calendar.getInstance().apply {
        set(Calendar.YEAR, picked.get(Calendar.YEAR))
        set(Calendar.MONTH, picked.get(Calendar.MONTH))
        set(Calendar.DAY_OF_MONTH, picked.get(Calendar.DAY_OF_MONTH))
        set(Calendar.HOUR_OF_DAY, base.get(Calendar.HOUR_OF_DAY))
        set(Calendar.MINUTE, base.get(Calendar.MINUTE))
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private fun mergeTimeIntoMillis(
    hour: Int,
    minute: Int,
    previousMillis: Long,
): Long =
    Calendar.getInstance().apply {
        timeInMillis = previousMillis
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

@Composable
fun AddDoseScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    doseVm: DoseViewModel,
    settingsVm: SettingsViewModel,
    initialName: String = "",
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    var amount by rememberSaveable { mutableStateOf("") }
    var unit by rememberSaveable { mutableStateOf(DoseUnits.first()) }
    var takenAt by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var note by rememberSaveable { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var unitMenu by remember { mutableStateOf(false) }

    val recentLogs by doseVm.logs.collectAsState()
    val customBubbles by settingsVm.customBubbles.collectAsState()
    val hideCommonExamplesSetting by settingsVm.hideCommonExamples.collectAsState()

    val historyOptions = remember(recentLogs) {
        recentLogs.distinctBy { it.name.lowercase().trim() }.take(10)
    }

    val filteredCommonExamples = remember(recentLogs) {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val namesTakenToday = recentLogs.filter { it.takenAtMillis >= today }.map { it.name.lowercase().trim() }.toSet()
        CommonDoses.filter { it.lowercase().trim() !in namesTakenToday }
    }

    val placeholderText = remember(historyOptions, CommonDoses) {
        val uniqueItems = (historyOptions.map { it.name } + CommonDoses)
            .distinctBy { it.lowercase().trim() }
            .take(4)
        "e.g. ${uniqueItems.joinToString(", ")}"
    }

    // Re-initialize states when takenAt changes (e.g. via "Now" button)
    val dateState = rememberDatePickerState(initialSelectedDateMillis = takenAt)
    LaunchedEffect(takenAt) {
        dateState.selectedDateMillis = takenAt
    }

    val cal = remember(takenAt) { Calendar.getInstance().apply { timeInMillis = takenAt } }
    val timeState =
        rememberTimePickerState(
            initialHour = cal.get(Calendar.HOUR_OF_DAY),
            initialMinute = cal.get(Calendar.MINUTE),
            is24Hour = true,
        )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Log dose") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { inner ->
        Column(
            Modifier
                .padding(inner)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("What did you take?") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text(placeholderText) },
            )

            if (historyOptions.isNotEmpty()) {
                Text("Recently taken", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    historyOptions.forEach { log ->
                        AssistChip(
                            onClick = {
                                name = log.name
                                amount = log.amount
                                unit = log.unit
                            },
                            label = { Text(log.name) }
                        )
                    }
                }
            }

            if (!hideCommonExamplesSetting && filteredCommonExamples.isNotEmpty()) {
                Text("Common examples", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    filteredCommonExamples.forEach { common ->
                        AssistChip(
                            onClick = { name = common },
                            label = { Text(common) }
                        )
                    }
                }
            }

            if (customBubbles.isNotEmpty()) {
                Text("Your Custom Bubbles", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    customBubbles.forEach { bubble ->
                        AssistChip(
                            onClick = { name = bubble },
                            label = { Text(bubble) }
                        )
                    }
                }
            }

            HorizontalDivider(Modifier.padding(vertical = 4.dp), thickness = 0.5.dp)

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                ExposedDropdownMenuBox(
                    expanded = unitMenu,
                    onExpandedChange = { unitMenu = it },
                    modifier = Modifier.weight(1f),
                ) {
                    OutlinedTextField(
                        value = unit,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Unit") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitMenu) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    )
                    ExposedDropdownMenu(
                        expanded = unitMenu,
                        onDismissRequest = { unitMenu = false },
                    ) {
                        DoseUnits.forEach { u ->
                            DropdownMenuItem(
                                text = { Text(u) },
                                onClick = {
                                    unit = u
                                    unitMenu = false
                                },
                            )
                        }
                    }
                }
            }
            Text(
                "Taken at",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                formatDoseTime(takenAt),
                style = MaterialTheme.typography.titleMedium,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { takenAt = System.currentTimeMillis() }) {
                    Text("Now")
                }
                OutlinedButton(onClick = { showDatePicker = true }) {
                    Text("Date")
                }
                OutlinedButton(onClick = { showTimePicker = true }) {
                    Text("Time")
                }
            }
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    if (name.isNotBlank() && amount.isNotBlank()) {
                        doseVm.addDose(name, amount, unit, takenAt, note, onDone = { onSaved() })
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = name.isNotBlank() && amount.isNotBlank(),
            ) {
                Text("Save dose")
            }
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        dateState.selectedDateMillis?.let { picked ->
                            takenAt = mergeDateIntoMillis(picked, takenAt)
                        }
                        showDatePicker = false
                    },
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            },
        ) {
            DatePicker(state = dateState)
        }
    }

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        takenAt =
                            mergeTimeIntoMillis(timeState.hour, timeState.minute, takenAt)
                        showTimePicker = false
                    },
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancel")
                }
            },
            title = { Text("Time") },
            text = { TimePicker(state = timeState) },
        )
    }
}

@Composable
fun EditDoseScreen(
    doseId: Long,
    onBack: () -> Unit,
    doseVm: DoseViewModel,
) {
    var loaded by remember { mutableStateOf<DoseLogEntity?>(null) }
    var missing by remember { mutableStateOf(false) }

    LaunchedEffect(doseId) {
        doseVm.loadDose(doseId) { entity ->
            if (entity == null) missing = true
            else loaded = entity
        }
    }

    if (missing) {
        LaunchedEffect(Unit) {
            onBack()
        }
        return
    }

    val entity = loaded
    if (entity == null) {
        Scaffold(topBar = { TopAppBar(title = { Text("Edit") }) }) { inner ->
            Column(Modifier.padding(inner).fillMaxSize(), verticalArrangement = Arrangement.Center) {
                CircularProgressIndicator(Modifier.padding(horizontal = 24.dp))
            }
        }
        return
    }

    var name by rememberSaveable(entity.id) { mutableStateOf(entity.name) }
    var amount by rememberSaveable(entity.id) { mutableStateOf(entity.amount) }
    var unit by rememberSaveable(entity.id) { mutableStateOf(entity.unit) }
    var takenAt by remember(entity.id) { mutableLongStateOf(entity.takenAtMillis) }
    var note by rememberSaveable(entity.id) { mutableStateOf(entity.note) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var unitMenu by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }

    // Re-initialize states when takenAt changes (e.g. via "Now" button)
    val dateState = rememberDatePickerState(initialSelectedDateMillis = takenAt)
    LaunchedEffect(takenAt) {
        dateState.selectedDateMillis = takenAt
    }

    val cal = remember(takenAt) { Calendar.getInstance().apply { timeInMillis = takenAt } }
    val timeState =
        rememberTimePickerState(
            initialHour = cal.get(Calendar.HOUR_OF_DAY),
            initialMinute = cal.get(Calendar.MINUTE),
            is24Hour = true,
        )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit dose") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { inner ->
        Column(
            Modifier
                .padding(inner)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                ExposedDropdownMenuBox(
                    expanded = unitMenu,
                    onExpandedChange = { unitMenu = it },
                    modifier = Modifier.weight(1f),
                ) {
                    OutlinedTextField(
                        value = unit,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Unit") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitMenu) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    )
                    ExposedDropdownMenu(
                        expanded = unitMenu,
                        onDismissRequest = { unitMenu = false },
                    ) {
                        DoseUnits.forEach { u ->
                            DropdownMenuItem(
                                text = { Text(u) },
                                onClick = {
                                    unit = u
                                    unitMenu = false
                                },
                            )
                        }
                    }
                }
            }
            Text(
                "Taken at",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(formatDoseTime(takenAt), style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { takenAt = System.currentTimeMillis() }) { Text("Now") }
                OutlinedButton(onClick = { showDatePicker = true }) { Text("Date") }
                OutlinedButton(onClick = { showTimePicker = true }) { Text("Time") }
            }
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    if (name.isNotBlank() && amount.isNotBlank()) {
                        doseVm.updateDose(
                            entity.copy(
                                name = name.trim(),
                                amount = amount.trim(),
                                unit = unit.trim(),
                                takenAtMillis = takenAt,
                                note = note.trim(),
                            ),
                            onDone = onBack,
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = name.isNotBlank() && amount.isNotBlank(),
            ) {
                Text("Update")
            }
            OutlinedButton(
                onClick = { showDelete = true },
                modifier = Modifier.fillMaxWidth(),
                border = ButtonDefaults.outlinedButtonBorder(enabled = true).let { 
                    BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                }
            ) {
                Text("Delete", color = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        dateState.selectedDateMillis?.let { picked ->
                            takenAt = mergeDateIntoMillis(picked, takenAt)
                        }
                        showDatePicker = false
                    },
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            },
        ) {
            DatePicker(state = dateState)
        }
    }

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        takenAt =
                            mergeTimeIntoMillis(timeState.hour, timeState.minute, takenAt)
                        showTimePicker = false
                    },
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancel")
                }
            },
            title = { Text("Time") },
            text = { TimePicker(state = timeState) },
        )
    }

    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Delete this entry?") },
            text = { Text("This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        doseVm.deleteDose(entity, onDone = onBack)
                        showDelete = false
                    },
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}
