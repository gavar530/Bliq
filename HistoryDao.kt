package com.bliq.display.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {

    @Query("SELECT * FROM display_history ORDER BY isPinned DESC, createdAtMillis DESC")
    fun observeAll(): Flow<List<HistoryEntity>>

    @Query("SELECT * FROM display_history ORDER BY createdAtMillis DESC LIMIT 1")
    suspend fun getLatest(): HistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: HistoryEntity): Long

    @Query("UPDATE display_history SET isPinned = :pinned WHERE id = :id")
    suspend fun updatePinned(id: Long, pinned: Boolean)

    @Query("DELETE FROM display_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM display_history WHERE isPinned = 0")
    suspend fun clearUnpinned()

    @Query("SELECT COUNT(*) FROM display_history")
    suspend fun count(): Int

    @Query("SELECT * FROM display_history ORDER BY createdAtMillis DESC")
    suspend fun getAll(): List<HistoryEntity>

    @Query("SELECT COUNT(*) FROM display_history WHERE text = :text AND createdAtMillis = :createdAtMillis")
    suspend fun countExact(text: String, createdAtMillis: Long): Int

    /** Keeps the newest [keep] unpinned entries; pinned favorites are never removed. */
    @Query(
        "DELETE FROM display_history WHERE isPinned = 0 AND id NOT IN " +
            "(SELECT id FROM display_history WHERE isPinned = 0 ORDER BY createdAtMillis DESC LIMIT :keep)"
    )
    suspend fun trimUnpinned(keep: Int)
}
