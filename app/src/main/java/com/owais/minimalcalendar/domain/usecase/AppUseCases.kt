package com.owais.minimalcalendar.domain.usecase

import com.owais.minimalcalendar.domain.model.AgendaItem
import com.owais.minimalcalendar.domain.model.Event
import com.owais.minimalcalendar.domain.model.SettingsState
import com.owais.minimalcalendar.domain.model.Space
import com.owais.minimalcalendar.domain.model.SpaceDetail
import com.owais.minimalcalendar.domain.model.Todo
import com.owais.minimalcalendar.domain.repository.AgendaRepository
import com.owais.minimalcalendar.domain.repository.EventRepository
import com.owais.minimalcalendar.domain.repository.SettingsRepository
import com.owais.minimalcalendar.domain.repository.SpaceRepository
import com.owais.minimalcalendar.domain.repository.TodoRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

@Singleton
class AppUseCases @Inject constructor(
    private val agendaRepository: AgendaRepository,
    private val eventRepository: EventRepository,
    private val todoRepository: TodoRepository,
    private val spaceRepository: SpaceRepository,
    private val settingsRepository: SettingsRepository
) {
    fun observeAgenda(date: LocalDate, includeCompletedTodos: Boolean): Flow<List<AgendaItem>> =
        agendaRepository.observeAgenda(date, includeCompletedTodos)

    fun observeCalendarTimeline(date: LocalDate): Flow<List<AgendaItem>> =
        agendaRepository.observeCalendarTimeline(date)

    suspend fun getTodayPreview(limit: Int): List<AgendaItem> = agendaRepository.getTodayPreview(limit)

    fun observeSpaces(): Flow<List<Space>> = spaceRepository.observeSpaces()

    suspend fun getSpaces(): List<Space> = spaceRepository.getSpaces()

    suspend fun getSpace(spaceId: Long): Space? = spaceRepository.getSpace(spaceId)

    fun observeSpaceDetail(
        spaceId: Long,
        rangeStart: LocalDateTime,
        rangeEnd: LocalDateTime
    ): Flow<SpaceDetail?> = spaceRepository.observeSpaceDetail(spaceId, rangeStart, rangeEnd)

    suspend fun getEvent(eventId: Long): Event? = eventRepository.getEvent(eventId)

    suspend fun saveEvent(event: Event): Long = eventRepository.saveEvent(event)

    suspend fun deleteEvent(eventId: Long) = eventRepository.deleteEvent(eventId)

    suspend fun getTodo(todoId: Long): Todo? = todoRepository.getTodo(todoId)

    suspend fun saveTodo(todo: Todo): Long = todoRepository.saveTodo(todo)

    suspend fun deleteTodo(todoId: Long) = todoRepository.deleteTodo(todoId)

    val settings: Flow<SettingsState> = settingsRepository.settings

    suspend fun setDailyRemindersEnabled(enabled: Boolean) = settingsRepository.setDailyRemindersEnabled(enabled)

    suspend fun setShowCompletedTodos(enabled: Boolean) = settingsRepository.setShowCompletedTodos(enabled)

    suspend fun setCompactWidget(enabled: Boolean) = settingsRepository.setCompactWidget(enabled)
}
