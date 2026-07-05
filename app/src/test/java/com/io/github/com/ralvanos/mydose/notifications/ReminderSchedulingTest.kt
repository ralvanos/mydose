package com.io.github.com.ralvanos.mydose.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ReminderSchedulingTest {
    @Test
    fun nextFireTimeMillis_beforeScheduledTimeToday_firesLaterToday() {
        val now =
            Calendar.getInstance().apply {
                set(2026, Calendar.JANUARY, 15, 7, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }

        val fireAt = ReminderScheduling.nextFireTimeMillis(8, 30, now)
        val fireCalendar =
            Calendar.getInstance().apply {
                timeInMillis = fireAt
            }

        assertEquals(now.get(Calendar.DAY_OF_YEAR), fireCalendar.get(Calendar.DAY_OF_YEAR))
        assertEquals(8, fireCalendar.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, fireCalendar.get(Calendar.MINUTE))
        assertTrue(fireAt > now.timeInMillis)
    }

    @Test
    fun nextFireTimeMillis_afterScheduledTimeToday_firesTomorrow() {
        val now =
            Calendar.getInstance().apply {
                set(2026, Calendar.JANUARY, 15, 9, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }

        val fireAt = ReminderScheduling.nextFireTimeMillis(8, 30, now)
        val fireCalendar =
            Calendar.getInstance().apply {
                timeInMillis = fireAt
            }

        assertEquals(now.get(Calendar.DAY_OF_YEAR) + 1, fireCalendar.get(Calendar.DAY_OF_YEAR))
        assertEquals(8, fireCalendar.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, fireCalendar.get(Calendar.MINUTE))
        assertTrue(fireAt > now.timeInMillis)
    }

    @Test
    fun nextFireTimeMillis_respectsProvidedTimezone() {
        val timeZone = TimeZone.getTimeZone("America/New_York")
        val now =
            Calendar.getInstance(timeZone).apply {
                set(2026, Calendar.JANUARY, 15, 9, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }

        val fireAt = ReminderScheduling.nextFireTimeMillis(8, 30, now)
        val fireCalendar = Calendar.getInstance(timeZone).apply { timeInMillis = fireAt }

        assertEquals(now.get(Calendar.DAY_OF_YEAR) + 1, fireCalendar.get(Calendar.DAY_OF_YEAR))
        assertEquals(8, fireCalendar.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, fireCalendar.get(Calendar.MINUTE))
    }

    @Test
    fun nextFireTimeMillis_sameDayInNonDefaultTimezone() {
        val timeZone = TimeZone.getTimeZone("Pacific/Auckland")
        val now =
            Calendar.getInstance(timeZone).apply {
                set(2026, Calendar.JULY, 4, 7, 15, 0)
                set(Calendar.MILLISECOND, 0)
            }

        val fireAt = ReminderScheduling.nextFireTimeMillis(8, 30, now)
        val fireCalendar = Calendar.getInstance(timeZone).apply { timeInMillis = fireAt }

        assertEquals(now.get(Calendar.DAY_OF_YEAR), fireCalendar.get(Calendar.DAY_OF_YEAR))
        assertEquals(8, fireCalendar.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, fireCalendar.get(Calendar.MINUTE))
    }
}
