package com.owais.minimalcalendar.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [SpaceEntity::class, EventEntity::class, TodoEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao
}
