package com.owais.minimalcalendar.reminders

enum class ReminderType {
    EVENT,
    TODO
}

data class ReminderPayload(
    val id: Long,
    val title: String,
    val message: String,
    val triggerAtMillis: Long,
    val type: ReminderType
)
