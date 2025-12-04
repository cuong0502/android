package com.example.dictionaryapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.dictionaryapp.data.ThemePreferenceManager
import com.example.dictionaryapp.ui.theme.DictionaryAppTheme
import com.example.dictionaryapp.ui.theme.DictionaryScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val context = applicationContext
            val themePrefManager = remember { ThemePreferenceManager(context) }
            val scope = rememberCoroutineScope()

            //Theo dõi trạng thái dark mode từ DataStore
            val isDarkMode by themePrefManager.isDarkMode.collectAsState(initial = false)

            DictionaryAppTheme(darkTheme = isDarkMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    DictionaryScreen(
                        isDarkTheme = isDarkMode,
                        onToggleTheme = {
                            scope.launch {
                                themePrefManager.setDarkMode(!isDarkMode)
                            }
                        }
                    )
                }
            }
        }
    }
}
