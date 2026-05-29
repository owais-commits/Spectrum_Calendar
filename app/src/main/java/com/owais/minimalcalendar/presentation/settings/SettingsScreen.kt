package com.owais.minimalcalendar.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.owais.minimalcalendar.domain.model.SettingsState
import com.owais.minimalcalendar.domain.usecase.AppUseCases
import com.owais.minimalcalendar.presentation.ScreenHeader
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val appUseCases: AppUseCases
) : ViewModel() {
    val settings = appUseCases.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsState())

    fun setDailyReminders(value: Boolean) = viewModelScope.launch {
        appUseCases.setDailyRemindersEnabled(value)
    }

    fun setShowCompleted(value: Boolean) = viewModelScope.launch {
        appUseCases.setShowCompletedTodos(value)
    }

    fun setCompactWidget(value: Boolean) = viewModelScope.launch {
        appUseCases.setCompactWidget(value)
    }
}

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenHeader(
                title = "Settings",
                subtitle = "Offline by default, with a few gentle controls."
            )
        }
        item {
            SettingCard(
                title = "Daily reminders",
                subtitle = "Keep alarm scheduling active for events and todos.",
                checked = settings.dailyRemindersEnabled,
                onCheckedChange = viewModel::setDailyReminders
            )
        }
        item {
            SettingCard(
                title = "Show completed todos",
                subtitle = "Include finished tasks in the Today agenda.",
                checked = settings.showCompletedTodos,
                onCheckedChange = viewModel::setShowCompleted
            )
        }
        item {
            SettingCard(
                title = "Compact widget",
                subtitle = "Use tighter spacing in the home-screen widget.",
                checked = settings.compactWidget,
                onCheckedChange = viewModel::setCompactWidget
            )
        }
    }
}

@Composable
private fun SettingCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, color = MaterialTheme.colorScheme.secondary)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
