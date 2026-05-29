package com.owais.minimalcalendar.data.local

import androidx.sqlite.db.SupportSQLiteDatabase
import com.owais.minimalcalendar.domain.model.RecurrenceRule
import com.owais.minimalcalendar.util.DateTimeUtils
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.plus

object SampleSeed {

    fun seed(db: SupportSQLiteDatabase) {
        val now = DateTimeUtils.now()
        val morningStart = DateTimeUtils.atTime(now.date, 9, 0)
        val morningEnd = DateTimeUtils.atTime(now.date, 10, 0)
        val afternoonStart = DateTimeUtils.atTime(now.date, 13, 30)
        val afternoonEnd = DateTimeUtils.atTime(now.date, 14, 30)
        val dinnerStart = DateTimeUtils.atTime(now.date.plus(DatePeriod(days = 1)), 19, 0)
        val dinnerEnd = DateTimeUtils.atTime(now.date.plus(DatePeriod(days = 1)), 20, 0)

        db.execSQL(
            """
            INSERT INTO spaces (id, name, description, colorHex, isDefault, createdAt) VALUES
            (1, 'Focus', 'Deep work and meetings that move projects forward.', '#D8D1C5', 1, '${now}'),
            (2, 'Personal', 'Life admin, health, and home rituals.', '#E8E2D9', 0, '${now}'),
            (3, 'Studio', 'Ideas, reading, writing, and experiments.', '#CAC2B8', 0, '${now}')
            """.trimIndent()
        )

        db.execSQL(
            """
            INSERT INTO events (title, notes, spaceId, startAt, endAt, allDay, reminderMinutesBefore, recurrenceRule, createdAt, updatedAt) VALUES
            ('Daily review', 'Quiet hour to sort priorities and clear inbox drift.', 1, '$morningStart', '$morningEnd', 0, 10, '${RecurrenceRule.DAILY.name}', '$now', '$now'),
            ('Walk and reset', 'Offline reset between work blocks.', 2, '$afternoonStart', '$afternoonEnd', 0, 15, '${RecurrenceRule.NONE.name}', '$now', '$now'),
            ('Dinner with family', 'No devices at the table.', 2, '$dinnerStart', '$dinnerEnd', 0, 30, '${RecurrenceRule.WEEKLY.name}', '$now', '$now')
            """.trimIndent()
        )

        db.execSQL(
            """
            INSERT INTO todos (title, notes, dueAt, isCompleted, spaceId, priority, reminderAt, createdAt, updatedAt) VALUES
            ('Write sprint outline', 'Keep it lean and realistic.', '$morningStart', 0, 1, 2, '$morningStart', '$now', '$now'),
            ('Pick up groceries', 'Fruit, coffee, olive oil.', '$afternoonStart', 0, 2, 1, '$afternoonStart', '$now', '$now'),
            ('Sketch onboarding copy', 'A few calmer variants for empty states.', NULL, 0, 3, 1, NULL, '$now', '$now'),
            ('Archive finished notes', 'A quick tidy-up before the next week.', NULL, 1, 1, 0, NULL, '$now', '$now')
            """.trimIndent()
        )
    }
}
