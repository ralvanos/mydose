package com.io.github.com.ralvanos.mydose.stats

import com.io.github.com.ralvanos.mydose.data.DoseLogEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StatsCalculatorTest {
    private val now = 1_700_000_000_000L
    private val dayMillis = 24 * 60 * 60 * 1000L

    @Test
    fun calculateStats_emptyLogs_returnsEmptyMap() {
        assertTrue(StatsCalculator.calculateStats(emptyList(), now).isEmpty())
    }

    @Test
    fun calculateStats_groupsByNameAndComputesAverages() {
        val logs =
            listOf(
                DoseLogEntity(id = 1, name = "Vitamin-D3", amount = "1000", unit = "IU", takenAtMillis = now - dayMillis),
                DoseLogEntity(id = 2, name = "Vitamin-D3", amount = "500", unit = "IU", takenAtMillis = now - (2 * dayMillis)),
                DoseLogEntity(id = 3, name = "Magnesium", amount = "200", unit = "mg", takenAtMillis = now - dayMillis),
            )

        val stats = StatsCalculator.calculateStats(logs, now)

        assertEquals(2, stats.size)
        assertEquals("IU", stats["Vitamin-D3"]?.unit)
        assertEquals(1f, stats["Vitamin-D3"]?.dailyAvg?.count)
        assertEquals(750.0, stats["Vitamin-D3"]?.dailyAvg?.totalAmount)
        assertEquals(0.5f, stats["Magnesium"]?.dailyAvg?.count)
    }

    @Test
    fun calculateChartData_countsLastSevenDays() {
        val logs =
            listOf(
                DoseLogEntity(id = 1, name = "Zinc", amount = "1", unit = "mg", takenAtMillis = now),
                DoseLogEntity(id = 2, name = "Zinc", amount = "1", unit = "mg", takenAtMillis = now - dayMillis),
                DoseLogEntity(id = 3, name = "Zinc", amount = "1", unit = "mg", takenAtMillis = now - (8 * dayMillis)),
            )

        val chart = StatsCalculator.calculateChartData(logs, now)["Zinc"]!!

        assertEquals(7, chart.size)
        assertEquals(1f, chart[6])
        assertEquals(1f, chart[5])
        assertEquals(0f, chart[0])
    }
}
