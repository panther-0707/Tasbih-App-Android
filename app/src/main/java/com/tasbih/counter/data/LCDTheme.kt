package com.tasbih.counter.data

import androidx.compose.ui.graphics.Color

enum class LCDTheme(
    val displayName: String,
    val backgroundColor: Color,
    val textColor: Color,
    val accentColor: Color
) {
    GREEN("Green", Color(0xFF00FF00), Color(0xFF004400), Color(0xFF00DD00)),
    DARK_GREEN("Dark Green", Color(0xFF004400), Color(0xFF33FF33), Color(0xFF00DD00)),
    BLUE("Blue", Color(0xFF00AAFF), Color(0xFF003366), Color(0xFF00AAFF)),
    DARK_BLUE("Dark Blue", Color(0xFF001144), Color(0xFF66B3FF), Color(0xFF66B3FF)),
    RED("Red", Color(0xFFFF4444), Color(0xFF660000), Color(0xFFFF4444)),
    DARK_RED("Dark Red", Color(0xFF440000), Color(0xFFFF8888), Color(0xFFFF8888)),
    SEPIA("Sepia", Color(0xFFD4A574), Color(0xFF4A3520), Color(0xFFD4A574))
}
