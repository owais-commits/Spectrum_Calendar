package com.owais.minimalcalendar.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.owais.minimalcalendar.domain.model.Event
import com.owais.minimalcalendar.domain.model.RecurrenceRule
import com.owais.minimalcalendar.domain.model.Todo
import com.owais.minimalcalendar.util.DateTimeUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.plus

@Singleton
class ReminderSchedulerImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val alarmManager: AlarmManager
) : ReminderScheduler {

    override suspend fun syncAll(events: List<Event>, todos: List<Todo>) {
        events.forEach { event ->
            cancelReminder(event.id, ReminderType.EVENT)
            val reminderMinutes = event.reminderMinutesBefore ?: return@forEach
            val nextStart = nextUpcomingEventStart(event) ?: return@forEach
            val triggerAt = DateTimeUtils.toEpochMillis(nextStart) - reminderMinutes * 60_000L
            if (triggerAt > System.currentTimeMillis()) {
                scheduleReminder(
                    ReminderPayload(
                        id = event.id,
                        title = event.title,
                        message = event.notes.ifBlank { "Upcoming event" },
                        triggerAtMillis = triggerAt,
                        type = ReminderType.EVENT
                    )
                )
            }
        }

        todos.forEach { todo ->
            cancelReminder(todo.id, ReminderType.TODO)
            val reminderAt = todo.reminderAt ?: return@forEach
            val triggerAt = DateTimeUtils.toEpochMillis(reminderAt)
            if (!todo.isCompleted && triggerAt > System.currentTimeMillis()) {
                scheduleReminder(
                    ReminderPayload(
                        id = todo.id,
                        title = todo.title,
                        message = todo.notes.ifBlank { "Todo reminder" },
                        triggerAtMillis = triggerAt,
                        type = ReminderType.TODO
                    )
                )
            }
        }
    }

    override fun scheduleReminder(payload: ReminderPayload) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_TITLE, payload.title)
            putExtra(ReminderReceiver.EXTRA_MESSAGE, payload.message)
            putExtra(ReminderReceiver.EXTRA_TYPE, payload.type.name)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode(payload.id, payload.type),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, payload.triggerAtMillis, pendingIntent)
    }

    override fun cancelReminder(id: Long, type: ReminderType) {
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode(id, type),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    private fun nextUpcomingEventStart(event: Event) = when (event.recurrenceRule) {
        RecurrenceRule.NONE -> event.startAt.takeIf { DateTimeUtils.toEpochMillis(it) > System.currentTimeMillis() }
        else -> {
            var candidate = event.startAt
            var safety = 0
            while (DateTimeUtils.toEpochMillis(candidate) <= System.currentTimeMillis() && safety < 365) {
                candidate = when (event.recurrenceRule) {
                    RecurrenceRule.DAILY -> candidate.plus(DatePeriod(days = 1))
                    RecurrenceRule.WEEKLY -> candidate.plus(DatePeriod(days = 7))
                    RecurrenceRule.MONTHLY -> candidate.plus(DatePeriod(months = 1))
                    RecurrenceRule.NONE -> candidate
                }
                safety++
            }
            candidate
        }
    }

    private fun requestCode(id: Long, type: ReminderType): Int =
        "${type.name}-$id".hashCode()
}
