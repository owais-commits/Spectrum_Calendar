package com.owais.minimalcalendar.util

import com.owais.minimalcalendar.domain.model.AgendaItem
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

private fun LocalDateTime.asJava() = java.time.LocalDateTime.parse(toString())
private fun LocalDate.asJava() = java.time.LocalDate.parse(toString())

object Formatters {
    private val dateFormatter = DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault())
    private val fullDateFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())
    private val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())

    fun shortDate(date: LocalDate): String = date.asJava().format(dateFormatter)

    fun fullDate(date: LocalDate): String = date.asJava().format(fullDateFormatter)

    fun time(dateTime: LocalDateTime): String = dateTime.asJava().format(timeFormatter)

    fun agendaTime(item: AgendaItem): String = when (item) {
        is AgendaItem.EventItem -> if (item.event.allDay) "All day" else "${time(item.event.startAt)} - ${time(item.event.endAt)}"
        is AgendaItem.TodoItem -> item.todo.dueAt?.let { "Due ${time(it)}" } ?: "No due time"
    }
}
