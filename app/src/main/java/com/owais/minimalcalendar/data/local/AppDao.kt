package com.owais.minimalcalendar.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class EventWithSpace(
    val id: Long,
    val title: String,
    val notes: String,
    val startAt: String,
    val endAt: String,
    val allDay: Boolean,
    val reminderMinutesBefore: Int?,
    val recurrenceRule: String,
    val createdAt: String,
    val updatedAt: String,
    val spaceId: Long?,
    val spaceName: String?,
    val spaceDescription: String?,
    val spaceColorHex: String?,
    val spaceIsDefault: Boolean?,
    val spaceCreatedAt: String?
)

data class TodoWithSpace(
    val id: Long,
    val title: String,
    val notes: String,
    val dueAt: String?,
    val isCompleted: Boolean,
    val spaceId: Long?,
    val priority: Int,
    val reminderAt: String?,
    val createdAt: String,
    val updatedAt: String,
    val spaceName: String?,
    val spaceDescription: String?,
    val spaceColorHex: String?,
    val spaceIsDefault: Boolean?,
    val spaceCreatedAt: String?
)

@Dao
interface AppDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpace(space: SpaceEntity): Long

    @Update
    suspend fun updateSpace(space: SpaceEntity)

    @Query("SELECT * FROM spaces ORDER BY isDefault DESC, name ASC")
    fun observeSpaces(): Flow<List<SpaceEntity>>

    @Query("SELECT * FROM spaces ORDER BY isDefault DESC, name ASC")
    suspend fun getSpaces(): List<SpaceEntity>

    @Query("SELECT * FROM spaces WHERE id = :spaceId LIMIT 1")
    suspend fun getSpaceById(spaceId: Long): SpaceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: EventEntity): Long

    @Update
    suspend fun updateEvent(event: EventEntity)

    @Query("DELETE FROM events WHERE id = :eventId")
    suspend fun deleteEvent(eventId: Long)

    @Query("SELECT * FROM events WHERE id = :eventId LIMIT 1")
    suspend fun getEventById(eventId: Long): EventEntity?

    @Query(
        """
        SELECT e.id, e.title, e.notes, e.startAt, e.endAt, e.allDay, e.reminderMinutesBefore, e.recurrenceRule,
               e.createdAt, e.updatedAt, e.spaceId,
               s.name AS spaceName, s.description AS spaceDescription, s.colorHex AS spaceColorHex,
               s.isDefault AS spaceIsDefault, s.createdAt AS spaceCreatedAt
        FROM events e
        LEFT JOIN spaces s ON e.spaceId = s.id
        WHERE (e.endAt >= :rangeStart AND e.startAt < :rangeEnd)
           OR (e.recurrenceRule != 'NONE' AND e.startAt < :rangeEnd)
        ORDER BY e.startAt ASC
        """
    )
    fun observeEventsInRange(rangeStart: String, rangeEnd: String): Flow<List<EventWithSpace>>

    @Query(
        """
        SELECT e.id, e.title, e.notes, e.startAt, e.endAt, e.allDay, e.reminderMinutesBefore, e.recurrenceRule,
               e.createdAt, e.updatedAt, e.spaceId,
               s.name AS spaceName, s.description AS spaceDescription, s.colorHex AS spaceColorHex,
               s.isDefault AS spaceIsDefault, s.createdAt AS spaceCreatedAt
        FROM events e
        LEFT JOIN spaces s ON e.spaceId = s.id
        WHERE e.spaceId = :spaceId
        ORDER BY e.startAt ASC
        """
    )
    fun observeEventsBySpace(spaceId: Long): Flow<List<EventWithSpace>>

    @Query("SELECT * FROM events")
    suspend fun getAllEvents(): List<EventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTodo(todo: TodoEntity): Long

    @Update
    suspend fun updateTodo(todo: TodoEntity)

    @Query("DELETE FROM todos WHERE id = :todoId")
    suspend fun deleteTodo(todoId: Long)

    @Query("SELECT * FROM todos WHERE id = :todoId LIMIT 1")
    suspend fun getTodoById(todoId: Long): TodoEntity?

    @Query(
        """
        SELECT t.id, t.title, t.notes, t.dueAt, t.isCompleted, t.spaceId, t.priority, t.reminderAt, t.createdAt, t.updatedAt,
               s.name AS spaceName, s.description AS spaceDescription, s.colorHex AS spaceColorHex,
               s.isDefault AS spaceIsDefault, s.createdAt AS spaceCreatedAt
        FROM todos t
        LEFT JOIN spaces s ON t.spaceId = s.id
        WHERE (:includeCompleted = 1 OR t.isCompleted = 0)
        ORDER BY COALESCE(t.dueAt, t.createdAt) ASC
        """
    )
    fun observeTodos(includeCompleted: Boolean): Flow<List<TodoWithSpace>>

    @Query(
        """
        SELECT t.id, t.title, t.notes, t.dueAt, t.isCompleted, t.spaceId, t.priority, t.reminderAt, t.createdAt, t.updatedAt,
               s.name AS spaceName, s.description AS spaceDescription, s.colorHex AS spaceColorHex,
               s.isDefault AS spaceIsDefault, s.createdAt AS spaceCreatedAt
        FROM todos t
        LEFT JOIN spaces s ON t.spaceId = s.id
        WHERE t.spaceId = :spaceId
        ORDER BY COALESCE(t.dueAt, t.createdAt) ASC
        """
    )
    fun observeTodosBySpace(spaceId: Long): Flow<List<TodoWithSpace>>

    @Query("SELECT * FROM todos")
    suspend fun getAllTodos(): List<TodoEntity>

    @Query(
        """
        SELECT t.id, t.title, t.notes, t.dueAt, t.isCompleted, t.spaceId, t.priority, t.reminderAt, t.createdAt, t.updatedAt,
               s.name AS spaceName, s.description AS spaceDescription, s.colorHex AS spaceColorHex,
               s.isDefault AS spaceIsDefault, s.createdAt AS spaceCreatedAt
        FROM todos t
        LEFT JOIN spaces s ON t.spaceId = s.id
        WHERE t.isCompleted = 0
          AND (t.dueAt IS NULL OR (t.dueAt >= :rangeStart AND t.dueAt < :rangeEnd))
        ORDER BY COALESCE(t.dueAt, t.createdAt) ASC
        """
    )
    fun observeTodosForRange(rangeStart: String, rangeEnd: String): Flow<List<TodoWithSpace>>
}
