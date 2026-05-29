package com.owais.minimalcalendar.domain.usecase

import com.owais.minimalcalendar.domain.model.AgendaItem
import com.owais.minimalcalendar.domain.model.CalendarTimelineDay
import com.owais.minimalcalendar.domain.model.Event
import com.owais.minimalcalendar.domain.model.SettingsState
import com.owais.minimalcalendar.domain.model.Space
import com.owais.minimalcalendar.domain.model.SpaceDetail
import com.owais.minimalcalendar.domain.model.Todo
import com.owais.minimalcalendar.util.DateTimeUtils
import com.owais.minimalcalendar.domain.repository.AgendaRepository
import com.owais.minimalcalendar.domain.repository.EventRepository
import com.owais.minimalcalendar.domain.repository.SettingsRepository
import com.owais.minimalcalendar.domain.repository.SpaceRepository
import com.owais.minimalcalendar.domain.repository.TodoRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.plus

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

    fun observeCalendarTimelineDays(
        startDate: LocalDate,
        dayCount: Int,
        includeCompletedTodos: Boolean = true
    ): Flow<List<CalendarTimelineDay>> {
        val endDateExclusive = startDate.plus(DatePeriod(days = dayCount))
        val rangeStart = DateTimeUtils.startOfDay(startDate)
        val rangeEnd = DateTimeUtils.startOfDay(endDateExclusive)
        val dates = (0 until dayCount).map { offset -> startDate.plus(DatePeriod(days = offset)) }

        return combine(
            eventRepository.observeEvents(rangeStart, rangeEnd),
            todoRepository.observeTodos(includeCompleted = true)
        ) { events, todos ->
            val itemsByDate = buildMap<LocalDate, MutableList<AgendaItem>> {
                events.forEach { event ->
                    val date = event.startAt.date
                    if (date >= startDate && date < endDateExclusive) {
                        getOrPut(date) { mutableListOf() }.add(AgendaItem.EventItem(event))
                    }
                }
                todos.forEach { (todo, space) ->
                    if (!includeCompletedTodos && todo.isCompleted) return@forEach
                    val date = todo.dueAt?.date ?: todo.createdAt.date
                    if (date >= startDate && date < endDateExclusive) {
                        getOrPut(date) { mutableListOf() }.add(AgendaItem.TodoItem(todo, space))
                    }
                }
            }

            dates.map { date ->
                CalendarTimelineDay(
                    date = date,
                    isToday = date == DateTimeUtils.today(),
                    items = itemsByDate[date].orEmpty().sortedBy { it.sortAt }
                )
            }
        }
    }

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
