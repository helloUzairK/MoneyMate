package com.moneymate.app.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DateRange(val start: Long, val end: Long, val label: String) {
    operator fun contains(utc: Long): Boolean = utc in start..end
}

object Periods {

    private fun Calendar.startOfDay(): Calendar = apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    fun startOfDay(utc: Long): Long =
        Calendar.getInstance().apply { timeInMillis = utc }.startOfDay().timeInMillis

    /** offset = 0 is current period, -1 previous, etc. */
    fun range(period: StatsPeriod, offset: Int, now: Long = System.currentTimeMillis()): DateRange {
        val cal = Calendar.getInstance().apply { timeInMillis = now }.startOfDay()
        return when (period) {
            StatsPeriod.WEEK -> {
                cal.firstDayOfWeek = Calendar.MONDAY
                cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                if (cal.timeInMillis > now) cal.add(Calendar.WEEK_OF_YEAR, -1)
                cal.add(Calendar.WEEK_OF_YEAR, offset)
                val start = cal.timeInMillis
                cal.add(Calendar.DAY_OF_YEAR, 7)
                val end = cal.timeInMillis - 1
                val f = SimpleDateFormat("dd MMM", Locale.getDefault())
                DateRange(start, end, "${f.format(Date(start))} – ${f.format(Date(end))}")
            }
            StatsPeriod.MONTH -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.add(Calendar.MONTH, offset)
                val start = cal.timeInMillis
                cal.add(Calendar.MONTH, 1)
                val end = cal.timeInMillis - 1
                DateRange(start, end, SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date(start)))
            }
            StatsPeriod.YEAR -> {
                cal.set(Calendar.DAY_OF_YEAR, 1)
                cal.add(Calendar.YEAR, offset)
                val start = cal.timeInMillis
                cal.add(Calendar.YEAR, 1)
                val end = cal.timeInMillis - 1
                DateRange(start, end, SimpleDateFormat("yyyy", Locale.getDefault()).format(Date(start)))
            }
        }
    }

    fun currentMonth(): DateRange = range(StatsPeriod.MONTH, 0)

    fun lastMonth(): DateRange = range(StatsPeriod.MONTH, -1)

    fun currentYear(): DateRange = range(StatsPeriod.YEAR, 0)

    /** Number of days remaining in current month including today. */
    fun daysLeftInMonth(now: Long = System.currentTimeMillis()): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = now }
        val max = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        return (max - cal.get(Calendar.DAY_OF_MONTH) + 1).coerceAtLeast(1)
    }

    fun advance(utc: Long, interval: RepeatInterval): Long {
        val cal = Calendar.getInstance().apply { timeInMillis = utc }
        when (interval) {
            RepeatInterval.DAILY -> cal.add(Calendar.DAY_OF_YEAR, 1)
            RepeatInterval.WEEKLY -> cal.add(Calendar.WEEK_OF_YEAR, 1)
            RepeatInterval.MONTHLY -> cal.add(Calendar.MONTH, 1)
            RepeatInterval.YEARLY -> cal.add(Calendar.YEAR, 1)
        }
        return cal.timeInMillis
    }

    /** Buckets for the trend chart: (bucketStart, label). */
    fun buckets(period: StatsPeriod, range: DateRange): List<Pair<Long, String>> {
        val cal = Calendar.getInstance().apply { timeInMillis = range.start }
        val out = mutableListOf<Pair<Long, String>>()
        when (period) {
            StatsPeriod.WEEK -> {
                val f = SimpleDateFormat("EEE", Locale.getDefault())
                repeat(7) {
                    out += cal.timeInMillis to f.format(cal.time)
                    cal.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            StatsPeriod.MONTH -> {
                val days = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                repeat(days) { i ->
                    out += cal.timeInMillis to (i + 1).toString()
                    cal.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            StatsPeriod.YEAR -> {
                val f = SimpleDateFormat("MMM", Locale.getDefault())
                repeat(12) {
                    out += cal.timeInMillis to f.format(cal.time)
                    cal.add(Calendar.MONTH, 1)
                }
            }
        }
        return out
    }
}
