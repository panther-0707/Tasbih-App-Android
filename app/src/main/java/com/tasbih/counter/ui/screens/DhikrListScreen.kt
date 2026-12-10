package com.tasbih.counter.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tasbih.counter.data.AppSettings
import com.tasbih.counter.data.DhikrPhrase
import com.tasbih.counter.data.LCDTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DhikrListScreen(
    appSettings: AppSettings,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    
    val selectedDhikr by appSettings.selectedDhikr.collectAsState(initial = DhikrPhrase.defaultPhrases[0])
    val customDhikrs by appSettings.customDhikrs.collectAsState(initial = emptyList())
    val selectedTheme by appSettings.selectedTheme.collectAsState(initial = LCDTheme.SEPIA)
    
    var showAddDialog by remember { mutableStateOf(false) }
    var editingDhikr by remember { mutableStateOf<DhikrPhrase?>(null) }
    var deleteConfirmDhikr by remember { mutableStateOf<DhikrPhrase?>(null) }
    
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
                text = "Select Dhikr",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            // Add custom button
            OutlinedButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = selectedTheme.accentColor
                ),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    brush = androidx.compose.ui.graphics.SolidColor(selectedTheme.accentColor)
                )
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Custom Dhikr")
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                // Custom dhikrs
                if (customDhikrs.isNotEmpty()) {
                    item {
                        Text(
                            text = "Custom Dhikr",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    
                    items(customDhikrs) { dhikr ->
                        DhikrCard(
                            dhikr = dhikr,
                            isSelected = selectedDhikr.id == dhikr.id,
                            theme = selectedTheme,
                            isCustom = true,
                            onSelect = {
                                scope.launch {
                                    appSettings.setSelectedDhikr(dhikr)
                                    appSettings.setGoalCount(dhikr.defaultCount)
                                }
                                onDismiss()
                            },
                            onEdit = { editingDhikr = dhikr },
                            onDelete = { deleteConfirmDhikr = dhikr }
                        )
                    }
                }
                
                // Preset dhikrs
                item {
                    Text(
                        text = "Preset Dhikr",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = if (customDhikrs.isNotEmpty()) 8.dp else 0.dp)
                    )
                }
                
                items(DhikrPhrase.defaultPhrases) { dhikr ->
                    DhikrCard(
                        dhikr = dhikr,
                        isSelected = selectedDhikr.id == dhikr.id,
                        theme = selectedTheme,
                        isCustom = false,
                        onSelect = {
                            scope.launch {
                                appSettings.setSelectedDhikr(dhikr)
                                appSettings.setGoalCount(dhikr.defaultCount)
                            }
                            onDismiss()
                        },
                        onEdit = null,
                        onDelete = null
                    )
                }
                
                item { Spacer(modifier = Modifier.height(32.dp)) }
            }
        }
    }
    
    // Add/Edit dialog
    if (showAddDialog || editingDhikr != null) {
        CustomDhikrDialog(
            editingDhikr = editingDhikr,
            onDismiss = {
                showAddDialog = false
                editingDhikr = null
            },
            onSave = { dhikr ->
                scope.launch {
                    if (editingDhikr != null) {
                        appSettings.updateCustomDhikr(dhikr, customDhikrs)
                    } else {
                        appSettings.addCustomDhikr(dhikr, customDhikrs)
                    }
                }
                showAddDialog = false
                editingDhikr = null
            }
        )
    }
    
    // Delete confirmation
    deleteConfirmDhikr?.let { dhikr ->
        AlertDialog(
            onDismissRequest = { deleteConfirmDhikr = null },
            title = { Text("Delete Dhikr?") },
            text = { Text("This will permanently delete this custom dhikr.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { appSettings.deleteCustomDhikr(dhikr, customDhikrs) }
                    deleteConfirmDhikr = null
                }) {
                    Text("Delete", color = Color(0xFFFF4444))
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmDhikr = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun DhikrCard(
    dhikr: DhikrPhrase,
    isSelected: Boolean,
    theme: LCDTheme,
    isCustom: Boolean,
    onSelect: () -> Unit,
    onEdit: (() -> Unit)?,
    onDelete: (() -> Unit)?
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(if (isSelected) 0xFF1E1E1E else 0xFF141414))
            .clickable(onClick = onSelect)
            .then(
                if (isSelected) Modifier
                    .background(Color.Transparent)
                else Modifier
            )
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                if (dhikr.arabic.isNotEmpty()) {
                    Text(
                        text = dhikr.arabic,
                        color = Color.White,
                        fontSize = 20.sp,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Start
                    )
                }
                
                if (isCustom) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        onEdit?.let {
                            IconButton(
                                onClick = it,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF2A2A2A))
                            ) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "Edit",
                                    tint = Color.White.copy(alpha = 0.6f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        
                        onDelete?.let {
                            IconButton(
                                onClick = it,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF2A2A2A))
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = Color(0xFFFF4444).copy(alpha = 0.8f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                } else if (isSelected) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "Selected",
                        tint = theme.accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = dhikr.transliteration,
                color = theme.accentColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            
            if (dhikr.translation.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dhikr.translation,
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 14.sp
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Star,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.4f),
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Default: ${dhikr.defaultCount}",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 12.sp
                )
            }
        }
        
        if (isSelected) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Transparent)
                )
            }
        }
    }
}

@Composable
fun CustomDhikrDialog(
    editingDhikr: DhikrPhrase?,
    onDismiss: () -> Unit,
    onSave: (DhikrPhrase) -> Unit
) {
    var name by remember { mutableStateOf(editingDhikr?.transliteration ?: "") }
    var arabic by remember { mutableStateOf(editingDhikr?.arabic ?: "") }
    var translation by remember { mutableStateOf(editingDhikr?.translation ?: "") }
    var goalCount by remember { mutableStateOf(editingDhikr?.defaultCount?.toString() ?: "100") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (editingDhikr != null) "Edit Dhikr" else "Create Custom Dhikr") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name / Transliteration *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = arabic,
                    onValueChange = { arabic = it },
                    label = { Text("Arabic Text (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = translation,
                    onValueChange = { translation = it },
                    label = { Text("Translation (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = goalCount,
                    onValueChange = { goalCount = it.filter { c -> c.isDigit() } },
                    label = { Text("Default Goal *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val count = goalCount.toIntOrNull() ?: 100
                    onSave(
                        DhikrPhrase(
                            id = editingDhikr?.id ?: java.util.UUID.randomUUID().toString(),
                            arabic = arabic,
                            transliteration = name,
                            translation = translation,
                            defaultCount = count.coerceIn(1, 999999)
                        )
                    )
                },
                enabled = name.isNotBlank() && (goalCount.toIntOrNull() ?: 0) > 0
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
