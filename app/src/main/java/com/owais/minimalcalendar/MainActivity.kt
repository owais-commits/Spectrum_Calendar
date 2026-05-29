package com.owais.minimalcalendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import com.owais.minimalcalendar.presentation.navigation.MinimalCalendarApp
import com.owais.minimalcalendar.presentation.theme.MinimalCalendarTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            MinimalCalendarTheme {
                MinimalCalendarApp()
            }
        }
    }
}
