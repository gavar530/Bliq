package com.bliq.display.data

import com.bliq.display.data.db.HistoryDao
import com.bliq.display.data.db.HistoryEntity
import com.bliq.display.data.prefs.BliqPreferences
import com.bliq.display.model.DisplayConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class BliqRepository(
    private val historyDao: HistoryDao,
    private val preferences: BliqPreferences
) {
    val historyFlow: Flow<List<HistoryEntity>> = historyDao.observeAll()
    val savedConfigFlow: Flow<DisplayConfig> = preferences.savedConfig

    // Not tied to any screen, so a last-second save still completes when the user leaves the app.
    private val detachedScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    suspend fun persistConfig(config: DisplayConfig) {
        preferences.saveConfig(config)
    }

    /** Saves settings + history immediately (used when the app goes to the background). */
    fun persistNow(config: DisplayConfig) {
        detachedScope.launch {
            runCatching { preferences.saveConfig(config) }
            runCatching { recordHistoryIfValid(config) }
        }
    }

    suspend fun recordHistoryIfValid(config: DisplayConfig) {
        val trimmed = config.text.trim()
        if (trimmed.isEmpty()) return

        val latest = historyDao.getLatest()
        val isDuplicateOfLatest = latest != null &&
            latest.text == trimmed &&
            latest.textColorArgb == config.textColorArgb &&
            latest.backgroundColorArgb == config.backgroundColorArgb &&
            latest.animation == config.animation.name &&
            latest.backgroundStyle == config.backgroundStyle.name

        if (!isDuplicateOfLatest) {
            historyDao.insert(
                HistoryEntity.fromConfig(config.copy(text = trimmed))
            )
            historyDao.trimUnpinned(MAX_UNPINNED_HISTORY)
        }
    }

    suspend fun restoreDeletedHistory(entity: HistoryEntity) {
        historyDao.insert(entity.copy(id = 0L))
    }

    suspend fun setPinned(id: Long, pinned: Boolean) {
        historyDao.updatePinned(id, pinned)
    }

    suspend fun deleteHistoryItem(id: Long) {
        historyDao.deleteById(id)
    }

    suspend fun clearUnpinnedHistory() {
        historyDao.clearUnpinned()
    }

    suspend fun exportHistoryJson(): String = HistoryBackup.toJson(historyDao.getAll())

    /** Returns how many new entries were added (existing ones are skipped). */
    suspend fun importHistoryJson(json: String): Int {
        var added = 0
        for (item in HistoryBackup.fromJson(json)) {
            if (historyDao.countExact(item.text, item.createdAtMillis) == 0) {
                historyDao.insert(item.copy(id = 0L))
                added++
            }
        }
        historyDao.trimUnpinned(MAX_UNPINNED_HISTORY)
        return added
    }

    companion object {
        /** Pinned favorites are unlimited; unpinned history keeps the newest 1000 entries. */
        const val MAX_UNPINNED_HISTORY = 1_000
    }
}
