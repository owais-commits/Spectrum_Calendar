package com.owais.minimalcalendar.presentation.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.owais.minimalcalendar.domain.model.AgendaItem
import com.owais.minimalcalendar.domain.model.CalendarDaySummary
import com.owais.minimalcalendar.domain.usecase.AppUseCases
import com.owais.minimalcalendar.presentation.AgendaCard
import com.owais.minimalcalendar.presentation.ScreenHeader
import com.owais.minimalcalendar.util.DateTimeUtils
import com.owais.minimalcalendar.util.Formatters
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

data class CalendarUiState(
    val selectedDate: LocalDate = DateTimeUtils.today(),
    val days: List<CalendarDaySummary> = emptyList(),
    val items: List<AgendaItem> = emptyList()
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    appUseCases: AppUseCases
) : ViewModel() {
    private val selectedDate = MutableStateFlow(DateTimeUtils.today())

    val uiState = selectedDate
        .flatMapLatest { date ->
            appUseCases.observeCalendarTimeline(date).map { items ->
                val days = (-3..10).map { offset ->
                    val day = DateTimeUtils.today().plus(DatePeriod(days = offset))
                    CalendarDaySummary(
                        date = day,
                        isToday = day == DateTimeUtils.today(),
                        dayOfWeek = day.dayOfWeek,
                        eventCount = if (day == date) items.count { it is AgendaItem.EventItem } else 0,
                        todoCount = if (day == date) items.count { it is AgendaItem.TodoItem } else 0
                    )
                }
                CalendarUiState(selectedDate = date, days = days, items = items)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CalendarUiState())

    fun selectDate(date: LocalDate) {
        selectedDate.value = date
    }
}

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel = hiltViewModel(),
    onAddEvent: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenHeader(
                title = "Timeline",
                subtitle = Formatters.shortDate(state.selectedDate),
                action = {
                    FloatingActionButton(onClick = onAddEvent) {
                        Icon(Icons.Outlined.Add, contentDescription = "Add event")
                    }
                }
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.days) { day ->
                    val selected = day.date == state.selectedDate
                    Box(
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.large)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                            )
                            .clickable { viewModel.selectDate(day.date) }
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                day.dayOfWeek.name.take(3),
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                " ${day.date.dayOfMonth}",
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
        if (state.items.isEmpty()) {
            item {
                Text(
                    "No events or todos for this day yet.",
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        } else {
            items(state.items) { item -> AgendaCard(item) }
        }
    }
}
