package com.tasbih.counter.ui.screens

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.tasbih.counter.R
import com.tasbih.counter.data.*
import com.tasbih.counter.ui.components.*
import kotlinx.coroutines.launch

@Composable
fun MainScreen(
    appSettings: AppSettings,
    tasbihCounter: TasbihCounter
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    // Collect state
    val count by tasbihCounter.count.collectAsState(initial = 0)
    val setsCompleted by tasbihCounter.setsCompleted.collectAsState(initial = 0)
    val todayCount by tasbihCounter.todayCount.collectAsState(initial = 0)
    val continueMode by tasbihCounter.continueMode.collectAsState(initial = false)
    
    val soundEnabled by appSettings.soundEnabled.collectAsState(initial = true)
    val vibrationEnabled by appSettings.vibrationEnabled.collectAsState(initial = true)
    val touchAnywhereEnabled by appSettings.touchAnywhereEnabled.collectAsState(initial = true)
    val selectedTheme by appSettings.selectedTheme.collectAsState(initial = LCDTheme.SEPIA)
    val goalCount by appSettings.goalCount.collectAsState(initial = 100)
    val selectedDhikr by appSettings.selectedDhikr.collectAsState(initial = DhikrPhrase.defaultPhrases[0])
    val showDhikrDisplay by appSettings.showDhikrDisplay.collectAsState(initial = true)
    val darkMode by appSettings.darkMode.collectAsState(initial = true)
    val shadeMode by appSettings.shadeMode.collectAsState(initial = false)
    
    // Shade multiplier - dims colors significantly when enabled
    val shadeFactor = if (shadeMode) 0.3f else 1f
    
    // Helper function to apply shade to a color
    fun Color.shaded(): Color = this.copy(
        red = this.red * shadeFactor,
        green = this.green * shadeFactor,
        blue = this.blue * shadeFactor
    )
    
    // Create shaded theme colors
    val effectiveAccentColor = selectedTheme.accentColor.shaded()
    
    // Theme colors based on dark/light mode
    val backgroundColor = if (darkMode) Color.Black else Color(0xFFF5F5F5)
    val textColor = (if (darkMode) Color.White else Color.Black).let { if (shadeMode) it.shaded() else it }
    
    // rememberSaveable: dialogs/sheets (and the pending "Goal reached" prompt) survive rotation
    var showGoalReached by rememberSaveable { mutableStateOf(false) }
    var showMenu by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showDhikrList by rememberSaveable { mutableStateOf(false) }
    var showThemes by rememberSaveable { mutableStateOf(false) }
    var showResetConfirmation by rememberSaveable { mutableStateOf(false) }
    
    fun vibrate(light: Boolean = true) {
        if (!vibrationEnabled) return
        try {
            val vibrator = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vibratorManager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (vibrator.hasVibrator()) {
                val effect = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    VibrationEffect.createPredefined(
                        if (light) VibrationEffect.EFFECT_TICK else VibrationEffect.EFFECT_HEAVY_CLICK
                    )
                } else {
                    VibrationEffect.createOneShot(
                        if (light) 10L else 100L,
                        if (light) 80 else VibrationEffect.DEFAULT_AMPLITUDE
                    )
                }
                vibrator.vibrate(effect)
            }
        } catch (e: Exception) {
            // Vibration not available or failed
        }
    }
    
    // Bundled click sound (res/raw/tap_click.wav). Unlike AudioManager.playSoundEffect it
    // keeps working when the phone's "touch sounds" setting is off, and it is loaded once
    // instead of on every tap.
    val soundPool = remember {
        SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
    }
    var clickSoundId by remember { mutableIntStateOf(0) }
    DisposableEffect(soundPool) {
        clickSoundId = soundPool.load(context, R.raw.tap_click, 1)
        onDispose { soundPool.release() }
    }

    fun playSound() {
        if (!soundEnabled || clickSoundId == 0) return
        soundPool.play(clickSoundId, 1f, 1f, 1, 0, 1f)
    }
    
    fun handleTap() {
        playSound()
        vibrate(light = true)
        scope.launch {
            val result = tasbihCounter.increment(goalCount)
            if (result.goalReached) {
                vibrate(light = false)
                showGoalReached = true
            }
        }
    }
    
    fun handleBack() {
        if (count > 0) {
            vibrate(light = true)
            scope.launch { tasbihCounter.decrement() }
        }
    }
    
    fun handleReset() {
        showResetConfirmation = true
    }
    
    fun confirmReset() {
        vibrate(light = false)
        scope.launch { tasbihCounter.reset() }
        showResetConfirmation = false
    }
    
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .then(
                if (touchAnywhereEnabled) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { handleTap() }
                    )
                } else Modifier
            )
            // Keep content out from under the status bar / gesture bar / cutouts.
            // (Applied after background + clickable, so those still cover the full screen.)
            .safeDrawingPadding()
    ) {
        // The column is at least as tall as the available space, so SpaceBetween spreads the
        // sections exactly like the old weighted spacers did, but it scrolls instead of
        // clipping when the screen is short (landscape, split-screen, large font size).
        val minContentHeight = maxHeight
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = minContentHeight),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { } // Consume click to prevent triggering touchAnywhere
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        Icons.Default.Menu,
                        contentDescription = "Menu",
                        tint = textColor
                    )
                }
                
                if (showDhikrDisplay) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = 24.dp)
                    ) {
                        Text(
                            text = selectedDhikr.transliteration,
                            color = effectiveAccentColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (selectedDhikr.arabic.isNotEmpty()) {
                            Text(
                                text = selectedDhikr.arabic,
                                color = textColor.copy(alpha = 0.8f),
                                fontSize = 16.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
                
                // Empty spacer to balance the menu button
                Spacer(modifier = Modifier.size(48.dp))
            }
            
            // LCD Counter
            LCDCounterView(
                count = count,
                goal = goalCount,
                setsCompleted = setsCompleted,
                theme = selectedTheme,
                continueMode = continueMode,
                shadeMode = shadeMode,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            
            // Control buttons
            Row(
                modifier = Modifier.padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(40.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ControlButton(
                    icon = Icons.Default.ArrowBack,
                    label = "Back",
                    theme = selectedTheme,
                    isSmall = true,
                    shadeMode = shadeMode,
                    onClick = { handleBack() }
                )
                
                TapButton(
                    theme = selectedTheme,
                    shadeMode = shadeMode,
                    onClick = { handleTap() }
                )
                
                ControlButton(
                    icon = Icons.Default.Refresh,
                    label = "Reset",
                    theme = selectedTheme,
                    isSmall = true,
                    shadeMode = shadeMode,
                    onClick = { handleReset() }
                )
            }
            
            // Bottom nav
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                BottomNavButton(
                    icon = Icons.Default.Notifications,
                    label = "Sound",
                    isActive = soundEnabled,
                    accentColor = selectedTheme.accentColor,
                    darkMode = darkMode,
                    shadeMode = shadeMode,
                    onClick = {
                        scope.launch { appSettings.setSoundEnabled(!soundEnabled) }
                    }
                )
                
                BottomNavButton(
                    icon = Icons.Default.Star,
                    label = "Vibrate",
                    isActive = vibrationEnabled,
                    accentColor = selectedTheme.accentColor,
                    darkMode = darkMode,
                    shadeMode = shadeMode,
                    onClick = {
                        scope.launch { appSettings.setVibrationEnabled(!vibrationEnabled) }
                    }
                )
                
                BottomNavButton(
                    icon = Icons.Default.List,
                    label = "Dhikr",
                    isActive = false,
                    accentColor = selectedTheme.accentColor,
                    darkMode = darkMode,
                    shadeMode = shadeMode,
                    onClick = { showDhikrList = true }
                )
                
                BottomNavButton(
                    icon = Icons.Default.Create,
                    label = "Theme",
                    isActive = false,
                    accentColor = selectedTheme.accentColor,
                    darkMode = darkMode,
                    shadeMode = shadeMode,
                    onClick = { showThemes = true }
                )
                
                BottomNavButton(
                    icon = Icons.Default.Settings,
                    label = "Settings",
                    isActive = false,
                    accentColor = selectedTheme.accentColor,
                    darkMode = darkMode,
                    shadeMode = shadeMode,
                    onClick = { showSettings = true }
                )
            }
        }
        
        // Goal reached dialog
        if (showGoalReached) {
            GoalReachedDialog(
                goal = goalCount,
                theme = selectedTheme,
                onContinue = {
                    scope.launch { tasbihCounter.continueAfterGoal() }
                    showGoalReached = false
                },
                onReset = {
                    scope.launch { tasbihCounter.resetAfterGoal() }
                    showGoalReached = false
                }
            )
        }
        
        // Menu bottom sheet
        if (showMenu) {
            MenuBottomSheet(
                selectedDhikr = selectedDhikr,
                count = count,
                setsCompleted = setsCompleted,
                todayCount = todayCount,
                theme = selectedTheme,
                onDismiss = { showMenu = false },
                onChangeDhikr = { 
                    showMenu = false
                    showDhikrList = true 
                },
                onShowSettings = {
                    showMenu = false
                    showSettings = true
                },
                onShowThemes = {
                    showMenu = false
                    showThemes = true
                },
                onResetSession = {
                    scope.launch { tasbihCounter.resetSession() }
                    showMenu = false
                }
            )
        }
        
        // Settings screen
        if (showSettings) {
            SettingsScreen(
                appSettings = appSettings,
                tasbihCounter = tasbihCounter,
                onDismiss = { showSettings = false },
                onThemeClick = {
                    showSettings = false
                    showThemes = true
                }
            )
        }
        
        // Dhikr list screen
        if (showDhikrList) {
            DhikrListScreen(
                appSettings = appSettings,
                onDismiss = { showDhikrList = false }
            )
        }
        
        // Theme screen
        if (showThemes) {
            ThemeScreen(
                appSettings = appSettings,
                onDismiss = { showThemes = false }
            )
        }
        
        // Reset confirmation dialog
        if (showResetConfirmation) {
            ResetConfirmationDialog(
                theme = selectedTheme,
                onConfirm = { confirmReset() },
                onDismiss = { showResetConfirmation = false }
            )
        }
    }
}

@Composable
fun BottomNavButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isActive: Boolean,
    accentColor: Color,
    darkMode: Boolean = true,
    shadeMode: Boolean = false,
    onClick: () -> Unit
) {
    // Shade factor dims colors when shade mode is enabled
    val shadeFactor = if (shadeMode) 0.3f else 1f
    fun Color.shaded(): Color = this.copy(
        red = this.red * shadeFactor,
        green = this.green * shadeFactor,
        blue = this.blue * shadeFactor
    )
    
    val effectiveAccentColor = accentColor.shaded()
    val inactiveColor = (if (darkMode) Color.White.copy(alpha = 0.6f) else Color.Black.copy(alpha = 0.6f)).shaded()
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isActive) effectiveAccentColor else inactiveColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            color = if (isActive) effectiveAccentColor else inactiveColor
        )
    }
}

