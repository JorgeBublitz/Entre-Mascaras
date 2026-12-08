package com.jogodeducao.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedPlayerDao {

    @Query("SELECT * FROM saved_players ORDER BY id ASC")
    fun observeAll(): Flow<List<SavedPlayerEntity>>

    @Query("SELECT COUNT(*) FROM saved_players")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(players: List<SavedPlayerEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(player: SavedPlayerEntity)

    @Query("UPDATE saved_players SET photoUri = :photoUri WHERE LOWER(name) = LOWER(:name)")
    suspend fun updatePhotoByName(name: String, photoUri: String?)

    @Query("DELETE FROM saved_players WHERE id = :id")
    suspend fun deleteById(id: Long)
}
