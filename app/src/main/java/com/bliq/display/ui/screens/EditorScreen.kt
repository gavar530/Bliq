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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.bliq.display.model.LiveTokens
import com.bliq.display.model.QuickTexts
import com.bliq.display.model.ScreenOrientationMode
import com.bliq.display.model.TextAnimationType
import com.bliq.display.ui.components.AiAssistantPanel
import com.bliq.display.ui.components.AnimationDemoGrid
import com.bliq.display.ui.components.BeforeAfterDemo
import com.bliq.display.ui.components.ColorPickerDialog
import com.bliq.display.ui.components.ColorStudioPanel
import com.bliq.display.ui.components.DemoConfigs
import com.bliq.display.ui.components.DisplayStage
import com.bliq.display.ui.components.FeatureGuidePanel
import com.bliq.display.ui.components.FeatureToggleTile
import com.bliq.display.ui.components.FontVisualCard
import com.bliq.display.ui.components.HistoryBottomSheet
import com.bliq.display.ui.components.IconDemoPanel
import com.bliq.display.ui.components.OnboardingDialog
import com.bliq.display.ui.components.PresetVisualCard
import com.bliq.display.ui.i18n.AppLanguage
import com.bliq.display.ui.i18n.BliqStrings
import com.bliq.display.ui.i18n.LocalBliqStrings
import com.bliq.display.ui.theme.AppThemeMode
import com.bliq.display.ui.theme.BliqGlassBackdrop
import com.bliq.display.ui.theme.LocalGlassTokens
import com.bliq.display.ui.theme.glassPanel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

private enum class StudioTab(val icon: ImageVector) {
    STYLE(Icons.Default.Palette),
    MOTION(Icons.Default.Animation),
    EFFECTS(Icons.Default.Tune),
    AI(Icons.Default.AutoAwesome),
    GUIDE(Icons.Default.Lightbulb);

