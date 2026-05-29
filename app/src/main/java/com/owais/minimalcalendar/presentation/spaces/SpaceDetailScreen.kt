package com.owais.minimalcalendar.presentation.spaces

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.owais.minimalcalendar.domain.model.SpaceDetail
import com.owais.minimalcalendar.domain.usecase.AppUseCases
import com.owais.minimalcalendar.presentation.AgendaCard
import com.owais.minimalcalendar.util.DateTimeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.plus

@HiltViewModel
class SpaceDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    appUseCases: AppUseCases
) : ViewModel() {
    private val spaceId: Long = checkNotNull(savedStateHandle["spaceId"])
    val state = appUseCases.observeSpaceDetail(
        spaceId = spaceId,
        rangeStart = DateTimeUtils.startOfDay(DateTimeUtils.today()),
        rangeEnd = DateTimeUtils.endOfDay(DateTimeUtils.today().plus(DatePeriod(days = 14)))
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpaceDetailScreen(
    viewModel: SpaceDetailViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onAddTodo: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(state?.space?.name ?: "Space") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddTodo) {
                Icon(Icons.Outlined.TaskAlt, contentDescription = "Add todo")
            }
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(padding)
        ) {
            item {
                Text(
                    state?.space?.description.orEmpty(),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            item {
                Text("Upcoming", style = MaterialTheme.typography.titleLarge)
            }
            items(state?.upcomingEvents.orEmpty()) { event ->
                AgendaCard(com.owais.minimalcalendar.domain.model.AgendaItem.EventItem(event))
            }
            item {
                Spacer(Modifier.height(12.dp))
                Text("Open todos", style = MaterialTheme.typography.titleLarge)
            }
            items(state?.openTodos.orEmpty()) { todo ->
                AgendaCard(com.owais.minimalcalendar.domain.model.AgendaItem.TodoItem(todo, state?.space))
            }
        }
    }
}
