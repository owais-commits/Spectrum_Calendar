package com.owais.minimalcalendar.di

import android.app.AlarmManager
import android.content.Context
import androidx.room.Room
import com.owais.minimalcalendar.data.local.AppDao
import com.owais.minimalcalendar.data.local.AppDatabase
import com.owais.minimalcalendar.data.local.SampleSeed
import com.owais.minimalcalendar.data.repository.AgendaRepositoryImpl
import com.owais.minimalcalendar.data.repository.EventRepositoryImpl
import com.owais.minimalcalendar.data.repository.SettingsRepositoryImpl
import com.owais.minimalcalendar.data.repository.SpaceRepositoryImpl
import com.owais.minimalcalendar.data.repository.TodoRepositoryImpl
import com.owais.minimalcalendar.domain.repository.AgendaRepository
import com.owais.minimalcalendar.domain.repository.EventRepository
import com.owais.minimalcalendar.domain.repository.SettingsRepository
import com.owais.minimalcalendar.domain.repository.SpaceRepository
import com.owais.minimalcalendar.domain.repository.TodoRepository
import com.owais.minimalcalendar.reminders.ReminderScheduler
import com.owais.minimalcalendar.reminders.ReminderSchedulerImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(context, AppDatabase::class.java, "minimal-calendar.db")
            .addCallback(
                object : androidx.room.RoomDatabase.Callback() {
                    override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                        super.onCreate(db)
                        SampleSeed.seed(db)
                    }
                }
            )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideDao(database: AppDatabase): AppDao = database.appDao()

    @Provides
    @Singleton
    fun provideAlarmManager(@ApplicationContext context: Context): AlarmManager {
        return context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindEventRepository(impl: EventRepositoryImpl): EventRepository

    @Binds
    @Singleton
    abstract fun bindTodoRepository(impl: TodoRepositoryImpl): TodoRepository

    @Binds
    @Singleton
    abstract fun bindSpaceRepository(impl: SpaceRepositoryImpl): SpaceRepository

    @Binds
    @Singleton
    abstract fun bindAgendaRepository(impl: AgendaRepositoryImpl): AgendaRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindReminderScheduler(impl: ReminderSchedulerImpl): ReminderScheduler
}
