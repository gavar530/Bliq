package com.bliq.display.ui

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.bliq.display.ai.AiSuggestion
import com.bliq.display.ai.OfflineBliqAssistant
import com.bliq.display.data.BliqRepository
import com.bliq.display.data.HistoryBackup
import com.bliq.display.data.db.HistoryEntity
import com.bliq.display.model.DisplayConfig
import com.bliq.display.ui.i18n.AppLanguage
import com.bliq.display.ui.theme.AppThemeMode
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
import kotlinx.coroutines.flow.combine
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

    private val _themeMode = MutableStateFlow(AppThemeMode.DARK)
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    private val _language = MutableStateFlow(AppLanguage.EN)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _pendingEncryptedImport = MutableStateFlow<String?>(null)
    val pendingEncryptedImport: StateFlow<String?> = _pendingEncryptedImport.asStateFlow()

    /** Real-time offline AI audit suggestions localized to active app language. */
    val aiSuggestions: StateFlow<List<AiSuggestion>> = combine(_config, _language) { cfg, lang ->
        OfflineBliqAssistant.analyzeConfig(cfg, isHindi = lang == AppLanguage.HI)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList()
    )

    private val _onboardingSeen = MutableStateFlow<Boolean?>(null)
    val onboardingSeen: StateFlow<Boolean?> = _onboardingSeen.asStateFlow()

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

    @Volatile
    private var userHasEdited = false

    init {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { repository.savedConfigFlow.first() }
                .onSuccess { saved ->
                    if (!userHasEdited) _config.value = saved.sanitized()
                }
        }
        viewModelScope.launch(Dispatchers.IO) {
            _onboardingSeen.value = runCatching { repository.onboardingSeenFlow.first() }
                .getOrDefault(true)
        }
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { repository.themeModeFlow.first() }
                .onSuccess { _themeMode.value = it }
        }
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { repository.languageFlow.first() }
                .onSuccess { _language.value = it }
        }
    }

    fun toggleTheme() {
        val next = if (_themeMode.value == AppThemeMode.DARK) AppThemeMode.LIGHT else AppThemeMode.DARK
        _themeMode.value = next
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { repository.setThemeMode(next) }
        }
    }

    fun toggleLanguage() {
        val next = if (_language.value == AppLanguage.EN) AppLanguage.HI else AppLanguage.EN
        _language.value = next
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { repository.setLanguage(next) }
        }
    }

    fun markOnboardingSeen() {
        _onboardingSeen.value = true
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { repository.markOnboardingSeen() }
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

        autoHistoryJob?.cancel()
        if (safeText.isNotBlank()) {
            autoHistoryJob = viewModelScope.launch(Dispatchers.IO) {
                delay(2_500L)
                runCatching { repository.recordHistoryIfValid(_config.value) }
            }
        }
    }

    fun applyAiSuggestion(suggestion: AiSuggestion) {
        updateConfig(suggestion.transform)
        val prefix = if (_language.value == AppLanguage.HI) "लागू हुआ: " else "Applied: "
        _messages.tryEmit("$prefix${suggestion.title}")
    }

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
        val restored = item.toDisplayConfig().copy(
            keepScreenOn = _config.value.keepScreenOn,
            touchLockInFullScreen = _config.value.touchLockInFullScreen,
            oledBatterySaver = _config.value.oledBatterySaver,
            peakBrightness30s = _config.value.peakBrightness30s
        )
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

    fun exportHistory(resolver: ContentResolver, uri: Uri, passphrase: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = runCatching {
                val json = repository.exportHistoryJson(passphrase)
                val stream = resolver.openOutputStream(uri, "wt")
                    ?: error("Could not open the file")
                stream.use { it.write(json.toByteArray(Charsets.UTF_8)) }
            }
            val label = if (!passphrase.isNullOrBlank()) "Encrypted backup exported" else "History exported"
            _messages.tryEmit(
                if (result.isSuccess) label else "Export failed. Please try again."
            )
        }
    }

    fun importHistory(resolver: ContentResolver, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val rawResult = runCatching {
                val stream = resolver.openInputStream(uri) ?: error("Could not open the file")
                stream.use { HistoryBackup.readLimited(it) }
            }
            val rawJson = rawResult.getOrNull()
            if (rawJson == null) {
                _messages.tryEmit("Import failed: could not read file")
                return@launch
            }
            if (HistoryBackup.isEncryptedBackup(rawJson)) {
                _pendingEncryptedImport.value = rawJson
                return@launch
            }
            val result = runCatching { repository.importHistoryJson(rawJson, null) }
            val message = result.fold(
                onSuccess = { added ->
                    if (added == 0) "Nothing new to import" else "Imported $added item(s)"
                },
                onFailure = { "Import failed: not a valid Bliq history file" }
            )
            _messages.tryEmit(message)
        }
    }

    fun unlockAndImportEncrypted(passphrase: String) {
        val raw = _pendingEncryptedImport.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val result = runCatching { repository.importHistoryJson(raw, passphrase) }
            result.fold(
                onSuccess = { added ->
                    _pendingEncryptedImport.value = null
                    _messages.tryEmit(
                        if (added == 0) "Unlocked • Nothing new to import" else "Unlocked & imported $added item(s)"
                    )
                },
                onFailure = {
                    _messages.tryEmit("Wrong passphrase or corrupted encrypted backup")
                }
            )
        }
    }

    fun dismissPendingEncryptedImport() {
        _pendingEncryptedImport.value = null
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
