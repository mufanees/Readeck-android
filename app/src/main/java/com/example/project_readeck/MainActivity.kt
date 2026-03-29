package com.example.project_readeck

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.project_readeck.data.datastore.UserPreferencesRepository
import com.example.project_readeck.ui.theme.ProjectReadeckTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var prefsRepo: UserPreferencesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appTheme by prefsRepo.userPreferencesFlow
                .map { it.appTheme }
                .collectAsState(initial = "system")

            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (appTheme) {
                "light" -> false
                "dark"  -> true
                else    -> systemDark
            }

            ProjectReadeckTheme(darkTheme = darkTheme, dynamicColor = false) {
                ReadeckApp()
            }
        }
    }
}
