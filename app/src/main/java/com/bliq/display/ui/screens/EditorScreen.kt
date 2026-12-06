package com.bliq.display.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bliq.display.data.db.HistoryEntity
import com.bliq.display.model.BackgroundStyleType
import com.bliq.display.model.BuiltInPresets
import com.bliq.display.model.DisplayConfig
import com.bliq.display.model.DisplayFontStyle
import com.bliq.display.model.GradientPreset
import com.bliq.display.model.ScreenOrientationMode
import com.bliq.display.model.TextAnimationType
import com.bliq.display.ui.components.ColorPickerDialog
import com.bliq.display.ui.components.DisplayStage
import com.bliq.display.ui.components.HistoryBottomSheet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditorScreen(
    config: DisplayConfig,
    history: List<HistoryEntity>,
    messages: Flow<String>,
    onTextChange: (String) -> Unit,
    onUpdateConfig: ((DisplayConfig) -> DisplayConfig) -> Unit,
    onSaveHistory: () -> Unit,
    onLaunchFullScreen: () -> Unit,
    onApplyHistory: (HistoryEntity) -> Unit,
    onTogglePin: (HistoryEntity) -> Unit,
    onDeleteHistory: (HistoryEntity) -> Unit,
    onUndoDeleteHistory: (HistoryEntity) -> Unit,
    onClearUnpinnedHistory: () -> Unit,
    onExportHistory: (Uri) -> Unit,
    onImportHistory: (Uri) -> Unit
) {
    var showHistorySheet by remember { mutableStateOf(false) }
    var showTextColorPicker by remember { mutableStateOf(false) }
    var showBgColorPicker by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showFlashWarning by remember { mutableStateOf(false) }

    LaunchedEffect(messages) {
        messages.collect { message -> snackbarHostState.showSnackbar(message) }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) onExportHistory(uri)
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) onImportHistory(uri)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Bliq",
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Offline Display",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                actions = {
                    IconButton(
                        onClick = {
                            onSaveHistory()
                            scope.launch {
                                snackbarHostState.showSnackbar("Saved to history")
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkAdd,
                            contentDescription = "Save to History"
                        )
                    }
                    IconButton(onClick = { showHistorySheet = true }) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "Open History"
                        )
                    }
                }
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = onLaunchFullScreen,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Default.Fullscreen, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SHOW FULL SCREEN",
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Live Preview Stage (tap to launch full screen)
            DisplayStage(
                config = config,
                isPreview = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clickable(onClick = onLaunchFullScreen)
            )

            // 2. Text / Big Number Input
            OutlinedTextField(
                value = config.text,
                onValueChange = onTextChange,
                label = { Text("Enter Text or Big Number") },
                placeholder = { Text("Type message, phone number, score, Hindi/Emoji...") },
                trailingIcon = {
                    if (config.text.isNotEmpty()) {
                        IconButton(onClick = { onTextChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear text")
                        }
                    }
                },
                supportingText = {
                    Text("${config.text.length} / ${DisplayConfig.MAX_TEXT_LENGTH} • Auto-saves to History")
                },
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            // 3. Quick One-Tap Presets
            SectionCard(title = "Quick Presets") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(BuiltInPresets.items) { preset ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                onUpdateConfig { current ->
                                    preset.config.copy(
                                        text = if (current.text.isBlank()) preset.config.text else current.text,
                                        keepScreenOn = current.keepScreenOn,
                                        orientationMode = current.orientationMode
                                    )
                                }
                            },
                            label = { Text(preset.title) }
                        )
                    }
                }
            }

            // 4. Text Colors
            SectionCard(title = "Text Color") {
                ColorSwatchRow(
                    presets = DisplayConfig.TEXT_COLOR_PRESETS,
                    selectedArgb = config.textColorArgb,
                    onSelect = { argb -> onUpdateConfig { it.copy(textColorArgb = argb) } },
                    onOpenCustom = { showTextColorPicker = true }
                )
            }

            // 5. Background Style & Colors
            SectionCard(title = "Background") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BackgroundStyleType.entries.forEach { bgStyle ->
                        FilterChip(
                            selected = config.backgroundStyle == bgStyle,
                            onClick = {
                                if (bgStyle == BackgroundStyleType.STROBE &&
                                    config.backgroundStyle != BackgroundStyleType.STROBE
                                ) {
                                    showFlashWarning = true
                                } else {
                                    onUpdateConfig { it.copy(backgroundStyle = bgStyle) }
                                }
                            },
                            label = { Text(bgStyle.label) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (config.backgroundStyle == BackgroundStyleType.GRADIENT) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(GradientPreset.entries) { grad ->
                            val isSelected = config.gradientPreset == grad
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable {
                                    onUpdateConfig { it.copy(gradientPreset = grad) }
                                }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(Color(grad.startArgb.toInt()), Color(grad.endArgb.toInt()))
                                            )
                                        )
                                        .border(
                                            width = if (isSelected) 3.dp else 1.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                            shape = CircleShape
                                        )
                                )
                                Text(
                                    text = grad.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                } else {
                    ColorSwatchRow(
                        presets = DisplayConfig.BG_COLOR_PRESETS,
                        selectedArgb = config.backgroundColorArgb,
                        onSelect = { argb -> onUpdateConfig { it.copy(backgroundColorArgb = argb) } },
                        onOpenCustom = { showBgColorPicker = true }
                    )
                }
            }

            // 6. Animations & Speed
            SectionCard(title = "Animation & Motion") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TextAnimationType.entries.forEach { anim ->
                        FilterChip(
                            selected = config.animation == anim,
                            onClick = { onUpdateConfig { it.copy(animation = anim) } },
                            label = { Text(anim.label) }
                        )
                    }
                }

                if (config.animation != TextAnimationType.NONE) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Speed: ${String.format(java.util.Locale.US, "%.2fx", config.animationSpeed)}",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Slider(
                        value = config.animationSpeed,
                        onValueChange = { spd -> onUpdateConfig { it.copy(animationSpeed = spd) } },
                        valueRange = DisplayConfig.MIN_SPEED..DisplayConfig.MAX_SPEED
                    )
                }
            }

            // 7. Font, Size & Spacing
            SectionCard(title = "Typography & Size") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DisplayFontStyle.entries.forEach { font ->
                        FilterChip(
                            selected = config.fontStyle == font,
                            onClick = { onUpdateConfig { it.copy(fontStyle = font) } },
                            label = { Text(font.label) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                ToggleRow(
                    label = "Auto-Fit to Screen Size",
                    checked = config.autoFitSize,
                    onCheckedChange = { enabled -> onUpdateConfig { it.copy(autoFitSize = enabled) } }
                )

                if (!config.autoFitSize) {
                    Text(
                        text = "Font Size: ${config.manualFontSizeSp.toInt()} sp",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Slider(
                        value = config.manualFontSizeSp,
                        onValueChange = { sp -> onUpdateConfig { it.copy(manualFontSizeSp = sp) } },
                        valueRange = DisplayConfig.MIN_FONT_SP..DisplayConfig.MAX_FONT_SP
                    )
                }

                Text(
                    text = "Letter Spacing: ${config.letterSpacingSp.toInt()} sp",
                    style = MaterialTheme.typography.labelMedium
                )
                Slider(
                    value = config.letterSpacingSp,
                    onValueChange = { ls -> onUpdateConfig { it.copy(letterSpacingSp = ls) } },
                    valueRange = -2f..20f
                )
            }

            // 8. Effects & Display Options
            SectionCard(title = "Effects & Screen Options") {
                ToggleRow(
                    label = "Neon Text Glow",
                    checked = config.neonGlow,
                    onCheckedChange = { v -> onUpdateConfig { it.copy(neonGlow = v) } }
                )
                ToggleRow(
                    label = "LED Dot-Matrix Effect",
                    checked = config.ledMatrixOverlay,
                    onCheckedChange = { v -> onUpdateConfig { it.copy(ledMatrixOverlay = v) } }
                )
                ToggleRow(
                    label = "Glowing Neon Border",
                    checked = config.neonBorder,
                    onCheckedChange = { v -> onUpdateConfig { it.copy(neonBorder = v) } }
                )
                ToggleRow(
                    label = "Mirror / Flip Text (Windshield Mode)",
                    checked = config.mirrorHorizontal,
                    onCheckedChange = { v -> onUpdateConfig { it.copy(mirrorHorizontal = v) } }
                )
                ToggleRow(
                    label = "UPPERCASE Text",
                    checked = config.allCaps,
                    onCheckedChange = { v -> onUpdateConfig { it.copy(allCaps = v) } }
                )
                ToggleRow(
                    label = "Keep Screen Awake in Full Screen",
                    checked = config.keepScreenOn,
                    onCheckedChange = { v -> onUpdateConfig { it.copy(keepScreenOn = v) } }
                )

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Full-Screen Orientation",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ScreenOrientationMode.entries.forEach { mode ->
                        FilterChip(
                            selected = config.orientationMode == mode,
                            onClick = { onUpdateConfig { it.copy(orientationMode = mode) } },
                            label = { Text(mode.label) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {
                        onUpdateConfig { current ->
                            DisplayConfig(
                                text = current.text,
                                keepScreenOn = current.keepScreenOn,
                                orientationMode = current.orientationMode
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Reset Style to Default")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showTextColorPicker) {
        ColorPickerDialog(
            title = "Custom Text Color",
            initialColorArgb = config.textColorArgb,
            onDismiss = { showTextColorPicker = false },
            onColorSelected = { argb ->
                onUpdateConfig { it.copy(textColorArgb = argb) }
                showTextColorPicker = false
            }
        )
    }

    if (showBgColorPicker) {
        ColorPickerDialog(
            title = "Custom Background Color",
            initialColorArgb = config.backgroundColorArgb,
            onDismiss = { showBgColorPicker = false },
            onColorSelected = { argb ->
                onUpdateConfig { it.copy(backgroundColorArgb = argb) }
                showBgColorPicker = false
            }
        )
    }

    if (showHistorySheet) {
        HistoryBottomSheet(
            items = history,
            onDismiss = { showHistorySheet = false },
            onSelect = onApplyHistory,
            onTogglePin = onTogglePin,
            onDelete = { deleted ->
                onDeleteHistory(deleted)
                scope.launch {
                    val res = snackbarHostState.showSnackbar(
                        message = "Deleted from history",
                        actionLabel = "UNDO",
                        duration = SnackbarDuration.Short
                    )
                    if (res == SnackbarResult.ActionPerformed) {
                        onUndoDeleteHistory(deleted)
                    }
                }
            },
            onClearUnpinned = onClearUnpinnedHistory,
            onExport = { exportLauncher.launch("bliq-history.json") },
            onImport = {
                importLauncher.launch(
                    arrayOf("application/json", "text/plain", "application/octet-stream")
                )
            }
        )
    }

    if (showFlashWarning) {
        AlertDialog(
            onDismissRequest = { showFlashWarning = false },
            title = { Text("Flashing lights warning") },
            text = {
                Text(
                    "Flash mode makes the whole screen blink. Flashing lights can trigger " +
                        "seizures in people with photosensitive epilepsy. Use it carefully."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateConfig { it.copy(backgroundStyle = BackgroundStyleType.STROBE) }
                        showFlashWarning = false
                    }
                ) {
                    Text("I understand")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFlashWarning = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun ColorSwatchRow(
    presets: List<Long>,
    selectedArgb: Long,
    onSelect: (Long) -> Unit,
    onOpenCustom: () -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    .clickable(onClick = onOpenCustom),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Palette,
                    contentDescription = "Custom Color",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        items(presets) { argb ->
            val selected = argb == selectedArgb
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(argb.toInt()))
                    .border(
                        width = if (selected) 3.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        shape = CircleShape
                    )
                    .clickable { onSelect(argb) }
            )
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
