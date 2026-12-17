package com.bliq.display.data

import com.bliq.display.data.db.HistoryDao
import com.bliq.display.data.db.HistoryEntity
import com.bliq.display.data.prefs.BliqPreferences
import com.bliq.display.model.DisplayConfig
import com.bliq.display.security.BliqCryptoManager
import com.bliq.display.ui.i18n.AppLanguage
import com.bliq.display.ui.theme.AppThemeMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class BliqRepository(
    private val historyDao: HistoryDao,
    private val preferences: BliqPreferences
) {
    /** Emits transparently decrypted history items for the UI while Room stores AES-256-GCM ciphertext. */
    val historyFlow: Flow<List<HistoryEntity>> = historyDao.observeAll()
        .map { list -> list.mapNotNull { it.decrypted() } }

    val savedConfigFlow: Flow<DisplayConfig> = preferences.savedConfig

    val onboardingSeenFlow: Flow<Boolean> = preferences.onboardingSeen

    val themeModeFlow: Flow<AppThemeMode> = preferences.themeMode

    val languageFlow: Flow<AppLanguage> = preferences.language

    suspend fun markOnboardingSeen() {
        preferences.markOnboardingSeen()
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        preferences.setThemeMode(mode)
    }

    suspend fun setLanguage(lang: AppLanguage) {
        preferences.setLanguage(lang)
    }

    /** Rows that cannot be decrypted (key lost) are skipped instead of showing blank entries. */
    private fun HistoryEntity.decrypted(): HistoryEntity? {
        val plain = BliqCryptoManager.decryptLocalOrNull(text)
        return if (plain.isNullOrBlank()) null else copy(text = plain)
    }

    private val detachedScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    suspend fun persistConfig(config: DisplayConfig) {
        preferences.saveConfig(config)
    }

    fun persistNow(config: DisplayConfig) {
        detachedScope.launch {
            runCatching { preferences.saveConfig(config) }
            runCatching { recordHistoryIfValid(config) }
        }
    }

    suspend fun recordHistoryIfValid(config: DisplayConfig) {
        val trimmed = config.text.trim()
        if (trimmed.isEmpty()) return

        val latestRaw = historyDao.getLatest()
        val latestText = latestRaw?.let { BliqCryptoManager.decryptLocalOrNull(it.text) }
        val isDuplicateOfLatest = latestRaw != null &&
            latestText == trimmed &&
            latestRaw.textColorArgb == config.textColorArgb &&
            latestRaw.backgroundColorArgb == config.backgroundColorArgb &&
            latestRaw.animation == config.animation.name &&
            latestRaw.backgroundStyle == config.backgroundStyle.name

        if (!isDuplicateOfLatest) {
            val plainEntity = HistoryEntity.fromConfig(config.copy(text = trimmed))
            val encryptedEntity = plainEntity.copy(
                text = BliqCryptoManager.encryptLocal(plainEntity.text)
            )
            historyDao.insert(encryptedEntity)
            historyDao.trimUnpinned(MAX_UNPINNED_HISTORY)
        }
    }

    suspend fun restoreDeletedHistory(entity: HistoryEntity) {
        val encrypted = entity.copy(
            id = 0L,
            text = BliqCryptoManager.encryptLocal(entity.text)
        )
        historyDao.insert(encrypted)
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

    suspend fun exportHistoryJson(passphrase: String? = null): String {
        val decrypted = historyDao.getAll().mapNotNull { it.decrypted() }
        return if (!passphrase.isNullOrBlank()) {
            HistoryBackup.toEncryptedJson(decrypted, passphrase)
        } else {
            HistoryBackup.toJson(decrypted)
        }
    }

    suspend fun importHistoryJson(rawJson: String, passphrase: String? = null): Int {
        val parsed = if (HistoryBackup.isEncryptedBackup(rawJson)) {
            require(!passphrase.isNullOrBlank()) { "Passphrase required" }
            HistoryBackup.fromEncryptedJson(rawJson, passphrase)
        } else {
            HistoryBackup.fromJson(rawJson)
        }

        val existingKeys = historyDao.getAll()
            .mapNotNull { row ->
                BliqCryptoManager.decryptLocalOrNull(row.text)?.let { it to row.createdAtMillis }
            }
            .toHashSet()

        var added = 0
        for (item in parsed) {
            val key = item.text to item.createdAtMillis
            if (key !in existingKeys) {
                historyDao.insert(
                    item.copy(
                        id = 0L,
                        text = BliqCryptoManager.encryptLocal(item.text)
                    )
                )
                existingKeys.add(key)
                added++
            }
        }
        historyDao.trimUnpinned(MAX_UNPINNED_HISTORY)
        return added
    }

    companion object {
        const val MAX_UNPINNED_HISTORY = 1_000
    }
}
