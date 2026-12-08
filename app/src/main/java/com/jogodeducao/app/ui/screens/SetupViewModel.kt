package com.jogodeducao.app.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jogodeducao.app.data.local.MatchHistoryEntity
import com.jogodeducao.app.data.local.PlayerLibraryRepository
import com.jogodeducao.app.data.local.SavedPlayerEntity
import com.jogodeducao.app.game.shared.configuration.MatchConfig
import com.jogodeducao.app.game.themes.dracula.DraculaTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SetupStep {
    HOME,
    LIBRARY,
    SCOREBOARD,
    THEME,
    PLAYERS,
    ROLES,
    SETTINGS
}

data class SetupUiState(
    val step: SetupStep = SetupStep.HOME,
    val libraryPlayers: List<SavedPlayerEntity> = emptyList(),
    val matchHistory: List<MatchHistoryEntity> = emptyList(),
    val config: MatchConfig = MatchConfig(
        enabledRoleIds = DraculaTheme.allRoles.map { it.id }.toSet(),
        manualRoleCounts = mapOf(
            DraculaTheme.dracula.id to 1,
            DraculaTheme.oraculoDaLua.id to 1,
            DraculaTheme.alquimista.id to 1,
            DraculaTheme.campones.id to 2
        )
    ),
    val inputError: String? = null
)

/**
 * ViewModel do pré-jogo e da Biblioteca de Jogadores offline (Room/SQLite).
 */
class SetupViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PlayerLibraryRepository(application)

    private val _uiState = MutableStateFlow(SetupUiState())
    val uiState: StateFlow<SetupUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureDefaultPlayersSeeded()
            repository.playersFlow.collect { saved ->
                _uiState.update { it.copy(libraryPlayers = saved) }
            }
        }
        viewModelScope.launch {
            repository.historyFlow.collect { history ->
                _uiState.update { it.copy(matchHistory = history) }
            }
        }
    }

    fun recordMatchResult(state: MatchUiState) {
        val winner = state.winner ?: return
        val winnerNames = state.players
            .filter { it.role.faction == winner }
            .joinToString(",") { it.name }
        viewModelScope.launch {
            repository.recordMatch(
                MatchHistoryEntity(
                    playedAtMillis = System.currentTimeMillis(),
                    winnerFaction = winner.displayName,
                    winReason = state.winReason,
                    rounds = state.round,
                    playerCount = state.players.size,
                    winnerNamesCsv = winnerNames
                )
            )
        }
    }

    fun clearMatchHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun goToStep(step: SetupStep) {
        _uiState.update { it.copy(step = step, inputError = null) }
    }

    fun addPlayer(rawName: String, photoUri: String? = null, saveToLibrary: Boolean = true): Boolean {
        val trimmed = rawName.trim()
        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(inputError = "Digite o nome do jogador.") }
            return false
        }
        val exists = _uiState.value.config.playerNames.any { it.equals(trimmed, ignoreCase = true) }
        if (exists) {
            _uiState.update { it.copy(inputError = "Já existe um jogador com esse nome na partida.") }
            return false
        }
        _uiState.update {
            val updatedPhotos = if (photoUri != null) {
                it.config.playerPhotos + (trimmed to photoUri)
            } else {
                it.config.playerPhotos
            }
            it.copy(
                config = it.config.copy(
                    playerNames = it.config.playerNames + trimmed,
                    playerPhotos = updatedPhotos
                ),
                inputError = null
            )
        }
        if (saveToLibrary) {
            viewModelScope.launch { repository.addOrUpdatePlayer(trimmed, photoUri) }
        }
        return true
    }

    fun addPlayerFromLibrary(saved: SavedPlayerEntity) {
        addPlayer(saved.name, saved.photoUri, saveToLibrary = false)
    }

    fun addAllFromLibrary() {
        _uiState.value.libraryPlayers.forEach { saved ->
            val exists = _uiState.value.config.playerNames.any { it.equals(saved.name, ignoreCase = true) }
            if (!exists) {
                addPlayer(saved.name, saved.photoUri, saveToLibrary = false)
            }
        }
    }

    fun shufflePlayers() {
        _uiState.update { state ->
            val current = state.config.playerNames
            if (current.size <= 1) return@update state
            state.copy(config = state.config.copy(playerNames = current.shuffled()))
        }
    }

    fun clearSelectedPlayers() {
        _uiState.update { state ->
            state.copy(config = state.config.copy(playerNames = emptyList()))
        }
    }

    fun addToLibraryOnly(rawName: String, photoUri: String? = null): Boolean {
        val trimmed = rawName.trim()
        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(inputError = "Digite o nome do jogador.") }
            return false
        }
        val exists = _uiState.value.libraryPlayers.any { it.name.equals(trimmed, ignoreCase = true) }
        if (exists) {
            _uiState.update { it.copy(inputError = "Esse nome já está na biblioteca.") }
            return false
        }
        viewModelScope.launch { repository.addOrUpdatePlayer(trimmed, photoUri) }
        _uiState.update { it.copy(inputError = null) }
        return true
    }

    fun removeFromLibrary(id: Long) {
        viewModelScope.launch { repository.deletePlayer(id) }
    }

    fun updatePlayerPhoto(name: String, photoUri: String?) {
        _uiState.update { state ->
            val updated = if (photoUri != null) {
                state.config.playerPhotos + (name to photoUri)
            } else {
                state.config.playerPhotos - name
            }
            state.copy(config = state.config.copy(playerPhotos = updated))
        }
        viewModelScope.launch { repository.updatePhoto(name, photoUri) }
    }

    fun movePlayer(index: Int, delta: Int) {
        _uiState.update { state ->
            val list = state.config.playerNames.toMutableList()
            val targetIndex = index + delta
            if (index !in list.indices || targetIndex !in list.indices) return@update state
            val item = list.removeAt(index)
            list.add(targetIndex, item)
            state.copy(config = state.config.copy(playerNames = list))
        }
    }

    fun removePlayer(name: String) {
        _uiState.update {
            it.copy(
                config = it.config.copy(
                    playerNames = it.config.playerNames - name,
                    playerPhotos = it.config.playerPhotos - name
                )
            )
        }
    }

    fun setRandomRolesMode(random: Boolean) {
        _uiState.update { it.copy(config = it.config.copy(randomRolesMode = random)) }
    }

    fun enableAllRoles() {
        _uiState.update {
            it.copy(config = it.config.copy(enabledRoleIds = DraculaTheme.allRoles.map { r -> r.id }.toSet()))
        }
    }

    fun enableEssentialRolesOnly() {
        val essentials = setOf(
            DraculaTheme.dracula.id,
            DraculaTheme.criaDeSangue.id,
            DraculaTheme.alquimista.id,
            DraculaTheme.ilusionista.id,
            DraculaTheme.cacadorDeVampiros.id,
            DraculaTheme.oraculoDaLua.id,
            DraculaTheme.campones.id
        )
        _uiState.update { it.copy(config = it.config.copy(enabledRoleIds = essentials)) }
    }

    fun toggleRole(roleId: String) {
        _uiState.update { state ->
            val current = state.config.enabledRoleIds
            val updated = if (roleId in current) current - roleId else current + roleId
            state.copy(config = state.config.copy(enabledRoleIds = updated))
        }
    }

    fun adjustManualCount(roleId: String, delta: Int, maxPerMatch: Int?) {
        _uiState.update { state ->
            val currentMap = state.config.manualRoleCounts.toMutableMap()
            val old = currentMap[roleId] ?: 0
            val next = (old + delta).coerceAtLeast(0).let { v ->
                if (maxPerMatch != null) v.coerceAtMost(maxPerMatch) else v
            }
            currentMap[roleId] = next
            state.copy(config = state.config.copy(manualRoleCounts = currentMap))
        }
    }

    fun setRevealRoleOnDeath(reveal: Boolean) {
        _uiState.update { it.copy(config = it.config.copy(revealRoleOnDeath = reveal)) }
    }

    fun setNoFirstNightDeaths(enabled: Boolean) {
        _uiState.update { it.copy(config = it.config.copy(noFirstNightDeaths = enabled)) }
    }

    fun setDraculaCanConvert(canConvert: Boolean) {
        _uiState.update { it.copy(config = it.config.copy(draculaCanConvert = canConvert)) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        _uiState.update { it.copy(config = it.config.copy(soundEnabled = enabled)) }
    }

    fun setGhostVoteEnabled(enabled: Boolean) {
        _uiState.update { it.copy(config = it.config.copy(ghostVoteEnabled = enabled)) }
    }

    fun setAllowSkipVote(allow: Boolean) {
        _uiState.update { it.copy(config = it.config.copy(allowSkipVote = allow)) }
    }

    fun setHideVoteCounts(hide: Boolean) {
        _uiState.update { it.copy(config = it.config.copy(hideVoteCounts = hide)) }
    }

    fun setDiscussionSeconds(seconds: Int) {
        _uiState.update { it.copy(config = it.config.copy(discussionSeconds = seconds)) }
    }
}
