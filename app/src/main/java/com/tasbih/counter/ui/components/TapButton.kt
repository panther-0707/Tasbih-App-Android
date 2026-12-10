package com.tasbih.counter.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tasbih.counter.data.LCDTheme

@Composable
fun TapButton(
    theme: LCDTheme,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shadeMode: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.95f else 1f, label = "scale")
    
    // Shade factor dims colors when shade mode is enabled
    val shadeFactor = if (shadeMode) 0.3f else 1f
    fun Color.shaded(): Color = this.copy(
        red = this.red * shadeFactor,
        green = this.green * shadeFactor,
        blue = this.blue * shadeFactor
    )
    
    val effectiveAccentColor = theme.accentColor.shaded()
    
    Box(
        modifier = modifier
            .size(140.dp)
            .scale(scale)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        // Shadow layer
        Box(
            modifier = Modifier
                .size(140.dp)
                .offset(y = if (isPressed) 2.dp else 6.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.5f))
        )
        
        // Main button body
        Box(
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF4A4A4A),
                            Color(0xFF2A2A2A)
                        )
                    )
                )
        )
        
        // Button top
        Box(
            modifier = Modifier
                .size(125.dp)
                .offset(y = if (isPressed) 0.dp else (-4).dp)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF5A5A5A),
                            Color(0xFF3A3A3A)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            // Inner highlight
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.1f),
                                Color.Transparent
                            )
                        )
                    )
            )
            
            // Indicator dot
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .offset(y = (-30).dp)
                    .clip(CircleShape)
                    .background(effectiveAccentColor)
            )
            
            Text(
                text = "TAP",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = effectiveAccentColor,
                modifier = Modifier.offset(y = 10.dp)
            )
        }
    }
}
