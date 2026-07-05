package com.io.github.com.ralvanos.mydose.data

import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.nio.charset.StandardCharsets

sealed class BackupException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class EmptyFile : BackupException("Backup file is empty")

    class TooLarge : BackupException("Backup file is too large")

    class UnsupportedVersion(val version: Int) : BackupException("Unsupported backup version: $version")

    class InvalidFormat(cause: Throwable) : BackupException("Invalid backup format", cause)
}

object BackupJson {
    const val FORMAT_VERSION = 1
    const val MAX_BACKUP_BYTES = 10 * 1024 * 1024
    private const val READ_CHUNK_SIZE = 8 * 1024

    val json =
        Json {
            prettyPrint = true
            ignoreUnknownKeys = true
            coerceInputValues = true
            explicitNulls = false
        }

    fun encode(backup: AppBackup): String = json.encodeToString(backup)

    fun encodeToUtf8Bytes(backup: AppBackup): ByteArray = encode(backup).toByteArray(StandardCharsets.UTF_8)

    fun decode(text: String): AppBackup = json.decodeFromString<AppBackup>(text)

    fun decodeValidated(text: String): AppBackup {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            throw BackupException.EmptyFile()
        }

        val backup =
            try {
                decode(trimmed)
            } catch (e: SerializationException) {
                throw BackupException.InvalidFormat(e)
            }

        if (backup.version > FORMAT_VERSION) {
            throw BackupException.UnsupportedVersion(backup.version)
        }

        return sanitize(backup)
    }

    fun readBounded(inputStream: InputStream, maxBytes: Int = MAX_BACKUP_BYTES): ByteArray {
        val buffer = ByteArrayOutputStream()
        val chunk = ByteArray(READ_CHUNK_SIZE)
        var total = 0
        while (true) {
            val read = inputStream.read(chunk)
            if (read == -1) break
            total += read
            if (total > maxBytes) {
                throw BackupException.TooLarge()
            }
            buffer.write(chunk, 0, read)
        }
        return buffer.toByteArray()
    }

    fun decodeFromStream(inputStream: InputStream): AppBackup {
        val bytes = readBounded(inputStream)
        val text = bytes.toString(StandardCharsets.UTF_8)
        return decodeValidated(text)
    }

    fun sanitize(backup: AppBackup): AppBackup =
        backup.copy(
            doses =
                backup.doses
                    .filter { it.name.isNotBlank() }
                    .map { dose ->
                        dose.copy(
                            name = dose.name.trim(),
                            amount = dose.amount.trim(),
                            unit = dose.unit.trim(),
                            note = dose.note.trim(),
                        )
                    },
            reminders =
                backup.reminders
                    .filter { reminder ->
                        reminder.doseName.isNotBlank() &&
                            reminder.hour in 0..23 &&
                            reminder.minute in 0..59
                    }
                    .map { reminder ->
                        reminder.copy(doseName = reminder.doseName.trim())
                    },
            customBubbles = backup.customBubbles.map { it.trim() }.filter { it.isNotBlank() }.distinct(),
        )
}
