package com.example.itinera

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.itinera.presentation.viewmodel.ThemeViewModel
import com.example.itinera.navigation.AppNavigation
import com.example.itinera.ui.theme.ItineraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val themeViewModel: ThemeViewModel = viewModel()
            val destinationTheme by themeViewModel.destinationTheme.collectAsState()
            val darkOverride by themeViewModel.isDarkThemeOverride.collectAsState()
            val isSystemDark = androidx.compose.foundation.isSystemInDarkTheme()

            ItineraTheme(
                destinationTheme = destinationTheme,
                darkTheme = darkOverride ?: isSystemDark
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(themeViewModel = themeViewModel)
                }
            }
        }
    }
}
