package com.owais.minimalcalendar.presentation.todos

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.owais.minimalcalendar.domain.model.Space
import com.owais.minimalcalendar.domain.model.Todo
import com.owais.minimalcalendar.domain.usecase.AppUseCases
import com.owais.minimalcalendar.presentation.events.SimpleDropdown
import com.owais.minimalcalendar.reminders.ReminderScheduler
import com.owais.minimalcalendar.util.DateTimeUtils
import com.owais.minimalcalendar.util.Formatters
import com.owais.minimalcalendar.widget.WidgetUpdater
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toLocalDateTime

data class TodoEditorUiState(
    val id: Long = 0,
    val title: String = "",
    val notes: String = "",
    val spaces: List<Space> = emptyList(),
    val spaceId: Long? = null,
    val dueAt: LocalDateTime? = null,
    val reminderAt: LocalDateTime? = null,
    val priority: Int = 1,
    val isCompleted: Boolean = false
)

@HiltViewModel
class TodoEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val appUseCases: AppUseCases,
    private val reminderScheduler: ReminderScheduler,
    @ApplicationContext private val context: Context
) : ViewModel() {
    private val todoId = savedStateHandle.get<String?>("todoId")?.toLongOrNull()
    private val _uiState = MutableStateFlow(TodoEditorUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val spaces = appUseCases.getSpaces()
            val todo = todoId?.let { appUseCases.getTodo(it) }
            _uiState.value = if (todo == null) {
                _uiState.value.copy(spaces = spaces)
            } else {
                TodoEditorUiState(
                    id = todo.id,
                    title = todo.title,
                    notes = todo.notes,
                    spaces = spaces,
                    spaceId = todo.spaceId,
                    dueAt = todo.dueAt,
                    reminderAt = todo.reminderAt,
                    priority = todo.priority,
                    isCompleted = todo.isCompleted
                )
            }
        }
    }

    fun update(transform: (TodoEditorUiState) -> TodoEditorUiState) {
        _uiState.value = transform(_uiState.value)
    }

    fun save(onSaved: () -> Unit) {
        viewModelScope.launch {
            val current = _uiState.value
            val now = DateTimeUtils.now()
            val existingCreatedAt = current.id.takeIf { it != 0L }?.let { appUseCases.getTodo(it)?.createdAt }
            val draft = Todo(
                id = current.id,
                title = current.title.trim(),
                notes = current.notes.trim(),
                dueAt = current.dueAt,
                isCompleted = current.isCompleted,
                spaceId = current.spaceId,
                priority = current.priority,
                reminderAt = current.reminderAt,
                createdAt = existingCreatedAt ?: now,
                updatedAt = now
            )
            val savedId = appUseCases.saveTodo(draft)
            reminderScheduler.syncAll(events = emptyList(), todos = listOf(draft.copy(id = if (draft.id == 0L) savedId else draft.id)))
            WidgetUpdater.updateAll(context)
            onSaved()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoEditorScreen(
    viewModel: TodoEditorViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (state.id == 0L) "Add todo" else "Edit todo") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                OutlinedTextField(
                    value = state.title,
                    onValueChange = { value -> viewModel.update { it.copy(title = value) } },
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = state.notes,
                    onValueChange = { value -> viewModel.update { it.copy(notes = value) } },
                    label = { Text("Notes") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }
            item {
                SimpleDropdown(
                    label = "Space",
                    currentLabel = state.spaces.firstOrNull { it.id == state.spaceId }?.name ?: "None",
                    options = listOf(null) + state.spaces.map { it.id },
                    optionLabel = { id -> state.spaces.firstOrNull { it.id == id }?.name ?: "None" },
                    onSelected = { id -> viewModel.update { it.copy(spaceId = id) } }
                )
            }
            item {
                OptionalDateTimeRow(
                    title = "Due",
                    value = state.dueAt?.let { "${Formatters.shortDate(it.date)} at ${Formatters.time(it)}" } ?: "No due date",
                    onPick = { pickDateTime(context, state.dueAt ?: DateTimeUtils.now()) { dateTime -> viewModel.update { it.copy(dueAt = dateTime) } } },
                    onClear = { viewModel.update { it.copy(dueAt = null) } }
                )
            }
            item {
                OptionalDateTimeRow(
                    title = "Reminder",
                    value = state.reminderAt?.let { "${Formatters.shortDate(it.date)} at ${Formatters.time(it)}" } ?: "No reminder",
                    onPick = { pickDateTime(context, state.reminderAt ?: state.dueAt ?: DateTimeUtils.now()) { dateTime -> viewModel.update { it.copy(reminderAt = dateTime) } } },
                    onClear = { viewModel.update { it.copy(reminderAt = null) } }
                )
            }
            item {
                SimpleDropdown(
                    label = "Priority",
                    currentLabel = priorityLabel(state.priority),
                    options = listOf(0, 1, 2),
                    optionLabel = ::priorityLabel,
                    onSelected = { value -> viewModel.update { it.copy(priority = value) } }
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Checkbox(
                        checked = state.isCompleted,
                        onCheckedChange = { checked -> viewModel.update { it.copy(isCompleted = checked) } }
                    )
                    Column {
                        Text("Completed")
                        Text("Finished tasks can still appear in settings-enabled agenda views.")
                    }
                }
            }
            item {
                Button(
                    onClick = { viewModel.save(onSaved = onBack) },
                    enabled = state.title.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save todo")
                }
            }
        }
    }
}

@Composable
private fun OptionalDateTimeRow(
    title: String,
    value: String,
    onPick: () -> Unit,
    onClear: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title)
        Button(onClick = onPick, modifier = Modifier.fillMaxWidth()) {
            Text(value)
        }
        Button(onClick = onClear, modifier = Modifier.fillMaxWidth()) {
            Text("Clear")
        }
    }
}

private fun priorityLabel(priority: Int): String = when (priority) {
    2 -> "High"
    1 -> "Medium"
    else -> "Low"
}

private fun pickDateTime(context: Context, initial: LocalDateTime, onPicked: (LocalDateTime) -> Unit) {
    DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            TimePickerDialog(
                context,
                { _, hourOfDay, minute ->
                    val local = java.time.LocalDateTime.of(year, month + 1, dayOfMonth, hourOfDay, minute)
                    val instant = local.atZone(java.time.ZoneId.systemDefault()).toInstant()
                    onPicked(Instant.fromEpochMilliseconds(instant.toEpochMilli()).toLocalDateTime(DateTimeUtils.timeZone))
                },
                initial.hour,
                initial.minute,
                false
            ).show()
        },
        initial.year,
        initial.monthNumber - 1,
        initial.dayOfMonth
    ).show()
}
