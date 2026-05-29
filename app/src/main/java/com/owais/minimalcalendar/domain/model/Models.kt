package com.owais.minimalcalendar.domain.model

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

enum class RecurrenceRule {
    NONE,
    DAILY,
    WEEKLY,
    MONTHLY
}

data class Space(
    val id: Long = 0,
    val name: String,
    val description: String,
    val colorHex: String,
    val isDefault: Boolean,
    val createdAt: LocalDateTime
)

data class Event(
    val id: Long = 0,
    val title: String,
    val notes: String,
    val spaceId: Long?,
    val startAt: LocalDateTime,
    val endAt: LocalDateTime,
    val allDay: Boolean,
    val reminderMinutesBefore: Int?,
    val recurrenceRule: RecurrenceRule,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

data class Todo(
    val id: Long = 0,
    val title: String,
    val notes: String,
    val dueAt: LocalDateTime?,
    val isCompleted: Boolean,
    val spaceId: Long?,
    val priority: Int,
    val reminderAt: LocalDateTime?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

data class EventOccurrence(
    val sourceEventId: Long,
    val title: String,
    val notes: String,
    val startAt: LocalDateTime,
    val endAt: LocalDateTime,
    val allDay: Boolean,
    val recurrenceRule: RecurrenceRule,
    val reminderMinutesBefore: Int?,
    val space: Space?
)

sealed interface AgendaItem {
    val sortAt: LocalDateTime

    data class EventItem(val event: EventOccurrence) : AgendaItem {
        override val sortAt: LocalDateTime = event.startAt
    }

    data class TodoItem(val todo: Todo, val space: Space?) : AgendaItem {
        override val sortAt: LocalDateTime = todo.dueAt ?: todo.createdAt
    }
}

data class SpaceDetail(
    val space: Space,
    val upcomingEvents: List<EventOccurrence>,
    val openTodos: List<Todo>
)

data class CalendarDaySummary(
    val date: LocalDate,
    val isToday: Boolean,
    val dayOfWeek: DayOfWeek,
    val eventCount: Int,
    val todoCount: Int
)

data class CalendarTimelineDay(
    val date: LocalDate,
    val isToday: Boolean,
    val items: List<AgendaItem>
)

data class SettingsState(
    val dailyRemindersEnabled: Boolean = true,
    val showCompletedTodos: Boolean = false,
    val compactWidget: Boolean = false
)
