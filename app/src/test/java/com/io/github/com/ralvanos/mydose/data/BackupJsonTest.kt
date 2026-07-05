package com.io.github.com.ralvanos.mydose.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.ByteArrayInputStream
import java.nio.charset.StandardCharsets

class BackupJsonTest {
    @Test
    fun roundTrip_preservesData() {
        val backup =
            AppBackup(
                version = BackupJson.FORMAT_VERSION,
                doses =
                    listOf(
                        DoseLogBackup("Vitamin-D3", "1000", "IU", 1_700_000_000_000L, "morning"),
                    ),
                reminders =
                    listOf(
                        ReminderBackup("Vitamin-D3", 8, 30, true),
                    ),
                customBubbles = listOf("Creatine"),
            )

        val decoded = BackupJson.decodeValidated(BackupJson.encode(backup))

        assertEquals(backup, decoded)
    }

    @Test
    fun roundTrip_emptyBackup() {
        val backup = AppBackup()

        val decoded = BackupJson.decodeValidated(BackupJson.encode(backup))

        assertEquals(backup, decoded)
        assertTrue(decoded.doses.isEmpty())
        assertTrue(decoded.reminders.isEmpty())
        assertTrue(decoded.customBubbles.isEmpty())
    }

    @Test
    fun decode_ignoresUnknownFields() {
        val json =
            """
            {
              "version": 1,
              "doses": [],
              "reminders": [],
              "customBubbles": [],
              "futureField": "ignored"
            }
            """.trimIndent()

        val backup = BackupJson.decodeValidated(json)

        assertEquals(1, backup.version)
        assertTrue(backup.doses.isEmpty())
    }

    @Test
    fun decode_legacyBackupWithoutVersion_defaultsVersion() {
        val json =
            """
            {
              "doses": [],
              "reminders": [],
              "customBubbles": []
            }
            """.trimIndent()

        val backup = BackupJson.decodeValidated(json)

        assertEquals(1, backup.version)
    }

    @Test
    fun decode_missingOptionalLists_defaultsToEmpty() {
        val json = """{ "version": 1 }"""

        val backup = BackupJson.decodeValidated(json)

        assertTrue(backup.doses.isEmpty())
        assertTrue(backup.reminders.isEmpty())
        assertTrue(backup.customBubbles.isEmpty())
    }

    @Test
    fun decode_missingOptionalFields_usesDefaults() {
        val json =
            """
            {
              "version": 1,
              "doses": [
                {
                  "name": "Magnesium",
                  "amount": "400",
                  "unit": "mg",
                  "takenAtMillis": 123
                }
              ],
              "reminders": [
                {
                  "doseName": "Magnesium",
                  "hour": 21,
                  "minute": 0
                }
              ]
            }
            """.trimIndent()

        val backup = BackupJson.decodeValidated(json)

        assertEquals("", backup.doses.single().note)
        assertTrue(backup.reminders.single().enabled)
    }

    @Test
    fun decode_unicodeAndSpecialCharacters() {
        val backup =
            AppBackup(
                doses =
                    listOf(
                        DoseLogBackup(
                            name = "维生素 🌿",
                            amount = "1",
                            unit = "tabs",
                            takenAtMillis = 123L,
                            note = "note with \"quotes\"\nand newline",
                        ),
                    ),
                customBubbles = listOf("Ω-3", "Café"),
            )

        val decoded = BackupJson.decodeValidated(BackupJson.encode(backup))

        assertEquals(backup, decoded)
    }

    @Test
    fun decode_malformedJson_throwsInvalidFormat() {
        try {
            BackupJson.decodeValidated("{ not valid json")
            fail("Expected BackupException.InvalidFormat")
        } catch (e: BackupException.InvalidFormat) {
            assertTrue(e.cause != null)
        }
    }

    @Test
    fun decode_emptyFile_throwsEmptyFile() {
        try {
            BackupJson.decodeValidated("   ")
            fail("Expected BackupException.EmptyFile")
        } catch (_: BackupException.EmptyFile) {
        }
    }

    @Test
    fun decode_unsupportedVersion_throws() {
        val json =
            """
            {
              "version": 99,
              "doses": [],
              "reminders": [],
              "customBubbles": []
            }
            """.trimIndent()

        try {
            BackupJson.decodeValidated(json)
            fail("Expected BackupException.UnsupportedVersion")
        } catch (e: BackupException.UnsupportedVersion) {
            assertEquals(99, e.version)
        }
    }

    @Test
    fun readBounded_rejectsOversizedStream() {
        val oversized = ByteArray(BackupJson.MAX_BACKUP_BYTES + 1)
        val stream = ByteArrayInputStream(oversized)

        try {
            BackupJson.readBounded(stream)
            fail("Expected BackupException.TooLarge")
        } catch (_: BackupException.TooLarge) {
        }
    }

    @Test
    fun sanitize_filtersInvalidRemindersAndBlankNames() {
        val backup =
            AppBackup(
                doses =
                    listOf(
                        DoseLogBackup("  Valid  ", "1", "mg", 1L, " note "),
                        DoseLogBackup("   ", "1", "mg", 2L),
                    ),
                reminders =
                    listOf(
                        ReminderBackup("Dose", 25, 0, true),
                        ReminderBackup("Good", 8, 30, true),
                    ),
                customBubbles = listOf("A", "A", "  "),
            )

        val sanitized = BackupJson.sanitize(backup)

        assertEquals(1, sanitized.doses.size)
        assertEquals("Valid", sanitized.doses.single().name)
        assertEquals("note", sanitized.doses.single().note)
        assertEquals(1, sanitized.reminders.size)
        assertEquals("Good", sanitized.reminders.single().doseName)
        assertEquals(listOf("A"), sanitized.customBubbles)
    }

    @Test
    fun decode_partialInvalidDoseEntry_throwsInvalidFormat() {
        val json =
            """
            {
              "version": 1,
              "doses": [
                { "amount": "1", "unit": "mg", "takenAtMillis": 1 }
              ],
              "reminders": [],
              "customBubbles": []
            }
            """.trimIndent()

        try {
            BackupJson.decodeValidated(json)
            fail("Expected BackupException.InvalidFormat")
        } catch (_: BackupException.InvalidFormat) {
        }
    }

    @Test
    fun encodeToUtf8Bytes_usesUtf8() {
        val backup = AppBackup(customBubbles = listOf("Café"))

        val bytes = BackupJson.encodeToUtf8Bytes(backup)
        val text = String(bytes, StandardCharsets.UTF_8)

        assertTrue(text.contains("Café"))
    }
}
