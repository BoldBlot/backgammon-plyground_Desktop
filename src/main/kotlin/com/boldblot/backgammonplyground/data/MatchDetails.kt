package com.boldblot.backgammonplyground.data

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeParseException

private val dayPattern = Regex("""\d{4}-\d{2}-\d{2}""")

/** The played date as typed: YYYY-MM-DD, or empty for unknown (null). The failure's message says what is wrong. */
fun parsePlayedDate(text: String, today: LocalDate = LocalDate.now()): Result<LocalDate?> {
    val t = text.trim()
    if (t.isEmpty()) return Result.success(null)
    fun wrong(why: String) = Result.failure<LocalDate?>(IllegalArgumentException(why))
    if (!dayPattern.matches(t)) return wrong("Write the date as YYYY-MM-DD, or leave it empty.")
    val day = try { LocalDate.parse(t) } catch (_: DateTimeParseException) { return wrong("There is no such date.") }
    if (day.isAfter(today)) return wrong("The date is in the future.")
    return Result.success(day)
}

/** When a match of [day] was played: [old] if it is already on that day, which keeps its time, else noon. */
fun playedAtOn(day: LocalDate?, old: Long?, zone: ZoneId = ZoneId.systemDefault()): Long? = when {
    day == null -> null
    old != null && Instant.ofEpochMilli(old).atZone(zone).toLocalDate() == day -> old
    else -> day.atTime(LocalTime.NOON).atZone(zone).toInstant().toEpochMilli()
}
