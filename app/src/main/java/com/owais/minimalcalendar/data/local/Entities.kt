package com.owais.minimalcalendar.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "spaces")
data class SpaceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val colorHex: String,
    val isDefault: Boolean,
    val createdAt: String
)

@Entity(
    tableName = "events",
    foreignKeys = [
        ForeignKey(
            entity = SpaceEntity::class,
            parentColumns = ["id"],
            childColumns = ["spaceId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("spaceId"), Index("startAt"), Index("endAt")]
)
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val notes: String,
    val spaceId: Long?,
    val startAt: String,
    val endAt: String,
    val allDay: Boolean,
    val reminderMinutesBefore: Int?,
    val recurrenceRule: String,
    val createdAt: String,
    val updatedAt: String
)

@Entity(
    tableName = "todos",
    foreignKeys = [
        ForeignKey(
            entity = SpaceEntity::class,
            parentColumns = ["id"],
            childColumns = ["spaceId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("spaceId"), Index("dueAt"), Index("isCompleted")]
)
data class TodoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val notes: String,
    val dueAt: String?,
    val isCompleted: Boolean,
    val spaceId: Long?,
    val priority: Int,
    val reminderAt: String?,
    val createdAt: String,
    val updatedAt: String
)
