package com.owais.minimalcalendar.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.owais.minimalcalendar.data.local.AppDao
import com.owais.minimalcalendar.data.local.toDomain
import com.owais.minimalcalendar.data.local.toDomainPair
import com.owais.minimalcalendar.data.local.toEntity
import com.owais.minimalcalendar.domain.model.AgendaItem
import com.owais.minimalcalendar.domain.model.Event
import com.owais.minimalcalendar.domain.model.EventOccurrence
import com.owais.minimalcalendar.domain.model.SettingsState
import com.owais.minimalcalendar.domain.model.Space
import com.owais.minimalcalendar.domain.model.SpaceDetail
import com.owais.minimalcalendar.domain.model.Todo
import com.owais.minimalcalendar.domain.repository.AgendaRepository
import com.owais.minimalcalendar.domain.repository.EventRepository
import com.owais.minimalcalendar.domain.repository.SettingsRepository
import com.owais.minimalcalendar.domain.repository.SpaceRepository
import com.owais.minimalcalendar.domain.repository.TodoRepository
import com.owais.minimalcalendar.util.DateTimeUtils
import com.owais.minimalcalendar.util.RecurrenceUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

private val Context.dataStore by preferencesDataStore(name = "settings")

@Singleton
class EventRepositoryImpl @Inject constructor(
    private val dao: AppDao
) : EventRepository {
    override fun observeEvents(
        rangeStart: LocalDateTime,
        rangeEnd: LocalDateTime
    ): Flow<List<EventOccurrence>> {
        return dao.observeEventsInRange(rangeStart.toString(), rangeEnd.toString()).map { rows ->
            rows.map { it.toDomainPair() }
                .flatMap { (event, space) ->
                    RecurrenceUtils.expandEvent(event, space, rangeStart, rangeEnd)
                }
                .sortedBy { it.startAt }
        }
    }

    override fun observeEventsForSpace(
        spaceId: Long,
        rangeStart: LocalDateTime,
        rangeEnd: LocalDateTime
    ): Flow<List<EventOccurrence>> {
        return dao.observeEventsBySpace(spaceId).map { rows ->
            rows.map { it.toDomainPair() }
                .flatMap { (event, space) ->
                    RecurrenceUtils.expandEvent(event, space, rangeStart, rangeEnd)
                }
                .sortedBy { it.startAt }
        }
    }

    override suspend fun getEvent(eventId: Long): Event? = dao.getEventById(eventId)?.toDomain()

    override suspend fun getAllEvents(): List<Event> = dao.getAllEvents().map { it.toDomain() }

    override suspend fun saveEvent(event: Event): Long {
        return if (event.id == 0L) dao.insertEvent(event.toEntity()) else {
            dao.updateEvent(event.toEntity())
            event.id
        }
    }

    override suspend fun deleteEvent(eventId: Long) {
        dao.deleteEvent(eventId)
    }
}

@Singleton
class TodoRepositoryImpl @Inject constructor(
    private val dao: AppDao
) : TodoRepository {
    override fun observeTodos(includeCompleted: Boolean): Flow<List<Pair<Todo, Space?>>> {
        return dao.observeTodos(includeCompleted).map { rows -> rows.map { it.toDomainPair() } }
    }

    override fun observeTodosForRange(
        rangeStart: LocalDateTime,
        rangeEnd: LocalDateTime
    ): Flow<List<Pair<Todo, Space?>>> {
        return dao.observeTodosForRange(rangeStart.toString(), rangeEnd.toString()).map { rows ->
            rows.map { it.toDomainPair() }
        }
    }

    override fun observeTodosForSpace(spaceId: Long): Flow<List<Pair<Todo, Space?>>> {
        return dao.observeTodosBySpace(spaceId).map { rows -> rows.map { it.toDomainPair() } }
    }

    override suspend fun getTodo(todoId: Long): Todo? = dao.getTodoById(todoId)?.toDomain()

    override suspend fun getAllTodos(): List<Todo> = dao.getAllTodos().map { it.toDomain() }

    override suspend fun saveTodo(todo: Todo): Long {
        return if (todo.id == 0L) dao.insertTodo(todo.toEntity()) else {
            dao.updateTodo(todo.toEntity())
            todo.id
        }
    }

    override suspend fun deleteTodo(todoId: Long) {
        dao.deleteTodo(todoId)
    }
}