    fun title(s: BliqStrings): String = when (this) {
        STYLE -> s.tabStyle
        MOTION -> s.tabMotion
        EFFECTS -> s.tabEffects
        AI -> s.tabAi
        GUIDE -> s.tabGuide
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    config: DisplayConfig,
    themeMode: AppThemeMode,
    language: AppLanguage,
    history: List<HistoryEntity>,
    aiSuggestions: List<AiSuggestion>,
    pendingEncryptedImport: String?,
    onboardingSeen: Boolean?,
    onOnboardingDone: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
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
    val s = LocalBliqStrings.current
    val glass = LocalGlassTokens.current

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

    BliqGlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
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
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f))
                                    .padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = s.offlinePrivate,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    ),
                    actions = {
                        // Bilingual EN / हिं Language Switcher Pill
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(glass.pillFill)
                                .border(1.dp, glass.panelBorder, RoundedCornerShape(50))
                                .clickable(onClick = onToggleLanguage)
                                .padding(horizontal = 9.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (language == AppLanguage.EN) "हिं" else "EN",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        // Dark / Light (Sky-Blush) Theme Toggle
                        IconButton(onClick = onToggleTheme) {
                            Icon(
                                imageVector = if (themeMode == AppThemeMode.DARK) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Toggle Theme",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        IconButton(onClick = { showTour = true }) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Tour",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        IconButton(
                            onClick = {
                                onSaveHistory()
                                scope.launch {
                                    snackbarHostState.showSnackbar(s.savedToHistory)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.BookmarkAdd,
                                contentDescription = "Save",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        IconButton(onClick = { showHistorySheet = true }) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = "History",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                )
            },
            bottomBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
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
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.Default.Fullscreen, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = s.showFullScreen,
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
                    peakBoostActive = config.peakBrightness30s,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(166.dp)
                        .clickable(onClick = onLaunchFullScreen)
                )

                // 2. Glass Status Strip: Readability + Battery + Quick 30s Peak Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val contrastOk = config.contrastRatio() >= 4.5f
                    StatusPill(
                        text = config.readabilityBadge(s.isHindi),
                        tint = if (contrastOk) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1.1f)
                    )
                    val battery = config.batteryImpact()
                    val batColor = when (battery) {
                        BatteryImpact.ULTRA_LOW -> MaterialTheme.colorScheme.primary
                        BatteryImpact.BALANCED -> MaterialTheme.colorScheme.secondary
                        BatteryImpact.HIGH -> MaterialTheme.colorScheme.tertiary
                    }
                    StatusPill(
                        text = "${s.batteryLabel}: ${battery.displayLabel(s.isHindi)}",
                        tint = batColor,
                        modifier = Modifier.weight(1f)
                    )
                    // Quick 30s Peak Brightness Toggle Pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (config.peakBrightness30s) Color(0xFFFFD60A)
                                else glass.pillFill
                            )
                            .border(
                                1.dp,
                                if (config.peakBrightness30s) Color(0xFFFFD60A) else glass.panelBorder,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                onUpdateConfig { it.copy(peakBrightness30s = !it.peakBrightness30s) }
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = s.peakBoostReady,
                            tint = if (config.peakBrightness30s) Color.Black else MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = s.peakBoostReady,
                            color = if (config.peakBrightness30s) Color.Black else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // 3. Glass Text Input Panel
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassPanel(shape = RoundedCornerShape(20.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = config.text,
                        onValueChange = onTextChange,
                        label = { Text(s.inputLabel) },
                        placeholder = { Text(s.inputPlaceholder) },
                        trailingIcon = {
                            if (config.text.isNotEmpty()) {
                                IconButton(onClick = { onTextChange("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        supportingText = {
                            Text("${config.text.length}/${DisplayConfig.MAX_TEXT_LENGTH} • ${s.autoEncryptedNote}")
                        },
                        shape = RoundedCornerShape(14.dp),
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Quick starter phrases
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(QuickTexts.items) { sample ->
                            AssistChip(
                                onClick = { onTextChange(sample) },
                                label = { Text(sample, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    // Live Clock / Date tokens
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item {
                            Text(
                                text = s.liveClockPrefix,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(end = 2.dp)
                            )
                        }
                        items(LiveTokens.all) { token ->
                            AssistChip(
                                onClick = {
                                    val sep = if (config.text.isEmpty() || config.text.endsWith(" ") || config.text.endsWith("\n")) "" else " "
                                    onTextChange(config.text + sep + token)
                                },
                                label = { Text(token, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }

                // 4. Frosted Glass Tab Bar
                ScrollableTabRow(
                    selectedTabIndex = selectedTabIndex,
                    edgePadding = 4.dp,
                    containerColor = Color.Transparent,
                    divider = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassPanel(shape = RoundedCornerShape(16.dp))
                ) {
                    StudioTab.entries.forEachIndexed { index, tab ->
                        val badgeCount = if (tab == StudioTab.AI) aiSuggestions.size else 0
                        val tabTitle = tab.title(s)
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tabTitle,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            text = {
                                Text(
                                    text = if (badgeCount > 0) "$tabTitle ($badgeCount)" else tabTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }

                // 5. Tab Content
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

                            StudioTab.AI -> AiAssistantPanel(
                                config = config,
                                liveSuggestions = aiSuggestions,
                                onApplySuggestion = onApplyAiSuggestion
                            )

                            StudioTab.GUIDE -> FeatureGuidePanel(
                                onTry = { transform ->
                                    onUpdateConfig(transform)
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (s.isHindi) "प्रीव्यू पर लागू हुआ" else "Applied to live preview"
                                        )
                                    }
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    if (showTextColorPicker) {
        ColorPickerDialog(
            title = s.textColor,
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
            title = s.backgroundTitle,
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
                        message = s.deletedFromHistory,
                        actionLabel = s.undo,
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
            title = { Text(s.unlockBackupTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = s.unlockBackupBody, style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = unlockPassphrase,
                        onValueChange = { unlockPassphrase = it.take(64) },
                        label = { Text(s.passphraseLabel) },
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
                    Text(s.unlockImportBtn)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        unlockPassphrase = ""
                        onDismissEncryptedImport()
                    }
                ) {
                    Text(s.cancelBtn)
                }
            }
        )
    }

    if (showFlashWarning) {
        AlertDialog(
            onDismissRequest = { showFlashWarning = false },
            title = { Text(s.flashWarningTitle) },
            text = { Text(s.flashWarningBody) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateConfig { it.copy(backgroundStyle = BackgroundStyleType.STROBE) }
                        showFlashWarning = false
                    }
                ) {
                    Text(s.understandBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFlashWarning = false }) {
                    Text(s.cancelBtn)
                }
            }
        )
    }

    if (onboardingSeen == false || showTour) {
        OnboardingDialog(
            onFinish = {
                showTour = false
                if (onboardingSeen == false) onOnboardingDone()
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
    val s = LocalBliqStrings.current

    // 1. Live Scene Presets
    GlassSectionCard(title = s.quickPresetsTitle) {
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
                                keepScreenOn = current.keepScreenOn
                            )
                        }
                    }
                )
            }
        }
    }

    // 2. Redesigned Glass Color Studio
    ColorStudioPanel(
        config = config,
        onUpdateConfig = onUpdateConfig,
        onOpenTextColorPicker = onOpenTextColorPicker,
        onOpenBgColorPicker = onOpenBgColorPicker,
        onRequestFlashWarning = onRequestFlashWarning
    )

    // 3. Visual Font Gallery & Sizing
    GlassSectionCard(title = s.typographyTitle) {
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

        val autoFitDemo = DemoConfigs.plain("98765 43210")
            .copy(textColorArgb = config.textColorArgb, fontStyle = config.fontStyle)
        FeatureToggleTile(
            title = s.autoFitTitle,
            subtitle = s.autoFitSubtitle,
            checked = config.autoFitSize,
            onCheckedChange = { enabled -> onUpdateConfig { it.copy(autoFitSize = enabled) } },
            demo = {
                BeforeAfterDemo(
                    before = autoFitDemo.copy(autoFitSize = false, manualFontSizeSp = 30f),
                    after = autoFitDemo.copy(autoFitSize = true),
                    beforeLabel = "MANUAL",
                    afterLabel = "AUTO-FIT"
                )
            }
        )

        if (!config.autoFitSize) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${s.fontSizeLabel}: ${config.manualFontSizeSp.toInt()} sp",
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
            text = "${s.letterSpacingLabel}: ${config.letterSpacingSp.toInt()} sp",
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
    val s = LocalBliqStrings.current
    if (config.animation != TextAnimationType.NONE) {
        GlassSectionCard(title = s.animationSpeedTitle) {
            Text(
                text = "${s.speedLabel}: ${String.format(java.util.Locale.US, "%.2fx", config.animationSpeed)}",
                style = MaterialTheme.typography.labelMedium
            )
            Slider(
                value = config.animationSpeed,
                onValueChange = { spd -> onUpdateConfig { it.copy(animationSpeed = spd) } },
                valueRange = DisplayConfig.MIN_SPEED..DisplayConfig.MAX_SPEED
            )
        }
    }

    GlassSectionCard(title = s.chooseMotionTitle) {
        AnimationDemoGrid(
            selected = config.animation,
            style = config,
            onSelect = { anim -> onUpdateConfig { it.copy(animation = anim) } }
        )
    }
}

@Composable
private fun EffectsTabContent(
    config: DisplayConfig,
    onUpdateConfig: ((DisplayConfig) -> DisplayConfig) -> Unit
) {
    val s = LocalBliqStrings.current
    val base = DemoConfigs.plain("BLIQ").copy(
        textColorArgb = config.textColorArgb,
        backgroundColorArgb = config.backgroundColorArgb,
        fontStyle = config.fontStyle
    )

    GlassSectionCard(title = s.visualEffectsTitle) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FeatureToggleTile(
                title = if (s.isHindi) "नियॉन टेक्स्ट ग्लो" else "Neon Text Glow",
                subtitle = if (s.isHindi) "अक्षरों के पीछे चमकदार हेलो — अंधेरे में शानदार दिखता है"
                else "Adds a luminous halo behind letters — pops in dark venues",
                checked = config.neonGlow,
                onCheckedChange = { v -> onUpdateConfig { it.copy(neonGlow = v) } },
                demo = { BeforeAfterDemo(before = base.copy(neonGlow = false), after = base.copy(neonGlow = true)) }
            )

            FeatureToggleTile(
                title = if (s.isHindi) "LED डॉट-मैट्रिक्स ओवरले" else "LED Dot-Matrix Overlay",
                subtitle = if (s.isHindi) "स्क्रीन को असली स्टेडियम LED बोर्ड जैसा लुक देता है"
                else "Turns your screen into an authentic stadium LED billboard",
                checked = config.ledMatrixOverlay,
                onCheckedChange = { v -> onUpdateConfig { it.copy(ledMatrixOverlay = v) } },
                demo = { BeforeAfterDemo(before = base.copy(ledMatrixOverlay = false), after = base.copy(ledMatrixOverlay = true)) }
            )

            FeatureToggleTile(
                title = if (s.isHindi) "ग्लोइंग बॉर्डर" else "Glowing Frame Border",
                subtitle = if (s.isHindi) "पूरी स्क्रीन के चारों ओर चमकदार फ्रेम जोड़ता है"
                else "Frames the full screen with a luminous dual-tone rim",
                checked = config.neonBorder,
                onCheckedChange = { v -> onUpdateConfig { it.copy(neonBorder = v) } },
                demo = { BeforeAfterDemo(before = base.copy(neonBorder = false), after = base.copy(neonBorder = true)) }
            )

            FeatureToggleTile(
                title = if (s.isHindi) "मिरर / फ्लिप (कार विंडशील्ड HUD)" else "Mirror / Flip (Car Windshield HUD)",
                subtitle = if (s.isHindi) "टेक्स्ट को उल्टा करता है ताकि कार के शीशे पर सीधा दिखे"
                else "Flips text horizontally so windshield reflections read forward",
                checked = config.mirrorHorizontal,
                onCheckedChange = { v -> onUpdateConfig { it.copy(mirrorHorizontal = v) } },
                demo = {
                    val hud = base.copy(text = "HUD")
                    BeforeAfterDemo(before = hud.copy(mirrorHorizontal = false), after = hud.copy(mirrorHorizontal = true))
                }
            )

            FeatureToggleTile(
                title = if (s.isHindi) "बड़े अक्षर (UPPERCASE)" else "UPPERCASE Text",
                subtitle = if (s.isHindi) "दूर से पढ़ने के लिए सभी अक्षर कैपिटल करता है"
                else "Forces capital letters for maximum distance readability",
                checked = config.allCaps,
                onCheckedChange = { v -> onUpdateConfig { it.copy(allCaps = v) } },
                demo = {
                    val sample = base.copy(text = "Hello")
                    BeforeAfterDemo(before = sample.copy(allCaps = false), after = sample.copy(allCaps = true))
                }
            )
        }
    }

    GlassSectionCard(title = s.proControlsTitle) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FeatureToggleTile(
                title = s.peakBrightnessTitle,
                subtitle = s.peakBrightnessSubtitle,
                checked = config.peakBrightness30s,
                onCheckedChange = { v -> onUpdateConfig { it.copy(peakBrightness30s = v) } },
                demo = {
                    IconDemoPanel(
                        icon = Icons.Default.Bolt,
                        tint = Color(0xFFFFD60A),
                        caption = if (s.isHindi) "30s मैक्सिमम हार्डवेयर व HDR पीक ब्राइटनेस" else "30s Max Hardware & HDR Peak Brightness"
                    )
                }
            )

            FeatureToggleTile(
                title = if (s.isHindi) "OLED ट्रू-ब्लैक बैटरी सेवर" else "OLED True-Black Battery Saver",
                subtitle = if (s.isHindi) "ब्लैक पिक्सेल बंद करके बैटरी की बचत करता है"
                else "Turns off black pixels on OLED screens for longer display life",
                checked = config.oledBatterySaver,
                onCheckedChange = { v -> onUpdateConfig { it.copy(oledBatterySaver = v) } },
                demo = {
                    val tinted = base.copy(backgroundColorArgb = 0xFF1E293BL)
                    BeforeAfterDemo(
                        before = tinted.copy(oledBatterySaver = false),
                        after = tinted.copy(oledBatterySaver = true),
                        beforeLabel = "NORMAL",
                        afterLabel = "TRUE BLACK"
                    )
                }
            )

            FeatureToggleTile(
                title = if (s.isHindi) "फुल स्क्रीन में टच-लॉक" else "Touch-Lock in Full Screen",
                subtitle = if (s.isHindi) "भीड़ या कार में गलती से टच होने से बचाता है"
                else "Blocks accidental taps in crowds (long-press anywhere to unlock)",
                checked = config.touchLockInFullScreen,
                onCheckedChange = { v -> onUpdateConfig { it.copy(touchLockInFullScreen = v) } },
                demo = {
                    IconDemoPanel(
                        icon = Icons.Default.Lock,
                        tint = MaterialTheme.colorScheme.tertiary,
                        caption = if (s.isHindi) "अनलॉक करने के लिए कहीं भी दबाए रखें" else "Long-press anywhere to unlock"
                    )
                }
            )

            FeatureToggleTile(
                title = if (s.isHindi) "स्क्रीन हमेशा ऑन रखें" else "Keep Screen Awake",
                subtitle = if (s.isHindi) "बोर्ड दिखाते समय फोन लॉक नहीं होगा"
                else "Prevents phone from sleeping while showing your board",
                checked = config.keepScreenOn,
                onCheckedChange = { v -> onUpdateConfig { it.copy(keepScreenOn = v) } },
                demo = {
                    IconDemoPanel(
                        icon = Icons.Default.Visibility,
                        tint = MaterialTheme.colorScheme.primary,
                        caption = if (s.isHindi) "फुल स्क्रीन में स्क्रीन हमेशा चालू रहेगी" else "Screen stays lit while full-screen is open"
                    )
                }
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = s.orientationTitle,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = s.smartAutoRotateTitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ScreenOrientationMode.entries) { mode ->
                    FilterChip(
                        selected = config.orientationMode == mode,
                        onClick = { onUpdateConfig { it.copy(orientationMode = mode) } },
                        label = { Text(mode.displayLabel(s.isHindi)) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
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
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(s.resetStyle)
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
    val glass = LocalGlassTokens.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(glass.pillFill)
            .border(1.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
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
private fun GlassSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glassPanel(shape = RoundedCornerShape(22.dp))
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
