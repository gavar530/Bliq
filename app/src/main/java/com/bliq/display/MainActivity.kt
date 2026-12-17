package com.bliq.display

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bliq.display.model.ScreenOrientationMode
import com.bliq.display.ui.BliqViewModel
import com.bliq.display.ui.i18n.LocalBliqStrings
import com.bliq.display.ui.i18n.stringsFor
import com.bliq.display.ui.screens.EditorScreen
import com.bliq.display.ui.screens.FullScreenDisplay
import com.bliq.display.ui.theme.BliqTheme

class MainActivity : ComponentActivity() {

    private val viewModel: BliqViewModel by viewModels {
        BliqViewModel.Factory((application as BliqApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val config by viewModel.config.collectAsStateWithLifecycle()
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val language by viewModel.language.collectAsStateWithLifecycle()
            val history by viewModel.history.collectAsStateWithLifecycle()
            val aiSuggestions by viewModel.aiSuggestions.collectAsStateWithLifecycle()
            val pendingEncryptedImport by viewModel.pendingEncryptedImport.collectAsStateWithLifecycle()
            val isFullScreen by viewModel.isFullScreen.collectAsStateWithLifecycle()
            val onboardingSeen by viewModel.onboardingSeen.collectAsStateWithLifecycle()

            CompositionLocalProvider(LocalBliqStrings provides stringsFor(language)) {
                BliqTheme(themeMode = themeMode) {
                    if (isFullScreen) {
                        FullScreenDisplay(
                            config = config,
                            onToggleMirror = {
                                viewModel.updateConfig { it.copy(mirrorHorizontal = !it.mirrorHorizontal) }
                            },
                            onCycleOrientation = {
                                viewModel.updateConfig { current ->
                                    val next = when (current.orientationMode) {
                                        ScreenOrientationMode.SMART -> ScreenOrientationMode.LANDSCAPE
                                        ScreenOrientationMode.LANDSCAPE -> ScreenOrientationMode.PORTRAIT
                                        ScreenOrientationMode.PORTRAIT -> ScreenOrientationMode.AUTO
                                        ScreenOrientationMode.AUTO -> ScreenOrientationMode.SMART
                                    }
                                    current.copy(orientationMode = next)
                                }
                            },
                            onSpeedChange = { speed ->
                                viewModel.updateConfig { it.copy(animationSpeed = speed) }
                            },
                            onExit = viewModel::exitFullScreen
                        )
                    } else {
                        EditorScreen(
                            config = config,
                            themeMode = themeMode,
                            language = language,
                            history = history,
                            aiSuggestions = aiSuggestions,
                            pendingEncryptedImport = pendingEncryptedImport,
                            onboardingSeen = onboardingSeen,
                            onOnboardingDone = viewModel::markOnboardingSeen,
                            onToggleTheme = viewModel::toggleTheme,
                            onToggleLanguage = viewModel::toggleLanguage,
                            messages = viewModel.messages,
                            onTextChange = viewModel::updateText,
                            onUpdateConfig = viewModel::updateConfig,
                            onApplyAiSuggestion = viewModel::applyAiSuggestion,
                            onSaveHistory = viewModel::saveCurrentToHistory,
                            onLaunchFullScreen = viewModel::launchFullScreen,
                            onApplyHistory = viewModel::applyHistoryItem,
                            onTogglePin = viewModel::togglePin,
                            onDeleteHistory = viewModel::deleteHistoryItem,
                            onUndoDeleteHistory = viewModel::undoDeleteHistory,
                            onClearUnpinnedHistory = viewModel::clearUnpinnedHistory,
                            onExportHistory = { uri, passphrase ->
                                viewModel.exportHistory(contentResolver, uri, passphrase)
                            },
                            onImportHistory = { uri -> viewModel.importHistory(contentResolver, uri) },
                            onUnlockEncryptedImport = viewModel::unlockAndImportEncrypted,
                            onDismissEncryptedImport = viewModel::dismissPendingEncryptedImport
                        )
                    }
                }
            }
        }
    }

    override fun onStop() {
        viewModel.flushPendingWork()
        super.onStop()
    }
}
