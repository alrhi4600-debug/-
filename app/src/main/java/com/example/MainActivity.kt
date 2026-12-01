package com.example

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.SchoolDatabase
import com.example.data.SchoolRepository
import com.example.ui.JaafarSchoolApp
import com.example.ui.SchoolViewModel
import com.example.ui.theme.JaafarSchoolTheme
import java.util.Locale

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        val arabicLocale = Locale("ar")
        Locale.setDefault(arabicLocale)
        val config = Configuration(newBase.resources.configuration).apply {
            setLocale(arabicLocale)
            setLayoutDirection(arabicLocale)
        }
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.layoutDirection = View.LAYOUT_DIRECTION_RTL
        enableEdgeToEdge()

        val database = SchoolDatabase.getInstance(applicationContext)
        val repository = SchoolRepository(database.schoolDao(), applicationContext)

        setContent {
            val viewModel: SchoolViewModel = viewModel(
                factory = SchoolViewModel.Factory(repository)
            )
            val systemDark = isSystemInDarkTheme()
            var isDarkTheme by rememberSaveable { mutableStateOf(systemDark) }
            var useEagleEmblem by rememberSaveable { mutableStateOf(true) }

            JaafarSchoolTheme(darkTheme = isDarkTheme) {
                JaafarSchoolApp(
                    viewModel = viewModel,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = { isDarkTheme = !isDarkTheme },
                    useEagleEmblem = useEagleEmblem,
                    onToggleEmblem = { useEagleEmblem = !useEagleEmblem }
                )
            }
        }
    }
}
