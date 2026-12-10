package com.tasbih.counter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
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
