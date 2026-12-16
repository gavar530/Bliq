package com.bliq.display.data

import com.bliq.display.data.db.HistoryEntity
import com.bliq.display.model.BackgroundStyleType
import com.bliq.display.model.DisplayConfig
import com.bliq.display.model.DisplayFontStyle
import com.bliq.display.model.GradientPreset
import com.bliq.display.model.ScreenOrientationMode
import com.bliq.display.model.TextAnimationType
import com.bliq.display.security.BliqCryptoManager
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.InputStream

/**
 * Offline backup / restore of history via the system file picker (no storage permission needed).
 * Supports both plain JSON (backward-compatible with v1.1) and AES-256-GCM passphrase-encrypted
 * backups for maximum privacy.
 */
object HistoryBackup {
    private const val FORMAT = "bliq-history"
    private const val ENCRYPTED_FORMAT = "bliq-history-encrypted"
    private const val VERSION = 1
    private const val ENCRYPTED_VERSION = 2

    const val MAX_ITEMS = 5_000
    private const val MAX_BYTES = 5 * 1024 * 1024

    fun isEncryptedBackup(rawJson: String): Boolean = runCatching {
        JSONObject(rawJson).optString("format") == ENCRYPTED_FORMAT
    }.getOrDefault(false)

    fun toEncryptedJson(items: List<HistoryEntity>, passphrase: String): String {
        val plain = toJson(items)
        val cipherPayload = BliqCryptoManager.encryptWithPassphrase(plain, passphrase)
        val root = JSONObject()
        root.put("format", ENCRYPTED_FORMAT)
        root.put("version", ENCRYPTED_VERSION)
        root.put("cipher", "AES-256-GCM-PBKDF2")
        root.put("payload", cipherPayload)
        return root.toString(2)
    }

    fun fromEncryptedJson(rawJson: String, passphrase: String): List<HistoryEntity> {
        val root = JSONObject(rawJson)
        require(root.optString("format") == ENCRYPTED_FORMAT) { "Not an encrypted Bliq backup" }
        val payload = root.getString("payload")
        val decrypted = BliqCryptoManager.decryptWithPassphrase(payload, passphrase)
        return fromJson(decrypted)
    }

    fun toJson(items: List<HistoryEntity>): String {
        val array = JSONArray()
        items.forEach { e ->
            val o = JSONObject()
            o.put("text", e.text)
            o.put("textColorArgb", e.textColorArgb)
            o.put("backgroundColorArgb", e.backgroundColorArgb)
            o.put("backgroundStyle", e.backgroundStyle)
            o.put("gradientPreset", e.gradientPreset)
            o.put("animation", e.animation)
            o.put("animationSpeed", e.animationSpeed.toDouble())
            o.put("fontStyle", e.fontStyle)
            o.put("autoFitSize", e.autoFitSize)
            o.put("manualFontSizeSp", e.manualFontSizeSp.toDouble())
            o.put("letterSpacingSp", e.letterSpacingSp.toDouble())
            o.put("neonGlow", e.neonGlow)
            o.put("ledMatrixOverlay", e.ledMatrixOverlay)
            o.put("neonBorder", e.neonBorder)
            o.put("mirrorHorizontal", e.mirrorHorizontal)
            o.put("allCaps", e.allCaps)
            o.put("orientationMode", e.orientationMode)
            o.put("isPinned", e.isPinned)
            o.put("createdAtMillis", e.createdAtMillis)
            array.put(o)
        }
        val root = JSONObject()
        root.put("format", FORMAT)
        root.put("version", VERSION)
        root.put("items", array)
        return root.toString(2)
    }

    fun fromJson(json: String): List<HistoryEntity> {
        val root = JSONObject(json)
        require(root.optString("format") == FORMAT) { "Not a Bliq history file" }
        val array = root.getJSONArray("items")
        val defaults = DisplayConfig()
        val result = ArrayList<HistoryEntity>()
        val count = minOf(array.length(), MAX_ITEMS)
        for (i in 0 until count) {
            val o = array.optJSONObject(i) ?: continue
            val text = o.optString("text", "").take(DisplayConfig.MAX_TEXT_LENGTH)
            if (text.isBlank()) continue

            val config = DisplayConfig(
                text = text,
                textColorArgb = o.argbOr("textColorArgb", defaults.textColorArgb),
                backgroundColorArgb = o.argbOr("backgroundColorArgb", defaults.backgroundColorArgb),
                backgroundStyle = BackgroundStyleType.fromNameSafe(o.optString("backgroundStyle", "")),
                gradientPreset = GradientPreset.fromNameSafe(o.optString("gradientPreset", "")),
                animation = TextAnimationType.fromNameSafe(o.optString("animation", "")),
                animationSpeed = o.floatOr("animationSpeed", defaults.animationSpeed),
                fontStyle = DisplayFontStyle.fromNameSafe(o.optString("fontStyle", "")),
                autoFitSize = o.optBoolean("autoFitSize", defaults.autoFitSize),
                manualFontSizeSp = o.floatOr("manualFontSizeSp", defaults.manualFontSizeSp),
                letterSpacingSp = o.floatOr("letterSpacingSp", defaults.letterSpacingSp),
                neonGlow = o.optBoolean("neonGlow", defaults.neonGlow),
                ledMatrixOverlay = o.optBoolean("ledMatrixOverlay", defaults.ledMatrixOverlay),
                neonBorder = o.optBoolean("neonBorder", defaults.neonBorder),
                mirrorHorizontal = o.optBoolean("mirrorHorizontal", defaults.mirrorHorizontal),
                allCaps = o.optBoolean("allCaps", defaults.allCaps),
                orientationMode = ScreenOrientationMode.fromNameSafe(o.optString("orientationMode", ""))
            )
            val createdAt = o.optLong("createdAtMillis", System.currentTimeMillis())
                .coerceAtLeast(0L)
            result.add(
                HistoryEntity.fromConfig(config, isPinned = o.optBoolean("isPinned", false))
                    .copy(createdAtMillis = createdAt)
            )
        }
        return result
    }

    /** Reads a whole text file but refuses anything bigger than [MAX_BYTES]. */
    fun readLimited(stream: InputStream): String {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(8 * 1024)
        var total = 0
        while (true) {
            val read = stream.read(buffer)
            if (read < 0) break
            total += read
            require(total <= MAX_BYTES) { "File is too large" }
            out.write(buffer, 0, read)
        }
        return out.toString(Charsets.UTF_8.name())
    }

    private fun JSONObject.argbOr(key: String, fallback: Long): Long =
        (optLong(key, fallback) and 0xFFFFFFFFL) or 0xFF000000L

    private fun JSONObject.floatOr(key: String, fallback: Float): Float {
        val value = optDouble(key, fallback.toDouble())
        return if (value.isNaN() || value.isInfinite()) fallback else value.toFloat()
    }
}
