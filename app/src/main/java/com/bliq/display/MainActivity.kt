package com.bliq.display

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bliq.display.model.ScreenOrientationMode
import com.bliq.display.ui.BliqViewModel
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
            BliqTheme {
                val config by viewModel.config.collectAsStateWithLifecycle()
                val history by viewModel.history.collectAsStateWithLifecycle()
                val isFullScreen by viewModel.isFullScreen.collectAsStateWithLifecycle()

                if (isFullScreen) {
                    FullScreenDisplay(
                        config = config,
                        onToggleMirror = {
                            viewModel.updateConfig { it.copy(mirrorHorizontal = !it.mirrorHorizontal) }
                        },
                        onCycleOrientation = {
                            viewModel.updateConfig { current ->
                                val next = when (current.orientationMode) {
                                    ScreenOrientationMode.LANDSCAPE -> ScreenOrientationMode.PORTRAIT
                                    ScreenOrientationMode.PORTRAIT -> ScreenOrientationMode.AUTO
                                    ScreenOrientationMode.AUTO -> ScreenOrientationMode.LANDSCAPE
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
                        history = history,
                        messages = viewModel.messages,
                        onTextChange = viewModel::updateText,
                        onUpdateConfig = viewModel::updateConfig,
                        onSaveHistory = viewModel::saveCurrentToHistory,
                        onLaunchFullScreen = viewModel::launchFullScreen,
                        onApplyHistory = viewModel::applyHistoryItem,
                        onTogglePin = viewModel::togglePin,
                        onDeleteHistory = viewModel::deleteHistoryItem,
                        onUndoDeleteHistory = viewModel::undoDeleteHistory,
                        onClearUnpinnedHistory = viewModel::clearUnpinnedHistory,
                        onExportHistory = { uri -> viewModel.exportHistory(contentResolver, uri) },
                        onImportHistory = { uri -> viewModel.importHistory(contentResolver, uri) }
                    )
                }
            }
        }
    }

    override fun onStop() {
        // Save everything the moment the app leaves the screen (home button, call, app switch...).
        viewModel.flushPendingWork()
        super.onStop()
    }
}
