package com.io.github.com.ralvanos.mydose.ui.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val doseTimeFmt: DateTimeFormatter =
    DateTimeFormatter.ofPattern("EEE, MMM d · HH:mm", Locale.getDefault())

fun formatDoseTime(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(doseTimeFmt)
