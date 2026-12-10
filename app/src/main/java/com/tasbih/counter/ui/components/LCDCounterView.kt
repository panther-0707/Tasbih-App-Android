package com.tasbih.counter.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import java.util.Locale
import com.tasbih.counter.data.LCDTheme

@Composable
fun LCDCounterView(
    count: Int,
    goal: Int,
    setsCompleted: Int,
    theme: LCDTheme,
    continueMode: Boolean,
    shadeMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val formattedCount = when {
        // Locale.US: always Western digits, matching the "$count / $goal" text below
        // (the default locale would print Arabic-Indic digits on Arabic phones).
        count >= 100000 -> String.format(Locale.US, "%06d", count.coerceAtMost(999999))
        count >= 10000 -> String.format(Locale.US, "%05d", count)
        else -> String.format(Locale.US, "%04d", count)
    }
    
    val progress = (count.toFloat() / goal.coerceAtLeast(1)).coerceIn(0f, 1f)
    
    // Shade factor dims colors when shade mode is enabled
    val shadeFactor = if (shadeMode) 0.3f else 1f
    fun Color.shaded(): Color = this.copy(
        red = this.red * shadeFactor,
        green = this.green * shadeFactor,
        blue = this.blue * shadeFactor
    )
    
    val effectiveBackgroundColor = theme.backgroundColor.shaded()
    val effectiveTextColor = theme.textColor.shaded()
    val effectiveAccentColor = theme.accentColor.shaded()
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = "Count $count of goal $goal, $setsCompleted sets completed"
            }
            .clip(RoundedCornerShape(16.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "GOAL: $goal",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = effectiveTextColor.copy(alpha = 0.7f)
            )
            Text(
                text = "SETS: $setsCompleted",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = effectiveTextColor.copy(alpha = 0.7f)
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Main LCD display
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(effectiveBackgroundColor),
            contentAlignment = Alignment.Center
        ) {
            // Active count
            Text(
                text = formattedCount,
                fontFamily = FontFamily.Monospace,
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold,
                color = effectiveTextColor
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(effectiveTextColor.copy(alpha = 0.2f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(effectiveAccentColor)
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Count/Goal text
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "$count / $goal",
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = effectiveTextColor.copy(alpha = 0.7f)
            )
            
            if (continueMode) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "(continuing)",
                    fontSize = 12.sp,
                    color = effectiveAccentColor.copy(alpha = 0.7f)
                )
            }
        }
    }
}
