package com.tasbih.counter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.tasbih.counter.data.AppSettings
import com.tasbih.counter.data.TasbihCounter
import com.tasbih.counter.ui.screens.MainScreen
import com.tasbih.counter.ui.theme.TasbihCounterTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appSettings = AppSettings(applicationContext)
        val tasbihCounter = TasbihCounter(applicationContext)

        setContent {
            val darkMode by appSettings.darkMode.collectAsState(initial = true)

            // The app has its own light/dark switch (independent of the phone's theme),
            // so the status/navigation bar icons must follow it, otherwise they are
            // invisible (e.g. white icons on the light background).
            DisposableEffect(darkMode) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { darkMode },
                    navigationBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { darkMode }
                )
                onDispose { }
            }

            TasbihCounterTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Black
                ) {
                    MainScreen(
                        appSettings = appSettings,
                        tasbihCounter = tasbihCounter
                    )
                }
            }
        }
    }
}
