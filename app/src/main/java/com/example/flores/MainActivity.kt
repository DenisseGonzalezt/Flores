package com.example.flores

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.example.flores.data.ThemeAndLocaleManager
import com.example.flores.ui.navigation.AppNavigation
import com.example.flores.ui.theme.FloresTheme
import java.util.Locale
import com.example.flores.data.sync.SyncScheduler


class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Programa la sincronización cuando exista conexión a internet.
        SyncScheduler.scheduleSync(this)


        setContent {
            val isDarkMode by ThemeAndLocaleManager.isDarkMode.collectAsState()
            val languageCode by ThemeAndLocaleManager.currentLanguage.collectAsState()

            val locale = Locale(languageCode)
            Locale.setDefault(locale)

            val configuration = Configuration(LocalConfiguration.current).apply {
                setLocale(locale)
            }

            CompositionLocalProvider(
                LocalConfiguration provides configuration,
                LocalContext provides LocalContext.current.createConfigurationContext(configuration)
            ) {
                FloresTheme(darkTheme = isDarkMode) {
                    val windowSize = calculateWindowSizeClass(this)
                    AppNavigation(windowSize = windowSize.widthSizeClass)
                }
            }
        }
    }
}