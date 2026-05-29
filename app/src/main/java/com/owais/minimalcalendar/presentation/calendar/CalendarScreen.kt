package com.owais.minimalcalendar.presentation.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.owais.minimalcalendar.domain.model.AgendaItem
import com.owais.minimalcalendar.domain.model.CalendarTimelineDay
import com.owais.minimalcalendar.domain.usecase.AppUseCases
import com.owais.minimalcalendar.util.DateTimeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

data class CalendarUiState(
    val today: LocalDate = DateTimeUtils.today(),
    val days: List<CalendarTimelineDay> = emptyList()
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    appUseCases: AppUseCases
) : ViewModel() {
    private val today = DateTimeUtils.today()
    private val startDate = today.plus(DatePeriod(days = -21))
    private val totalDays = 120

    val uiState = appUseCases.observeCalendarTimelineDays(
        startDate = startDate,
        dayCount = totalDays,
        includeCompletedTodos = true
    ).map { days ->
        CalendarUiState(today = today, days = days)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CalendarUiState(today = today))

    fun todayIndex(): Int = 21
}

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val todayIndex = viewModel.todayIndex().coerceAtMost((state.days.size - 1).coerceAtLeast(0))

    LaunchedEffect(state.days.size) {
        if (state.days.isNotEmpty() && listState.firstVisibleItemIndex == 0) {
            listState.scrollToItem(todayIndex)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(start = 24.dp, top = 28.dp, end = 24.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(30.dp)
        ) {
            itemsIndexed(state.days, key = { _, day -> day.date.toString() }) { _, day ->
                CalendarDayBlock(day = day)
            }
        }

        FloatingActionButton(
            onClick = {
                scope.launch {
                    listState.animateScrollToItem(todayIndex)
                }
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 28.dp)
                .size(42.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shape = CircleShape
        ) {
            Icon(
                imageVector = Icons.Outlined.Today,
                contentDescription = "Jump to today",
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun CalendarDayBlock(day: CalendarTimelineDay) {
    val numeralColor = when {
        day.isToday -> MaterialTheme.colorScheme.primary
        day.items.isEmpty() -> MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
        else -> MaterialTheme.colorScheme.onBackground
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = day.date.dayOfMonth.toString(),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = numeralColor
                )
            )
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = day.date.dayOfWeek.name.lowercase().replaceFirstChar(Char::titlecase),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (day.isToday) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f)
                )
                Text(
                    text = day.date.month.name.lowercase().replaceFirstChar(Char::titlecase),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = if (day.isToday) 0.85f else 0.55f)
                )
            }
        }

        if (day.items.isEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                day.items.forEach { item ->
                    CalendarTimelineRow(item = item, muted = false)
                }
            }
        }
    }
}

@Composable
private fun CalendarTimelineRow(item: AgendaItem, muted: Boolean = false) {
    val metadata = when (item) {
        is AgendaItem.EventItem -> if (item.event.allDay) "ALL DAY" else formatCompactTime(item.event.startAt)
        is AgendaItem.TodoItem -> when {
            item.todo.isCompleted -> "DONE"
            item.todo.dueAt != null -> "TODO"
            else -> "TODO"
        }
    }
    val title = when (item) {
        is AgendaItem.EventItem -> item.event.title
        is AgendaItem.TodoItem -> item.todo.title
    }
    val tint = when (item) {
        is AgendaItem.TodoItem -> item.space?.colorHex?.let(::colorFromHex)?.copy(alpha = 0.72f)
            ?: MaterialTheme.colorScheme.secondary.copy(alpha = 0.72f)
        is AgendaItem.EventItem -> item.event.space?.colorHex?.let(::colorFromHex)?.copy(alpha = 0.72f)
            ?: MaterialTheme.colorScheme.secondary.copy(alpha = 0.72f)
    }

    Surface(
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = metadata,
                modifier = Modifier.width(74.dp),
                style = MaterialTheme.typography.labelLarge,
                color = tint.copy(alpha = if (muted) 0.32f else 1f),
                textAlign = TextAlign.Start
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = if (muted) 0.38f else 0.92f)
            )
        }
    }
}

private fun formatCompactTime(dateTime: kotlinx.datetime.LocalDateTime): String {
    val local = java.time.LocalDateTime.parse(dateTime.toString())
    return local.format(java.time.format.DateTimeFormatter.ofPattern("h:mm a"))
        .replace(" AM", "A")
        .replace(" PM", "P")
}

private fun colorFromHex(hex: String): Color = runCatching {
    Color(android.graphics.Color.parseColor(hex))
}.getOrDefault(Color(0xFFB9A7C9))
