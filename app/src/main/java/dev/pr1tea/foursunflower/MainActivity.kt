package dev.pr1tea.foursunflower

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import dev.pr1tea.foursunflower.data.AppPreferences
import dev.pr1tea.foursunflower.data.DocumentRepository
import dev.pr1tea.foursunflower.ui.AppRoot
import dev.pr1tea.foursunflower.ui.theme._4SunflowerTheme

class MainActivity : ComponentActivity() {

    private lateinit var preferences: AppPreferences
    private lateinit var documents: DocumentRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        preferences = AppPreferences(this)
        documents = DocumentRepository(this)

        setContent {
            var themeMode by rememberSaveable { mutableStateOf(preferences.themeMode()) }

            _4SunflowerTheme(themeMode = themeMode) {
                AppRoot(
                    documents = documents.documents(),
                    themeMode = themeMode,
                    onThemeModeChange = { mode ->
                        themeMode = mode
                        preferences.setThemeMode(mode)
                    },
                )
            }
        }
    }
}
