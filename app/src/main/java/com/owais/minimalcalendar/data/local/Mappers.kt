package com.owais.minimalcalendar.data.local

import com.owais.minimalcalendar.domain.model.Event
import com.owais.minimalcalendar.domain.model.RecurrenceRule
import com.owais.minimalcalendar.domain.model.Space
import com.owais.minimalcalendar.domain.model.Todo
import kotlinx.datetime.LocalDateTime

fun SpaceEntity.toDomain() = Space(
    id = id,
    name = name,
    description = description,
    colorHex = colorHex,
    isDefault = isDefault,
    createdAt = LocalDateTime.parse(createdAt)
)

fun Space.toEntity() = SpaceEntity(
    id = id,
    name = name,
    description = description,
    colorHex = colorHex,
    isDefault = isDefault,
    createdAt = createdAt.toString()
)

fun EventEntity.toDomain() = Event(
    id = id,
    title = title,
    notes = notes,
    spaceId = spaceId,
    startAt = LocalDateTime.parse(startAt),
    endAt = LocalDateTime.parse(endAt),
    allDay = allDay,
    reminderMinutesBefore = reminderMinutesBefore,
    recurrenceRule = RecurrenceRule.valueOf(recurrenceRule),
    createdAt = LocalDateTime.parse(createdAt),
    updatedAt = LocalDateTime.parse(updatedAt)
)

fun Event.toEntity() = EventEntity(
    id = id,
    title = title,
    notes = notes,
    spaceId = spaceId,
    startAt = startAt.toString(),
    endAt = endAt.toString(),
    allDay = allDay,
    reminderMinutesBefore = reminderMinutesBefore,
    recurrenceRule = recurrenceRule.name,
    createdAt = createdAt.toString(),
    updatedAt = updatedAt.toString()
)

fun TodoEntity.toDomain() = Todo(
    id = id,
    title = title,
    notes = notes,
    dueAt = dueAt?.let(LocalDateTime::parse),
    isCompleted = isCompleted,
    spaceId = spaceId,
    priority = priority,
    reminderAt = reminderAt?.let(LocalDateTime::parse),
    createdAt = LocalDateTime.parse(createdAt),
    updatedAt = LocalDateTime.parse(updatedAt)
)

fun Todo.toEntity() = TodoEntity(
    id = id,
    title = title,
    notes = notes,
    dueAt = dueAt?.toString(),
    isCompleted = isCompleted,
    spaceId = spaceId,
    priority = priority,
    reminderAt = reminderAt?.toString(),
    createdAt = createdAt.toString(),
    updatedAt = updatedAt.toString()
)

fun EventWithSpace.toDomainPair(): Pair<Event, Space?> = Event(
    id = id,
    title = title,
    notes = notes,
    spaceId = spaceId,
    startAt = LocalDateTime.parse(startAt),
    endAt = LocalDateTime.parse(endAt),
    allDay = allDay,
    reminderMinutesBefore = reminderMinutesBefore,
    recurrenceRule = RecurrenceRule.valueOf(recurrenceRule),
    createdAt = LocalDateTime.parse(createdAt),
    updatedAt = LocalDateTime.parse(updatedAt)
) to spaceOrNull()

fun TodoWithSpace.toDomainPair(): Pair<Todo, Space?> = Todo(
    id = id,
    title = title,
    notes = notes,
    dueAt = dueAt?.let(LocalDateTime::parse),
    isCompleted = isCompleted,
    spaceId = spaceId,
    priority = priority,
    reminderAt = reminderAt?.let(LocalDateTime::parse),
    createdAt = LocalDateTime.parse(createdAt),
    updatedAt = LocalDateTime.parse(updatedAt)
) to spaceOrNull()

private fun EventWithSpace.spaceOrNull(): Space? {
    val name = spaceName ?: return null
    return Space(
        id = spaceId ?: 0,
        name = name,
        description = spaceDescription.orEmpty(),
        colorHex = spaceColorHex ?: "#D6D3D1",
        isDefault = spaceIsDefault ?: false,
        createdAt = LocalDateTime.parse(spaceCreatedAt ?: createdAt)
    )
}

private fun TodoWithSpace.spaceOrNull(): Space? {
    val name = spaceName ?: return null
    return Space(
        id = spaceId ?: 0,
        name = name,
        description = spaceDescription.orEmpty(),
        colorHex = spaceColorHex ?: "#D6D3D1",
        isDefault = spaceIsDefault ?: false,
        createdAt = LocalDateTime.parse(spaceCreatedAt ?: createdAt)
    )
}