@Composable
fun GoalReachedDialog(
    goal: Int,
    theme: LCDTheme,
    onContinue: () -> Unit,
    onReset: () -> Unit
) {
    Dialog(onDismissRequest = { }) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF1E1E1E))
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = "Goal Reached",
                tint = theme.accentColor,
                modifier = Modifier.size(80.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Goal Reached!",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "$goal completed",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 16.sp
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onReset,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF3A3A3A)
                    ),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Text("Reset", color = Color.White)
                }
                
                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = theme.accentColor
                    ),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Text("Continue", color = Color.Black)
                }
            }
        }
    }
}

@Composable
fun ResetConfirmationDialog(
    @Suppress("UNUSED_PARAMETER") theme: LCDTheme,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF1E1E1E))
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.Warning,
                contentDescription = "Warning",
                tint = Color(0xFFFF9800),
                modifier = Modifier.size(60.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Reset Counter?",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Are you sure you want to reset the counter? This action cannot be undone.",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF3A3A3A)
                    ),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Text("No", color = Color.White)
                }
                
                Button(
                    onClick = onConfirm,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF4444)
                    ),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Text("Yes", color = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuBottomSheet(
    selectedDhikr: DhikrPhrase,
    count: Int,
    setsCompleted: Int,
    todayCount: Int,
    theme: LCDTheme,
    onDismiss: () -> Unit,
    onChangeDhikr: () -> Unit,
    onShowSettings: () -> Unit,
    onShowThemes: () -> Unit,
    onResetSession: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF121212)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Current dhikr info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1E1E1E))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (selectedDhikr.arabic.isNotEmpty()) {
                    Text(
                        text = selectedDhikr.arabic,
                        color = Color.White,
                        fontSize = 24.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Text(
                    text = selectedDhikr.transliteration,
                    color = theme.accentColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (selectedDhikr.translation.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = selectedDhikr.translation,
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$count",
                        color = theme.accentColor,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Count",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 12.sp
                    )
                }
                
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$setsCompleted",
                        color = theme.accentColor,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Sets",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 12.sp
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$todayCount",
                        color = theme.accentColor,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Today",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 12.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Menu items
            MenuButton(icon = Icons.Default.List, title = "Change Dhikr", onClick = onChangeDhikr)
            MenuButton(icon = Icons.Default.Create, title = "Themes", onClick = onShowThemes)
            MenuButton(icon = Icons.Default.Settings, title = "Settings", onClick = onShowSettings)
            
            Spacer(modifier = Modifier.height(8.dp))
            
            MenuButton(
                icon = Icons.Default.Refresh,
                title = "Reset Session",
                isDestructive = true,
                onClick = onResetSession
            )
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun MenuButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (isDestructive) Color(0xFFFF4444) else Color.White.copy(alpha = 0.7f)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            color = if (isDestructive) Color(0xFFFF4444) else Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
