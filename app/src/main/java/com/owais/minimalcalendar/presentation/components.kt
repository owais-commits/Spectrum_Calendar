package com.owais.minimalcalendar.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.owais.minimalcalendar.domain.model.AgendaItem
import com.owais.minimalcalendar.domain.model.Space
import com.owais.minimalcalendar.util.Formatters

@Composable
fun ScreenHeader(title: String, subtitle: String, action: @Composable (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column {
            Text(title, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
        }
        action?.invoke()
    }
}

@Composable
fun AgendaCard(item: AgendaItem, modifier: Modifier = Modifier) {
    val space = when (item) {
        is AgendaItem.EventItem -> item.event.space
        is AgendaItem.TodoItem -> item.space
    }
    val title = when (item) {
        is AgendaItem.EventItem -> item.event.title
        is AgendaItem.TodoItem -> item.todo.title
    }
    val notes = when (item) {
        is AgendaItem.EventItem -> item.event.notes
        is AgendaItem.TodoItem -> item.todo.notes
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TimeMarker(space)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        Formatters.agendaTime(item),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
            if (notes.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(notes, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun TimeMarker(space: Space?) {
    val color = space?.colorHex?.let(::parseColor) ?: MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier
            .width(10.dp)
            .height(42.dp)
            .background(color = color, shape = RoundedCornerShape(99.dp))
    )
}

@Composable
fun SpaceChip(space: Space?, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    if (space == null) return
    AssistChip(
        onClick = { onClick?.invoke() },
        modifier = modifier,
        label = { Text(space.name) },
        colors = AssistChipDefaults.assistChipColors(containerColor = parseColor(space.colorHex).copy(alpha = 0.22f))
    )
}

private fun parseColor(value: String): Color = runCatching {
    Color(android.graphics.Color.parseColor(value))
}.getOrDefault(Color(0xFF1B1A18))
