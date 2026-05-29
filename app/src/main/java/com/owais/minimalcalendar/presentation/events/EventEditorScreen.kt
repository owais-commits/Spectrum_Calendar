package com.owais.minimalcalendar.presentation.events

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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.owais.minimalcalendar.domain.model.Event
import com.owais.minimalcalendar.domain.model.RecurrenceRule
import com.owais.minimalcalendar.domain.model.Space
import com.owais.minimalcalendar.domain.usecase.AppUseCases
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

data class EventEditorUiState(
    val id: Long = 0,
    val title: String = "",
    val notes: String = "",
    val spaceId: Long? = null,
    val spaces: List<Space> = emptyList(),
    val startAt: LocalDateTime = DateTimeUtils.now(),
    val endAt: LocalDateTime = DateTimeUtils.addHours(DateTimeUtils.now(), 1),
    val allDay: Boolean = false,
    val reminderMinutesBefore: Int? = 10,
    val recurrenceRule: RecurrenceRule = RecurrenceRule.NONE
)

@HiltViewModel
class EventEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val appUseCases: AppUseCases,
    private val reminderScheduler: ReminderScheduler,
    @ApplicationContext private val context: Context
) : ViewModel() {
    private val eventId = savedStateHandle.get<String?>("eventId")?.toLongOrNull()
    private val _uiState = MutableStateFlow(EventEditorUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val spaces = appUseCases.getSpaces()
            val event = eventId?.let { appUseCases.getEvent(it) }
            _uiState.value = if (event == null) {
                _uiState.value.copy(spaces = spaces)
            } else {
                EventEditorUiState(
                    id = event.id,
                    title = event.title,
                    notes = event.notes,
                    spaceId = event.spaceId,
                    spaces = spaces,
                    startAt = event.startAt,
                    endAt = event.endAt,
                    allDay = event.allDay,
                    reminderMinutesBefore = event.reminderMinutesBefore,
                    recurrenceRule = event.recurrenceRule
                )
            }
        }
    }

    fun update(transform: (EventEditorUiState) -> EventEditorUiState) {
        _uiState.value = transform(_uiState.value)
    }

    fun save(onSaved: () -> Unit) {
        viewModelScope.launch {
            val current = _uiState.value
            val now = DateTimeUtils.now()
            val existingCreatedAt = current.id.takeIf { it != 0L }?.let { appUseCases.getEvent(it)?.createdAt }
            val draft = Event(
                id = current.id,
                title = current.title.trim(),
                notes = current.notes.trim(),
                spaceId = current.spaceId,
                startAt = current.startAt,
                endAt = current.endAt,
                allDay = current.allDay,
                reminderMinutesBefore = current.reminderMinutesBefore,
                recurrenceRule = current.recurrenceRule,
                createdAt = existingCreatedAt ?: now,
                updatedAt = now
            )
            val savedId = appUseCases.saveEvent(draft)
            reminderScheduler.syncAll(events = listOf(draft.copy(id = if (draft.id == 0L) savedId else draft.id)), todos = emptyList())
            WidgetUpdater.updateAll(context)
            onSaved()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventEditorScreen(
    viewModel: EventEditorViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (state.id == 0L) "Add event" else "Edit event") },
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
                SpaceDropdown(
                    spaces = state.spaces,
                    selectedSpaceId = state.spaceId,
                    onSelected = { id -> viewModel.update { it.copy(spaceId = id) } }
                )
            }
            item {
                DateTimeRow(
                    title = "Starts",
                    value = "${Formatters.shortDate(state.startAt.date)} at ${Formatters.time(state.startAt)}",
                    onPick = {
                        pickDateTime(context, state.startAt) { dateTime ->
                            viewModel.update { current ->
                                current.copy(
                                    startAt = dateTime,
                                    endAt = if (current.endAt < dateTime) DateTimeUtils.addHours(dateTime, 1) else current.endAt
                                )
                            }
                        }
                    }
                )
            }
            item {
                DateTimeRow(
                    title = "Ends",
                    value = "${Formatters.shortDate(state.endAt.date)} at ${Formatters.time(state.endAt)}",
                    onPick = {
                        pickDateTime(context, state.endAt) { dateTime ->
                            viewModel.update { it.copy(endAt = dateTime) }
                        }
                    }
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Checkbox(
                        checked = state.allDay,
                        onCheckedChange = { checked -> viewModel.update { it.copy(allDay = checked) } }
                    )
                    Column {
                        Text("All-day event")
                        Text("Hide time emphasis in agenda views.")
                    }
                }
            }
            item {
                SimpleDropdown(
                    label = "Reminder",
                    currentLabel = reminderLabel(state.reminderMinutesBefore),
                    options = listOf(null, 10, 30, 60),
                    optionLabel = ::reminderLabel,
                    onSelected = { minutes -> viewModel.update { it.copy(reminderMinutesBefore = minutes) } }
                )
            }
            item {
                SimpleDropdown(
                    label = "Repeats",
                    currentLabel = state.recurrenceRule.name.lowercase().replaceFirstChar(Char::titlecase),
                    options = RecurrenceRule.entries,
                    optionLabel = { it.name.lowercase().replaceFirstChar(Char::titlecase) },
                    onSelected = { recurrence -> viewModel.update { it.copy(recurrenceRule = recurrence) } }
                )
            }
            item {
                Button(
                    onClick = { viewModel.save(onSaved = onBack) },
                    enabled = state.title.isNotBlank() && state.endAt >= state.startAt,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save event")
                }
            }
        }
    }
}

@Composable
private fun DateTimeRow(title: String, value: String, onPick: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title)
        Button(onClick = onPick, modifier = Modifier.fillMaxWidth()) {
            Text(value)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SpaceDropdown(
    spaces: List<Space>,
    selectedSpaceId: Long?,
    onSelected: (Long?) -> Unit
) {
    val selectedLabel = spaces.firstOrNull { it.id == selectedSpaceId }?.name ?: "None"
    SimpleDropdown(
        label = "Space",
        currentLabel = selectedLabel,
        options = listOf(null) + spaces.map { it.id },
        optionLabel = { id -> spaces.firstOrNull { it.id == id }?.name ?: "None" },
        onSelected = onSelected
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SimpleDropdown(
    label: String,
    currentLabel: String,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelected: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = currentLabel,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = {
                        expanded = false
                        onSelected(option)
                    }
                )
            }
        }
    }
}

private fun reminderLabel(minutes: Int?): String = when (minutes) {
    null -> "None"
    10 -> "10 minutes before"
    30 -> "30 minutes before"
    60 -> "1 hour before"
    else -> "$minutes minutes before"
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
