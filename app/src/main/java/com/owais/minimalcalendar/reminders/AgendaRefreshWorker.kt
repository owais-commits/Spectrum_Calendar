package com.owais.minimalcalendar.reminders

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.owais.minimalcalendar.domain.repository.EventRepository
import com.owais.minimalcalendar.domain.repository.TodoRepository
import com.owais.minimalcalendar.widget.WidgetUpdater
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class AgendaRefreshWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val eventRepository: EventRepository,
    private val todoRepository: TodoRepository,
    private val reminderScheduler: ReminderScheduler
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        reminderScheduler.syncAll(eventRepository.getAllEvents(), todoRepository.getAllTodos())
        WidgetUpdater.updateAll(applicationContext)
        return Result.success()
    }

    companion object {
        const val WORK_NAME = "agenda_refresh"
    }
}
