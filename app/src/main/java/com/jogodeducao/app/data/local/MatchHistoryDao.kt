package com.jogodeducao.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchHistoryDao {

    @Query("SELECT * FROM match_history ORDER BY playedAtMillis DESC LIMIT 50")
    fun observeRecent(): Flow<List<MatchHistoryEntity>>

    @Insert
    suspend fun insert(entry: MatchHistoryEntity)

    @Query("DELETE FROM match_history")
    suspend fun clearAll()
}
