package com.owais.minimalcalendar.reminders

import com.owais.minimalcalendar.domain.model.Event
import com.owais.minimalcalendar.domain.model.Todo

interface ReminderScheduler {
    suspend fun syncAll(events: List<Event>, todos: List<Todo>)
    fun scheduleReminder(payload: ReminderPayload)
    fun cancelReminder(id: Long, type: ReminderType)
}
