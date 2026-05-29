package com.owais.minimalcalendar.domain.repository

import com.owais.minimalcalendar.domain.model.AgendaItem
import com.owais.minimalcalendar.domain.model.Event
import com.owais.minimalcalendar.domain.model.EventOccurrence
import com.owais.minimalcalendar.domain.model.SettingsState
import com.owais.minimalcalendar.domain.model.Space
import com.owais.minimalcalendar.domain.model.SpaceDetail
import com.owais.minimalcalendar.domain.model.Todo
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

interface EventRepository {
    fun observeEvents(rangeStart: LocalDateTime, rangeEnd: LocalDateTime): Flow<List<EventOccurrence>>
    fun observeEventsForSpace(spaceId: Long, rangeStart: LocalDateTime, rangeEnd: LocalDateTime): Flow<List<EventOccurrence>>
    suspend fun getEvent(eventId: Long): Event?
    suspend fun getAllEvents(): List<Event>
    suspend fun saveEvent(event: Event): Long
    suspend fun deleteEvent(eventId: Long)
}

interface TodoRepository {
    fun observeTodos(includeCompleted: Boolean): Flow<List<Pair<Todo, Space?>>>
    fun observeTodosForRange(rangeStart: LocalDateTime, rangeEnd: LocalDateTime): Flow<List<Pair<Todo, Space?>>>
    fun observeTodosForSpace(spaceId: Long): Flow<List<Pair<Todo, Space?>>>
    suspend fun getTodo(todoId: Long): Todo?
    suspend fun getAllTodos(): List<Todo>
    suspend fun saveTodo(todo: Todo): Long
    suspend fun deleteTodo(todoId: Long)
}

interface SpaceRepository {
    fun observeSpaces(): Flow<List<Space>>
    suspend fun getSpaces(): List<Space>
    suspend fun getSpace(spaceId: Long): Space?
    fun observeSpaceDetail(spaceId: Long, rangeStart: LocalDateTime, rangeEnd: LocalDateTime): Flow<SpaceDetail?>
}

interface AgendaRepository {
    fun observeAgenda(date: LocalDate, includeCompletedTodos: Boolean): Flow<List<AgendaItem>>
    fun observeCalendarTimeline(date: LocalDate): Flow<List<AgendaItem>>
    suspend fun getTodayPreview(limit: Int): List<AgendaItem>
}

interface SettingsRepository {
    val settings: Flow<SettingsState>
    suspend fun setDailyRemindersEnabled(enabled: Boolean)
    suspend fun setShowCompletedTodos(enabled: Boolean)
    suspend fun setCompactWidget(enabled: Boolean)
}
