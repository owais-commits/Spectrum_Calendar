package com.owais.minimalcalendar.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.owais.minimalcalendar.domain.model.AgendaItem
import com.owais.minimalcalendar.domain.usecase.AppUseCases
import com.owais.minimalcalendar.presentation.AgendaCard
import com.owais.minimalcalendar.presentation.ScreenHeader
import com.owais.minimalcalendar.util.DateTimeUtils
import com.owais.minimalcalendar.util.Formatters
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val items: List<AgendaItem> = emptyList(),
    val includeCompleted: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    appUseCases: AppUseCases
) : ViewModel() {
    private val today = DateTimeUtils.today()
    val uiState = combine(
        appUseCases.settings,
        appUseCases.observeAgenda(today, includeCompletedTodos = true)
    ) { settings, items ->
        HomeUiState(
            items = items.filter { settings.showCompletedTodos || it !is AgendaItem.TodoItem || !it.todo.isCompleted },
            includeCompleted = settings.showCompletedTodos
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onAddEvent: () -> Unit,
    onAddTodo: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var expanded by remember { mutableStateOf(false) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenHeader(
                title = "Today",
                subtitle = Formatters.fullDate(DateTimeUtils.today()),
                action = {
                    Column {
                        FloatingActionButton(onClick = { expanded = true }) {
                            Icon(Icons.Outlined.Add, contentDescription = "Add")
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            DropdownMenuItem(
                                text = { Text("New event") },
                                onClick = {
                                    expanded = false
                                    onAddEvent()
                                },
                                leadingIcon = { Icon(Icons.Outlined.Event, contentDescription = null) }
                            )
                            DropdownMenuItem(
                                text = { Text("New todo") },
                                onClick = {
                                    expanded = false
                                    onAddTodo()
                                },
                                leadingIcon = { Icon(Icons.Outlined.TaskAlt, contentDescription = null) }
                            )
                        }
                    }
                }
            )
        }
        if (state.items.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp)
                ) {
                    Text("A calm day.", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Your agenda is empty for now. Add an event or a todo to start shaping today.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        } else {
            items(state.items) { item ->
                AgendaCard(item)
            }
        }
    }
}
