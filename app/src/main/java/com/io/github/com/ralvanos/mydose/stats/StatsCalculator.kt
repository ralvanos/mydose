package com.io.github.com.ralvanos.mydose.stats

import com.io.github.com.ralvanos.mydose.data.DoseLogEntity

data class DoseStats(
    val name: String,
    val unit: String,
    val dailyAvg: PeriodStats,
    val weeklyAvg: PeriodStats,
    val monthlyAvg: PeriodStats,
    val yearlyAvg: PeriodStats,
)

data class PeriodStats(
    val count: Float,
    val totalAmount: Double,
) {
    constructor(logs: List<DoseLogEntity>) : this(
        count = logs.size.toFloat(),
        totalAmount = logs.sumOf { it.amount.toDoubleOrNull() ?: 0.0 },
    )
}

object StatsCalculator {
    private const val DAY_MILLIS = 24 * 60 * 60 * 1000L
    private const val WEEK_MILLIS = 7 * DAY_MILLIS
    private const val MONTH_MILLIS = 30 * DAY_MILLIS
    private const val YEAR_MILLIS = 365 * DAY_MILLIS

    fun calculateStats(
        logs: List<DoseLogEntity>,
        now: Long = System.currentTimeMillis(),
    ): Map<String, DoseStats> {
        val firstLogTime = logs.minOfOrNull { it.takenAtMillis } ?: now
        val totalDaysSinceStart = ((now - firstLogTime) / DAY_MILLIS).coerceAtLeast(1L).toDouble()
        val totalWeeksSinceStart = (totalDaysSinceStart / 7.0).coerceAtLeast(1.0)
        val totalMonthsSinceStart = (totalDaysSinceStart / 30.0).coerceAtLeast(1.0)
        val totalYearsSinceStart = (totalDaysSinceStart / 365.0).coerceAtLeast(1.0)

        return logs.groupBy { it.name }.mapValues { (name, doseLogs) ->
            DoseStats(
                name = name,
                unit = doseLogs.firstOrNull()?.unit ?: "",
                dailyAvg =
                    PeriodStats(
                        count = (doseLogs.size / totalDaysSinceStart).toFloat(),
                        totalAmount = doseLogs.sumOf { it.amount.toDoubleOrNull() ?: 0.0 } / totalDaysSinceStart,
                    ),
                weeklyAvg =
                    PeriodStats(
                        count = (doseLogs.size / totalWeeksSinceStart).toFloat(),
                        totalAmount = doseLogs.sumOf { it.amount.toDoubleOrNull() ?: 0.0 } / totalWeeksSinceStart,
                    ),
                monthlyAvg =
                    PeriodStats(
                        count = (doseLogs.size / totalMonthsSinceStart).toFloat(),
                        totalAmount = doseLogs.sumOf { it.amount.toDoubleOrNull() ?: 0.0 } / totalMonthsSinceStart,
                    ),
                yearlyAvg =
                    PeriodStats(
                        count = (doseLogs.size / totalYearsSinceStart).toFloat(),
                        totalAmount = doseLogs.sumOf { it.amount.toDoubleOrNull() ?: 0.0 } / totalYearsSinceStart,
                    ),
            )
        }
    }

    fun calculateChartData(
        logs: List<DoseLogEntity>,
        now: Long = System.currentTimeMillis(),
    ): Map<String, List<Float>> {
        val sevenDaysAgo = now - (7 * DAY_MILLIS)

        return logs
            .filter { it.takenAtMillis > sevenDaysAgo }
            .groupBy { it.name }
            .mapValues { (_, doseLogs) ->
                val dailyCounts = MutableList(7) { 0f }
                doseLogs.forEach { log ->
                    val diff = ((now - log.takenAtMillis) / DAY_MILLIS).toInt()
                    if (diff in 0..6) {
                        dailyCounts[6 - diff] += 1f
                    }
                }
                dailyCounts
            }
    }
}
