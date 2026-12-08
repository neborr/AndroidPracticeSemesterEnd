package ru.urfu.android.practice_semester_end

import android.os.Bundle

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import ru.urfu.android.practice_semester_end.presentation.MainScreen
import ru.urfu.android.practice_semester_end.ui.theme.PracticeSemesterEndTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val preferences = getSharedPreferences(
            "app_settings",
            MODE_PRIVATE
        )

        setContent {

            var isDarkTheme by remember {
                mutableStateOf(
                    preferences.getBoolean("dark_theme", false)
                )
            }

            PracticeSemesterEndTheme(
                darkTheme = isDarkTheme
            ) {

                MainScreen(
                    isDarkTheme = isDarkTheme,

                    onThemeChange = { dark ->

                        isDarkTheme = dark

                        preferences.edit()
                            .putBoolean("dark_theme", dark)
                            .apply()
                    }
                )
            }
        }
    }
}