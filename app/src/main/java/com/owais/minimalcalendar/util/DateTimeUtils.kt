package com.owais.minimalcalendar.util

import kotlinx.datetime.Clock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.Instant
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

object DateTimeUtils {
    val timeZone: TimeZone = TimeZone.currentSystemDefault()

    fun now(): LocalDateTime = Clock.System.now().toLocalDateTime(timeZone)

    fun today(): LocalDate = now().date

    fun startOfDay(date: LocalDate): LocalDateTime = date.atStartOfDayIn(timeZone).toLocalDateTime(timeZone)

    fun endOfDay(date: LocalDate): LocalDateTime = startOfDay(date.plus(DatePeriod(days = 1)))

    fun toEpochMillis(dateTime: LocalDateTime): Long = dateTime.toInstant(timeZone).toEpochMilliseconds()

    fun addMinutes(dateTime: LocalDateTime, minutes: Int): LocalDateTime = Instant.fromEpochMilliseconds(
        toEpochMillis(dateTime) + minutes * 60_000L
    ).toLocalDateTime(timeZone)

    fun addHours(dateTime: LocalDateTime, hours: Int): LocalDateTime = addMinutes(dateTime, hours * 60)

    fun atTime(date: LocalDate, hour: Int, minute: Int): LocalDateTime =
        LocalDateTime(date.year, date.monthNumber, date.dayOfMonth, hour, minute)

    fun addDays(dateTime: LocalDateTime, days: Int): LocalDateTime {
        val shifted = java.time.LocalDateTime.parse(dateTime.toString()).plusDays(days.toLong())
        return LocalDateTime.parse(shifted.toString())
    }

    fun addWeeks(dateTime: LocalDateTime, weeks: Int): LocalDateTime = addDays(dateTime, weeks * 7)

    fun addMonths(dateTime: LocalDateTime, months: Int): LocalDateTime {
        val shifted = java.time.LocalDateTime.parse(dateTime.toString()).plusMonths(months.toLong())
        return LocalDateTime.parse(shifted.toString())
    }
}
