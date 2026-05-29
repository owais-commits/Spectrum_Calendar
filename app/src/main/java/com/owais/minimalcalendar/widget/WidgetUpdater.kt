package com.owais.minimalcalendar.widget

import android.content.Context
import androidx.glance.appwidget.updateAll

object WidgetUpdater {
    suspend fun updateAll(context: Context) {
        MinimalAgendaWidget().updateAll(context)
    }
}
