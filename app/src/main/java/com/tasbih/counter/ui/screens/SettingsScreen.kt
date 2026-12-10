package com.tasbih.counter.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tasbih.counter.data.AppSettings
import com.tasbih.counter.data.LCDTheme
import com.tasbih.counter.data.TasbihCounter
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    appSettings: AppSettings,
    tasbihCounter: TasbihCounter,
    onDismiss: () -> Unit,
    onThemeClick: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    
    val soundEnabled by appSettings.soundEnabled.collectAsState(initial = true)
    val vibrationEnabled by appSettings.vibrationEnabled.collectAsState(initial = true)
    val touchAnywhereEnabled by appSettings.touchAnywhereEnabled.collectAsState(initial = true)
    val showDhikrDisplay by appSettings.showDhikrDisplay.collectAsState(initial = true)
    val darkMode by appSettings.darkMode.collectAsState(initial = true)
    val shadeMode by appSettings.shadeMode.collectAsState(initial = false)
    val goalCount by appSettings.goalCount.collectAsState(initial = 100)
    val selectedTheme by appSettings.selectedTheme.collectAsState(initial = LCDTheme.SEPIA)
    
    var customGoal by remember { mutableStateOf("") }
    var showResetAlert by remember { mutableStateOf(false) }
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.Black
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Settings",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 24.dp)
            )
            
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                // Goal Settings
                item {
                    SettingsSection(title = "Goal Settings") {
                        Column {
                            Text(
                                text = "Quick Presets",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 14.sp,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                            
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(3),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.height(120.dp)
                            ) {
                                items(AppSettings.goalPresets) { preset ->
                                    GoalPresetButton(
                                        value = preset,
                                        isSelected = goalCount == preset,
                                        accentColor = selectedTheme.accentColor,
                                        onClick = {
                                            scope.launch { appSettings.setGoalCount(preset) }
                                        }
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text("Custom:", color = Color.White.copy(alpha = 0.6f))
                                
                                OutlinedTextField(
                                    value = customGoal,
                                    onValueChange = { customGoal = it.filter { c -> c.isDigit() } },
                                    placeholder = { Text("Enter goal") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.width(140.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    ),
                                    singleLine = true
                                )
                                
                                TextButton(
                                    onClick = {
                                        customGoal.toIntOrNull()?.let { value ->
                                            if (value > 0 && value <= 999999) {
                                                scope.launch { appSettings.setGoalCount(value) }
                                                customGoal = ""
                                            }
                                        }
                                    },
                                    enabled = customGoal.toIntOrNull()?.let { it in 1..999999 } == true
                                ) {
                                    Text("Set", color = selectedTheme.accentColor)
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Current Goal:", color = Color.White.copy(alpha = 0.6f))
                                Text(
                                    text = "$goalCount",
                                    color = selectedTheme.accentColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            }
                        }
                    }
                }
                
                // Interaction
                item {
                    SettingsSection(title = "Interaction") {
                        Column {
                            SettingsToggle(
                                title = "Touch Anywhere to Count",
                                subtitle = "Tap anywhere on home screen to increment",
                                isOn = touchAnywhereEnabled,
                                accentColor = selectedTheme.accentColor,
                                onToggle = { scope.launch { appSettings.setTouchAnywhereEnabled(it) } }
                            )
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            SettingsToggle(
                                title = "Show Dhikr Display",
                                subtitle = "Show the current dhikr at the top of the screen",
                                isOn = showDhikrDisplay,
                                accentColor = selectedTheme.accentColor,
                                onToggle = { scope.launch { appSettings.setShowDhikrDisplay(it) } }
                            )
                        }
                    }
                }
                
                // Appearance
                item {
                    SettingsSection(title = "Appearance") {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            SettingsToggle(
                                title = "Dark Mode",
                                subtitle = "Use dark theme for the app",
                                isOn = darkMode,
                                accentColor = selectedTheme.accentColor,
                                onToggle = { scope.launch { appSettings.setDarkMode(it) } }
                            )
                            
                            SettingsToggle(
                                title = "Shade Mode",
                                subtitle = "Dim colours",
                                isOn = shadeMode,
                                accentColor = selectedTheme.accentColor,
                                onToggle = { scope.launch { appSettings.setShadeMode(it) } }
                            )
                            
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onThemeClick() }
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "LCD Theme",
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "Change the LCD display accent colors",
                                        color = Color.White.copy(alpha = 0.5f),
                                        fontSize = 12.sp
                                    )
                                }
                                Icon(
                                    Icons.Default.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }
                
                // Feedback
                item {
                    SettingsSection(title = "Feedback") {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            SettingsToggle(
                                title = "Sound Effects",
                                subtitle = "Play sounds on tap and goal completion",
                                isOn = soundEnabled,
                                accentColor = selectedTheme.accentColor,
                                onToggle = { scope.launch { appSettings.setSoundEnabled(it) } }
                            )
                            
                            SettingsToggle(
                                title = "Vibration",
                                subtitle = "Vibrate on tap and goal completion",
                                isOn = vibrationEnabled,
                                accentColor = selectedTheme.accentColor,
                                onToggle = { scope.launch { appSettings.setVibrationEnabled(it) } }
                            )
                        }
                    }
                }
                
                // Data
                item {
                    SettingsSection(title = "Data") {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = { scope.launch { tasbihCounter.resetSession() } },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFFF9800).copy(alpha = 0.15f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = Color(0xFFFF9800))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Reset Current Session", color = Color(0xFFFF9800))
                            }
                            
                            Button(
                                onClick = { showResetAlert = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFFF4444).copy(alpha = 0.15f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFFF4444))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Reset All Settings", color = Color(0xFFFF4444))
                            }
                        }
                    }
                }
                
                item { Spacer(modifier = Modifier.height(32.dp)) }
            }
        }
    }
    
    if (showResetAlert) {
        AlertDialog(
            onDismissRequest = { showResetAlert = false },
            title = { Text("Reset All Settings?") },
            text = { Text("This will reset all settings to defaults and clear your current session.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        appSettings.resetToDefaults()
                        tasbihCounter.resetSession()
                    }
                    showResetAlert = false
                }) {
                    Text("Reset", color = Color(0xFFFF4444))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetAlert = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column {
        Text(
            text = title,
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1A1A1A))
                .padding(16.dp)
        ) {
            content()
        }
    }
}

@Composable
fun GoalPresetButton(
    value: Int,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) accentColor else Color(0xFF2A2A2A))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$value",
            color = if (isSelected) Color.Black else Color.White,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun SettingsToggle(
    title: String,
    subtitle: String,
    isOn: Boolean,
    accentColor: Color,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 12.sp
            )
        }
        
        Switch(
            checked = isOn,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accentColor
            )
        )
    }
}
