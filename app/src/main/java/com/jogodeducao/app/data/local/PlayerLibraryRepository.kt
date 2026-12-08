package com.jogodeducao.app.data.local

import android.content.Context
import kotlinx.coroutines.flow.Flow

/**
 * Repositório da Biblioteca de Jogadores offline (Room/SQLite).
 * Faz o pré-cadastro inicial dos 6 jogadores padrão na primeira execução.
 */
class PlayerLibraryRepository(private val context: Context) {

    private val dao = AppDatabase.getInstance(context).savedPlayerDao()
    private val historyDao = AppDatabase.getInstance(context).matchHistoryDao()
    private val prefs = context.getSharedPreferences("player_library_prefs", Context.MODE_PRIVATE)

    val playersFlow: Flow<List<SavedPlayerEntity>> = dao.observeAll()
    val historyFlow: Flow<List<MatchHistoryEntity>> = historyDao.observeRecent()

    suspend fun ensureDefaultPlayersSeeded() {
        val alreadySeeded = prefs.getBoolean("default_players_seeded_v1", false)
        if (!alreadySeeded && dao.count() == 0) {
            val defaults = AppDatabase.DEFAULT_LIBRARY_NAMES.map { SavedPlayerEntity(name = it) }
            dao.insertAll(defaults)
        }
        prefs.edit().putBoolean("default_players_seeded_v1", true).apply()
    }

    suspend fun addOrUpdatePlayer(name: String, photoUri: String?) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        dao.insertAll(listOf(SavedPlayerEntity(name = trimmed, photoUri = photoUri)))
        if (photoUri != null) {
            dao.updatePhotoByName(trimmed, photoUri)
        }
    }

    suspend fun updatePhoto(name: String, photoUri: String?) {
        dao.updatePhotoByName(name, photoUri)
    }

    suspend fun deletePlayer(id: Long) {
        dao.deleteById(id)
    }

    suspend fun recordMatch(entry: MatchHistoryEntity) {
        historyDao.insert(entry)
    }

    suspend fun clearHistory() {
        historyDao.clearAll()
    }
}
