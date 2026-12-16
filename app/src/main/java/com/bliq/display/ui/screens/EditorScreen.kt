package com.bliq.display.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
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
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bliq.display.ai.AiSuggestion
import com.bliq.display.data.db.HistoryEntity
import com.bliq.display.model.BackgroundStyleType
import com.bliq.display.model.BatteryImpact
import com.bliq.display.model.BuiltInPresets
import com.bliq.display.model.DisplayConfig
import com.bliq.display.model.DisplayFontStyle
import com.bliq.display.model.GradientPreset
import com.bliq.display.model.LiveTokens
import com.bliq.display.model.QuickTexts
import com.bliq.display.model.ScreenOrientationMode
import com.bliq.display.model.TextAnimationType
import com.bliq.display.ui.components.AiAssistantPanel
import com.bliq.display.ui.components.AnimationDemoGrid
import com.bliq.display.ui.components.BeforeAfterDemo
import com.bliq.display.ui.components.ColorPickerDialog
import com.bliq.display.ui.components.DisplayStage
import com.bliq.display.ui.components.DemoConfigs
import com.bliq.display.ui.components.FeatureGuidePanel
import com.bliq.display.ui.components.FeatureToggleTile
import com.bliq.display.ui.components.FontVisualCard
import com.bliq.display.ui.components.HistoryBottomSheet
import com.bliq.display.ui.components.IconDemoPanel
import com.bliq.display.ui.components.OnboardingDialog
import com.bliq.display.ui.components.PresetVisualCard
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

