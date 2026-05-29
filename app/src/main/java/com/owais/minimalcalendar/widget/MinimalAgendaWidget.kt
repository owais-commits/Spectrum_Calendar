package com.owais.minimalcalendar.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.Text
import com.owais.minimalcalendar.util.DateTimeUtils

class MinimalAgendaWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val today = DateTimeUtils.today()
        provideContent {
            WidgetContent(today.toString())
        }
    }

    @Composable
    private fun WidgetContent(dateText: String) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(text = "Today")
            Spacer(modifier = GlanceModifier.height(12.dp))
            Text(text = dateText)
            Spacer(modifier = GlanceModifier.height(8.dp))
            Text(text = "Open Spectrum to view your agenda.")
        }
    }
}

class MinimalAgendaWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MinimalAgendaWidget()
}
