package com.owais.minimalcalendar.util

import com.owais.minimalcalendar.domain.model.Event
import com.owais.minimalcalendar.domain.model.EventOccurrence
import com.owais.minimalcalendar.domain.model.RecurrenceRule
import com.owais.minimalcalendar.domain.model.Space
import kotlinx.datetime.Instant
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

object RecurrenceUtils {

    fun expandEvent(
        event: Event,
        space: Space?,
        rangeStart: LocalDateTime,
        rangeEnd: LocalDateTime
    ): List<EventOccurrence> {
        if (event.recurrenceRule == RecurrenceRule.NONE) {
            return listOfNotNull(
                buildOccurrence(event, space, event.startAt, event.endAt)
                    .takeIf { it.endAt > rangeStart && it.startAt < rangeEnd }
            )
        }

        val durationMillis = event.endAt.toInstant(DateTimeUtils.timeZone)
            .toEpochMilliseconds() - event.startAt.toInstant(DateTimeUtils.timeZone).toEpochMilliseconds()
        val occurrences = mutableListOf<EventOccurrence>()
        var cursorStart = event.startAt
        var safety = 0

        while (cursorStart < rangeEnd && safety < 365) {
            val cursorEnd = Instant.fromEpochMilliseconds(
                cursorStart.toInstant(DateTimeUtils.timeZone).toEpochMilliseconds() + durationMillis
            ).toLocalDateTime(DateTimeUtils.timeZone)
            if (cursorEnd > rangeStart && cursorStart < rangeEnd) {
                occurrences += buildOccurrence(event, space, cursorStart, cursorEnd)
            }
            cursorStart = when (event.recurrenceRule) {
                RecurrenceRule.DAILY -> cursorStart.plus(DatePeriod(days = 1))
                RecurrenceRule.WEEKLY -> cursorStart.plus(DatePeriod(days = 7))
                RecurrenceRule.MONTHLY -> cursorStart.plus(DatePeriod(months = 1))
                RecurrenceRule.NONE -> cursorStart
            }
            safety++
        }

        return occurrences
    }

    private fun buildOccurrence(
        event: Event,
        space: Space?,
        start: LocalDateTime,
        end: LocalDateTime
    ) = EventOccurrence(
        sourceEventId = event.id,
        title = event.title,
        notes = event.notes,
        startAt = start,
        endAt = end,
        allDay = event.allDay,
        recurrenceRule = event.recurrenceRule,
        reminderMinutesBefore = event.reminderMinutesBefore,
        space = space
    )
}
