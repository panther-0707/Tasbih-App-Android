package com.tasbih.counter.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tasbih.counter.data.LCDTheme

@Composable
fun ControlButton(
    icon: ImageVector,
    label: String,
    theme: LCDTheme,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSmall: Boolean = false,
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
    
    val buttonSize = if (isSmall) 48.dp else 60.dp
    val innerSize = if (isSmall) 42.dp else 54.dp
    val iconSize = if (isSmall) 18.dp else 22.dp
    
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(buttonSize)
                .scale(scale)
                .clip(CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            // Shadow
            Box(
                modifier = Modifier
                    .size(buttonSize)
                    .offset(y = if (isPressed) 1.dp else 3.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.4f))
            )
            
            // Button base
            Box(
                modifier = Modifier
                    .size(buttonSize)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF3A3A3A),
                                Color(0xFF252525)
                            )
                        )
                    )
            )
            
            // Button top
            Box(
                modifier = Modifier
                    .size(innerSize)
                    .offset(y = if (isPressed) 0.dp else (-2).dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF454545),
                                Color(0xFF2E2E2E)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = effectiveAccentColor,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.6f).shaded()
        )
    }
}
