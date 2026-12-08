package com.jogodeducao.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Jogador salvo localmente na Biblioteca de Jogadores (Room / SQLite).
 */
@Entity(
    tableName = "saved_players",
    indices = [Index(value = ["name"], unique = true)]
)
data class SavedPlayerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val photoUri: String? = null
)
