package com.bliq.display.ui

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.bliq.display.data.BliqRepository
import com.bliq.display.data.HistoryBackup
import com.bliq.display.data.db.HistoryEntity
import com.bliq.display.model.DisplayConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BliqViewModel(
    private val repository: BliqRepository
) : ViewModel() {

    private val _config = MutableStateFlow(DisplayConfig())
    val config: StateFlow<DisplayConfig> = _config.asStateFlow()

    private val _isFullScreen = MutableStateFlow(false)
    val isFullScreen: StateFlow<Boolean> = _isFullScreen.asStateFlow()

    /** One-shot messages for the UI (snackbars), e.g. backup results. */
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val history: StateFlow<List<HistoryEntity>> = repository.historyFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    private var saveConfigJob: Job? = null
    private var autoHistoryJob: Job? = null

    // Set as soon as the user changes anything, so late-loading saved settings never overwrite it.
    @Volatile
    private var userHasEdited = false

    init {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { repository.savedConfigFlow.first() }
                .onSuccess { saved ->
                    if (!userHasEdited) _config.value = saved.sanitized()
                }
        }
    }

    fun updateConfig(transform: (DisplayConfig) -> DisplayConfig) {
        userHasEdited = true
        val updated = transform(_config.value).sanitized()
        _config.value = updated
        schedulePersist(updated)
    }

    fun updateText(newText: String) {
        val safeText = newText.take(DisplayConfig.MAX_TEXT_LENGTH)
        updateConfig { it.copy(text = safeText) }

        // Auto-save typed text to history after the user pauses typing for 2.5 seconds
        autoHistoryJob?.cancel()
        if (safeText.isNotBlank()) {
            autoHistoryJob = viewModelScope.launch(Dispatchers.IO) {
                delay(2_500L)
                runCatching { repository.recordHistoryIfValid(_config.value) }
            }
        }
    }

    /**
     * Called when the app leaves the foreground: writes the latest settings and text to disk right
     * away, so nothing typed in the last moments can be lost (even if the system closes the app).
     */
    fun flushPendingWork() {
        saveConfigJob?.cancel()
        autoHistoryJob?.cancel()
        if (userHasEdited) {
            repository.persistNow(_config.value)
        }
    }

    fun launchFullScreen() {
        val current = _config.value
        if (current.text.isNotBlank()) {
            viewModelScope.launch(Dispatchers.IO) {
                runCatching { repository.recordHistoryIfValid(current) }
            }
        }
        _isFullScreen.value = true
    }

    fun exitFullScreen() {
        _isFullScreen.value = false
    }

    fun saveCurrentToHistory() {
        val current = _config.value
        if (current.text.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { repository.recordHistoryIfValid(current) }
        }
    }

    fun applyHistoryItem(item: HistoryEntity) {
        userHasEdited = true
        // Screen options (keep awake) are device preferences, not part of a saved design.
        val restored = item.toDisplayConfig().copy(keepScreenOn = _config.value.keepScreenOn)
        _config.value = restored
        schedulePersist(restored)
    }

    fun togglePin(item: HistoryEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { repository.setPinned(item.id, !item.isPinned) }
        }
    }

    fun deleteHistoryItem(item: HistoryEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { repository.deleteHistoryItem(item.id) }
        }
    }

    fun undoDeleteHistory(item: HistoryEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { repository.restoreDeletedHistory(item) }
        }
    }

    fun clearUnpinnedHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { repository.clearUnpinnedHistory() }
        }
    }

    fun exportHistory(resolver: ContentResolver, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = runCatching {
                val json = repository.exportHistoryJson()
                val stream = resolver.openOutputStream(uri, "wt")
                    ?: error("Could not open the file")
                stream.use { it.write(json.toByteArray(Charsets.UTF_8)) }
            }
            _messages.tryEmit(
                if (result.isSuccess) "History exported" else "Export failed. Please try again."
            )
        }
    }

    fun importHistory(resolver: ContentResolver, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = runCatching {
                val stream = resolver.openInputStream(uri) ?: error("Could not open the file")
                val json = stream.use { HistoryBackup.readLimited(it) }
                repository.importHistoryJson(json)
            }
            val message = result.fold(
                onSuccess = { added ->
                    if (added == 0) "Nothing new to import" else "Imported $added item(s)"
                },
                onFailure = { "Import failed: this is not a valid Bliq history file" }
            )
            _messages.tryEmit(message)
        }
    }

    private fun schedulePersist(config: DisplayConfig) {
        saveConfigJob?.cancel()
        saveConfigJob = viewModelScope.launch(Dispatchers.IO) {
            delay(350L)
            runCatching { repository.persistConfig(config) }
        }
    }

    class Factory(private val repository: BliqRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(BliqViewModel::class.java)) {
                "Unknown ViewModel class: ${modelClass.name}"
            }
            return BliqViewModel(repository) as T
        }
    }
}
