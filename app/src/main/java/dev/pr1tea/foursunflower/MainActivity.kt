package dev.pr1tea.foursunflower

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import dev.pr1tea.foursunflower.data.AppGraph
import dev.pr1tea.foursunflower.data.AppPreferences
import dev.pr1tea.foursunflower.data.IncomingDocument
import dev.pr1tea.foursunflower.data.IntentDocumentReader
import dev.pr1tea.foursunflower.ui.AppRoot
import dev.pr1tea.foursunflower.ui.theme.FourSunflowerTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var preferences: AppPreferences
    private lateinit var intentReader: IntentDocumentReader
    private lateinit var graph: AppGraph

    private var incomingDocument by mutableStateOf<IncomingDocument?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        preferences = AppPreferences(this)
        intentReader = IntentDocumentReader(this)
        graph = AppGraph.get(this)

        lifecycleScope.launch(Dispatchers.IO) {
            graph.initialize()
        }

        handleIncomingIntent(intent)

        setContent {
            var themeMode by rememberSaveable { mutableStateOf(preferences.themeMode()) }

            FourSunflowerTheme(themeMode = themeMode) {
                AppRoot(
                    documentRepository = graph.documentRepository,
                    contentUriImporter = graph.contentUriImporter,
                    themeMode = themeMode,
                    incomingDocument = incomingDocument,
                    onIncomingDocumentClosed = {
                        incomingDocument = null
                        // 清掉來源 Intent，避免旋轉螢幕後又重開同一份文件
                        setIntent(Intent(Intent.ACTION_MAIN))
                    },
                    onThemeModeChange = { mode ->
                        themeMode = mode
                        preferences.setThemeMode(mode)
                    },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        val document = intentReader.read(intent)
        incomingDocument = document

        val isExternalRequest =
            intent.action == Intent.ACTION_VIEW || intent.action == Intent.ACTION_SEND
        if (document == null && isExternalRequest) {
            Toast.makeText(this, R.string.open_failed, Toast.LENGTH_SHORT).show()
        }
    }
}
