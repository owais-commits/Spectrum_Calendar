package com.owais.minimalcalendar.presentation.spaces

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.owais.minimalcalendar.domain.model.Space
import com.owais.minimalcalendar.domain.usecase.AppUseCases
import com.owais.minimalcalendar.presentation.ScreenHeader
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class SpacesViewModel @Inject constructor(
    appUseCases: AppUseCases
) : ViewModel() {
    val spaces = appUseCases.observeSpaces()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

@Composable
fun SpacesScreen(
    viewModel: SpacesViewModel = hiltViewModel(),
    onSpaceClick: (Long) -> Unit
) {
    val spaces by viewModel.spaces.collectAsStateWithLifecycle()
    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenHeader(
                title = "Spaces",
                subtitle = "Separate work, life, and creative threads with calm boundaries."
            )
        }
        items(spaces) { space ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSpaceClick(space.id) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row {
                        Text(space.name, style = MaterialTheme.typography.titleLarge)
                    }
                    Text(space.description, color = MaterialTheme.colorScheme.secondary)
                    Text(
                        if (space.isDefault) "Default space" else "Custom space",
                        color = Color(android.graphics.Color.parseColor(space.colorHex))
                    )
                }
            }
        }
    }
}