private enum class StudioTab(val label: String, val icon: ImageVector) {
    STYLE("Style", Icons.Default.Palette),
    MOTION("Motion", Icons.Default.Animation),
    EFFECTS("Effects", Icons.Default.Tune),
    SMART("Smart", Icons.Default.AutoAwesome),
    GUIDE("Guide", Icons.Default.Lightbulb)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    config: DisplayConfig,
    history: List<HistoryEntity>,
    aiSuggestions: List<AiSuggestion>,
    pendingEncryptedImport: String?,
    onboardingSeen: Boolean?,
    onOnboardingDone: () -> Unit,
    messages: Flow<String>,
    onTextChange: (String) -> Unit,
    onUpdateConfig: ((DisplayConfig) -> DisplayConfig) -> Unit,
    onApplyAiSuggestion: (AiSuggestion) -> Unit,
    onSaveHistory: () -> Unit,
    onLaunchFullScreen: () -> Unit,
    onApplyHistory: (HistoryEntity) -> Unit,
    onTogglePin: (HistoryEntity) -> Unit,
    onDeleteHistory: (HistoryEntity) -> Unit,
    onUndoDeleteHistory: (HistoryEntity) -> Unit,
    onClearUnpinnedHistory: () -> Unit,
    onExportHistory: (Uri, String?) -> Unit,
    onImportHistory: (Uri) -> Unit,
    onUnlockEncryptedImport: (String) -> Unit,
    onDismissEncryptedImport: () -> Unit
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var showTextColorPicker by remember { mutableStateOf(false) }
    var showBgColorPicker by remember { mutableStateOf(false) }
    var pendingExportPassphrase by remember { mutableStateOf<String?>(null) }
    var unlockPassphrase by remember { mutableStateOf("") }
    var showFlashWarning by remember { mutableStateOf(false) }
    var showTour by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(messages) {
        messages.collect { message -> snackbarHostState.showSnackbar(message) }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) onExportHistory(uri, pendingExportPassphrase)
        pendingExportPassphrase = null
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Bliq",
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f))
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "OFFLINE • PRIVATE",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                actions = {
                    IconButton(onClick = { showTour = true }) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "How Bliq works"
                        )
                    }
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
                    .padding(horizontal = 16.dp, vertical = 10.dp)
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Live Preview Stage
            DisplayStage(
                config = config,
                isPreview = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp)
                    .clickable(onClick = onLaunchFullScreen)
            )

            // 2. Real-Time Readability & Battery Status Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val contrastOk = config.contrastRatio() >= 4.5f
                StatusPill(
                    text = config.readabilityBadge(),
                    tint = if (contrastOk) Color(0xFF00F5D4) else Color(0xFFFF5A5F),
                    modifier = Modifier.weight(1f)
                )
                val battery = config.batteryImpact()
                val batColor = when (battery) {
                    BatteryImpact.ULTRA_LOW -> Color(0xFF39FF14)
                    BatteryImpact.BALANCED -> Color(0xFF38BDF8)
                    BatteryImpact.HIGH -> Color(0xFFFFB703)
                }
                StatusPill(
                    text = "Battery: ${battery.label}",
                    tint = batColor,
                    modifier = Modifier.weight(1f)
                )
            }

            // 3. Text / Big Number Input
            OutlinedTextField(
                value = config.text,
                onValueChange = onTextChange,
                label = { Text("Enter Text, Hindi, Emoji or Big Number") },
                placeholder = { Text("Type message, phone number, score, shop sign...") },
                trailingIcon = {
                    if (config.text.isNotEmpty()) {
                        IconButton(onClick = { onTextChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear text")
                        }
                    }
                },
                supportingText = {
                    Text("${config.text.length}/${DisplayConfig.MAX_TEXT_LENGTH} • Private on this device")
                },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            // 3b. Quick text + live clock chips
            Text(
                text = "Quick text  •  Live tokens (replaced on screen every second)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(QuickTexts.items) { quick ->
                    AssistChip(
                        onClick = { onTextChange(quick) },
                        label = { Text(quick) }
                    )
                }
                items(LiveTokens.all) { token ->
                    AssistChip(
                        onClick = { onTextChange((config.text.trimEnd() + " " + token).trim()) },
                        label = { Text(token) }
                    )
                }
            }

            // 4. Studio tabs
            ScrollableTabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = MaterialTheme.colorScheme.surface,
                edgePadding = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
            ) {
                StudioTab.entries.forEachIndexed { index, tab ->
                    val badgeCount = if (tab == StudioTab.SMART) aiSuggestions.size else 0
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        text = {
                            Text(
                                text = if (badgeCount > 0) "${tab.label} ($badgeCount)" else tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    )
                }
            }

            // 5. Tab Content with Smooth Fade Transition
            AnimatedContent(
                targetState = StudioTab.entries[selectedTabIndex],
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "StudioTabTransition"
            ) { currentTab ->
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    when (currentTab) {
                        StudioTab.STYLE -> StyleTabContent(
                            config = config,
                            onUpdateConfig = onUpdateConfig,
                            onOpenTextColorPicker = { showTextColorPicker = true },
                            onOpenBgColorPicker = { showBgColorPicker = true },
                            onRequestFlashWarning = { showFlashWarning = true }
                        )

                        StudioTab.MOTION -> MotionTabContent(
                            config = config,
                            onUpdateConfig = onUpdateConfig
                        )

                        StudioTab.EFFECTS -> EffectsTabContent(
                            config = config,
                            onUpdateConfig = onUpdateConfig
                        )

                        StudioTab.SMART -> AiAssistantPanel(
                            config = config,
                            liveSuggestions = aiSuggestions,
                            onApplySuggestion = onApplyAiSuggestion
                        )

                        StudioTab.GUIDE -> FeatureGuidePanel(onTry = onUpdateConfig)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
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
                onUpdateConfig { it.copy(backgroundColorArgb = argb, oledBatterySaver = false) }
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
            onExport = { passphrase ->
                pendingExportPassphrase = passphrase
                val fileName = if (passphrase.isNullOrBlank()) "bliq-history.json" else "bliq-history-encrypted.json"
                exportLauncher.launch(fileName)
            },
            onImport = {
                importLauncher.launch(
                    arrayOf("application/json", "text/plain", "application/octet-stream")
                )
            }
        )
    }

    if (pendingEncryptedImport != null) {
        AlertDialog(
            onDismissRequest = {
                unlockPassphrase = ""
                onDismissEncryptedImport()
            },
            title = { Text("Unlock Encrypted Backup") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "This Bliq backup is AES-256 encrypted. Enter its passphrase to restore your history.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = unlockPassphrase,
                        onValueChange = { unlockPassphrase = it.take(64) },
                        label = { Text("Passphrase") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = unlockPassphrase.isNotBlank(),
                    onClick = {
                        val p = unlockPassphrase
                        unlockPassphrase = ""
                        onUnlockEncryptedImport(p)
                    }
                ) {
                    Text("Unlock & Import")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        unlockPassphrase = ""
                        onDismissEncryptedImport()
                    }
                ) {
                    Text("Cancel")
                }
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

    if (onboardingSeen == false || showTour) {
        OnboardingDialog(
            onFinish = {
                showTour = false
                onOnboardingDone()
            }
        )
    }
}

@Composable
private fun StyleTabContent(
    config: DisplayConfig,
    onUpdateConfig: ((DisplayConfig) -> DisplayConfig) -> Unit,
    onOpenTextColorPicker: () -> Unit,
    onOpenBgColorPicker: () -> Unit,
    onRequestFlashWarning: () -> Unit
) {
    SectionCard(
        title = "Real-Use Presets",
        hint = "Each card is a live mini screen. Tap one to use that look with your own text."
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(BuiltInPresets.items) { preset ->
                PresetVisualCard(
                    preset = preset,
                    onClick = {
                        onUpdateConfig { current ->
                            preset.config.copy(
                                text = if (current.text.isBlank()) preset.config.text else current.text,
                                keepScreenOn = current.keepScreenOn,
                                touchLockInFullScreen = current.touchLockInFullScreen
                            )
                        }
                    }
                )
            }
        }
    }

    SectionCard(
        title = "Text Color",
        hint = "Choose a color that stands out from the background. The Readability badge under the preview tells you if it is easy to read."
    ) {
        ColorSwatchRow(
            presets = DisplayConfig.TEXT_COLOR_PRESETS,
            selectedArgb = config.textColorArgb,
            onSelect = { argb -> onUpdateConfig { it.copy(textColorArgb = argb) } },
            onOpenCustom = onOpenTextColorPicker
        )
    }

    SectionCard(
        title = "Background",
        hint = "Solid, gradient or flash. The preview above updates instantly."
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BackgroundStyleType.entries.forEach { bgStyle ->
                FilterChip(
                    selected = config.backgroundStyle == bgStyle,
                    onClick = {
                        if (bgStyle == BackgroundStyleType.STROBE &&
                            config.backgroundStyle != BackgroundStyleType.STROBE
                        ) {
                            onRequestFlashWarning()
                        } else {
                            onUpdateConfig { it.copy(backgroundStyle = bgStyle) }
                        }
                    },
                    label = { Text(bgStyle.label) }
                )
            }
        }
        Text(
            text = config.backgroundStyle.useCaseHint,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
        )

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
                onSelect = { argb ->
                    onUpdateConfig {
                        it.copy(
                            backgroundColorArgb = argb,
                            oledBatterySaver = (argb and 0xFFFFFFL) == 0L && it.oledBatterySaver
                        )
                    }
                },
                onOpenCustom = onOpenBgColorPicker
            )
        }
    }

    SectionCard(
        title = "Typography & Size",
        hint = "Every font card shows the real letters and what the font is best for."
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(DisplayFontStyle.entries) { font ->
                FontVisualCard(
                    font = font,
                    selected = config.fontStyle == font,
                    accentColor = config.textColor,
                    onClick = { onUpdateConfig { it.copy(fontStyle = font) } }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val fitSample = DemoConfigs.plain("Big & clear").copy(
            textColorArgb = config.textColorArgb,
            fontStyle = config.fontStyle
        )
        FeatureToggleTile(
            title = "Auto-Fit to Screen",
            subtitle = "Measures the real text so words never get cut off on any phone",
            checked = config.autoFitSize,
            onCheckedChange = { enabled -> onUpdateConfig { it.copy(autoFitSize = enabled) } },
            demo = {
                BeforeAfterDemo(
                    withoutFeature = fitSample.copy(autoFitSize = false, manualFontSizeSp = 28f),
                    withFeature = fitSample.copy(autoFitSize = true)
                )
            }
        )

        if (!config.autoFitSize) {
            Spacer(modifier = Modifier.height(8.dp))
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

        Spacer(modifier = Modifier.height(6.dp))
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
}

@Composable
private fun MotionTabContent(
    config: DisplayConfig,
    onUpdateConfig: ((DisplayConfig) -> DisplayConfig) -> Unit
) {
    if (config.animation != TextAnimationType.NONE) {
        SectionCard(title = "Animation Speed") {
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

    SectionCard(
        title = "Choose Motion",
        hint = "Every card plays its real animation in your colors, so you see exactly what it does before you pick it."
    ) {
        AnimationDemoGrid(
            current = config,
            onSelect = { anim -> onUpdateConfig { it.copy(animation = anim) } }
        )
    }
}

@Composable
private fun EffectsTabContent(
    config: DisplayConfig,
    onUpdateConfig: ((DisplayConfig) -> DisplayConfig) -> Unit
) {
    // One neutral sample board in the user's own color and font; each demo changes exactly one thing.
    val sample = DemoConfigs.plain("BLIQ").copy(
        textColorArgb = config.textColorArgb,
        fontStyle = config.fontStyle
    )

    SectionCard(
        title = "Visual Effects",
        hint = "Each effect shows the same board WITHOUT and WITH it, live."
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FeatureToggleTile(
                title = "Neon Text Glow",
                subtitle = "A glowing halo behind the letters. Pops in dark venues.",
                checked = config.neonGlow,
                onCheckedChange = { v -> onUpdateConfig { it.copy(neonGlow = v) } },
                demo = { BeforeAfterDemo(sample, sample.copy(neonGlow = true)) }
            )

            FeatureToggleTile(
                title = "LED Dot-Matrix Overlay",
                subtitle = "Turns the screen into a stadium LED billboard.",
                checked = config.ledMatrixOverlay,
                onCheckedChange = { v -> onUpdateConfig { it.copy(ledMatrixOverlay = v) } },
                demo = {
                    val led = sample.copy(text = "3 : 2", fontStyle = DisplayFontStyle.DIGITAL)
                    BeforeAfterDemo(led, led.copy(ledMatrixOverlay = true, neonGlow = true))
                }
            )

            FeatureToggleTile(
                title = "Glowing Neon Border",
                subtitle = "Frames the screen with a two-color glowing rim.",
                checked = config.neonBorder,
                onCheckedChange = { v -> onUpdateConfig { it.copy(neonBorder = v) } },
                demo = { BeforeAfterDemo(sample, sample.copy(neonBorder = true)) }
            )

            FeatureToggleTile(
                title = "Mirror / Flip (Car Windshield HUD)",
                subtitle = "Flips the text so it reads correctly in a reflection on glass.",
                checked = config.mirrorHorizontal,
                onCheckedChange = { v -> onUpdateConfig { it.copy(mirrorHorizontal = v) } },
                demo = {
                    val hud = sample.copy(text = "BLIQ 24")
                    BeforeAfterDemo(hud, hud.copy(mirrorHorizontal = true))
                }
            )

            FeatureToggleTile(
                title = "UPPERCASE Text",
                subtitle = "Capital letters are easier to read from far away.",
                checked = config.allCaps,
                onCheckedChange = { v -> onUpdateConfig { it.copy(allCaps = v) } },
                demo = {
                    val words = sample.copy(text = "Hello World")
                    BeforeAfterDemo(words, words.copy(allCaps = true))
                }
            )
        }
    }

    SectionCard(
        title = "Pro Controls & Battery",
        hint = "Settings for long events, crowds and keeping the screen alive."
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FeatureToggleTile(
                title = "OLED True-Black Battery Saver",
                subtitle = "Pure black pixels are switched off on OLED screens, so the battery lasts longer.",
                checked = config.oledBatterySaver,
                onCheckedChange = { v -> onUpdateConfig { it.copy(oledBatterySaver = v) } },
                demo = {
                    val grey = sample.copy(text = "SAVE", backgroundColorArgb = 0xFF334155L)
                    BeforeAfterDemo(grey, grey.copy(oledBatterySaver = true))
                }
            )

            FeatureToggleTile(
                title = "Touch-Lock in Full Screen",
                subtitle = "Ignores accidental taps in crowds. Long-press anywhere to unlock.",
                checked = config.touchLockInFullScreen,
                onCheckedChange = { v -> onUpdateConfig { it.copy(touchLockInFullScreen = v) } },
                demo = {
                    IconDemoPanel(
                        icon = Icons.Default.Lock,
                        caption = "While locked, taps do nothing. Hold your finger down to unlock."
                    )
                }
            )

            FeatureToggleTile(
                title = "Keep Screen Awake",
                subtitle = "The phone will not go to sleep while your board is showing.",
                checked = config.keepScreenOn,
                onCheckedChange = { v -> onUpdateConfig { it.copy(keepScreenOn = v) } },
                demo = {
                    IconDemoPanel(
                        icon = Icons.Default.Visibility,
                        caption = "Screen stays on in full screen. Normal sleep returns when you exit."
                    )
                }
            )

            Text(
                text = "Full-Screen Orientation",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ScreenOrientationMode.entries.forEach { mode ->
                    FilterChip(
                        selected = config.orientationMode == mode,
                        onClick = { onUpdateConfig { it.copy(orientationMode = mode) } },
                        label = { Text(mode.label) }
                    )
                }
            }
            Text(
                text = "Landscape suits wide banners, Portrait suits big numbers. On tablets and foldables Android may ignore this.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedButton(
                onClick = {
                    onUpdateConfig { current ->
                        DisplayConfig(
                            text = current.text,
                            keepScreenOn = current.keepScreenOn,
                            touchLockInFullScreen = current.touchLockInFullScreen,
                            orientationMode = current.orientationMode
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reset Style to Default")
            }
        }
    }
}

@Composable
private fun StatusPill(
    text: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(tint.copy(alpha = 0.12f))
            .border(1.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = tint,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun SectionCard(
    title: String,
    hint: String? = null,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(18.dp),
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
            if (hint != null) {
                Text(
                    text = hint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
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