@Singleton
class SpaceRepositoryImpl @Inject constructor(
    private val dao: AppDao,
    private val eventRepository: EventRepository,
    private val todoRepository: TodoRepository
) : SpaceRepository {
    override fun observeSpaces(): Flow<List<Space>> = dao.observeSpaces().map { rows -> rows.map { it.toDomain() } }

    override suspend fun getSpaces(): List<Space> = dao.getSpaces().map { it.toDomain() }

    override suspend fun getSpace(spaceId: Long): Space? = dao.getSpaceById(spaceId)?.toDomain()

    override fun observeSpaceDetail(
        spaceId: Long,
        rangeStart: LocalDateTime,
        rangeEnd: LocalDateTime
    ): Flow<SpaceDetail?> {
        return combine(
            observeSpaces(),
            eventRepository.observeEventsForSpace(spaceId, rangeStart, rangeEnd),
            todoRepository.observeTodosForSpace(spaceId)
        ) { spaces, events, todos ->
            val space = spaces.firstOrNull { it.id == spaceId } ?: return@combine null
            SpaceDetail(
                space = space,
                upcomingEvents = events,
                openTodos = todos.map { it.first }.filterNot { it.isCompleted }
            )
        }
    }
}

@Singleton
class AgendaRepositoryImpl @Inject constructor(
    private val eventRepository: EventRepository,
    private val todoRepository: TodoRepository
) : AgendaRepository {
    override fun observeAgenda(date: LocalDate, includeCompletedTodos: Boolean): Flow<List<AgendaItem>> {
        val start = DateTimeUtils.startOfDay(date)
        val end = DateTimeUtils.endOfDay(date)
        return combine(
            eventRepository.observeEvents(start, end),
            todoRepository.observeTodosForRange(start, end)
        ) { events, todos ->
            buildList {
                addAll(events.map { AgendaItem.EventItem(it) })
                addAll(
                    todos.filter { includeCompletedTodos || !it.first.isCompleted }
                        .map { AgendaItem.TodoItem(it.first, it.second) }
                )
            }.sortedBy { it.sortAt }
        }
    }

    override fun observeCalendarTimeline(date: LocalDate): Flow<List<AgendaItem>> =
        observeAgenda(date, includeCompletedTodos = true)

    override suspend fun getTodayPreview(limit: Int): List<AgendaItem> {
        val today = DateTimeUtils.today()
        return observeAgenda(today, includeCompletedTodos = false)
            .map { it.take(limit) }
            .first()
    }
}

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : SettingsRepository {

    private object Keys {
        val dailyReminders = booleanPreferencesKey("daily_reminders")
        val showCompletedTodos = booleanPreferencesKey("show_completed_todos")
        val compactWidget = booleanPreferencesKey("compact_widget")
    }

    override val settings: Flow<SettingsState> = context.dataStore.data.map { prefs ->
        SettingsState(
            dailyRemindersEnabled = prefs[Keys.dailyReminders] ?: true,
            showCompletedTodos = prefs[Keys.showCompletedTodos] ?: false,
            compactWidget = prefs[Keys.compactWidget] ?: false
        )
    }

    override suspend fun setDailyRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.dailyReminders] = enabled }
    }

    override suspend fun setShowCompletedTodos(enabled: Boolean) {
        context.dataStore.edit { it[Keys.showCompletedTodos] = enabled }
    }

    override suspend fun setCompactWidget(enabled: Boolean) {
        context.dataStore.edit { it[Keys.compactWidget] = enabled }
    }
}
