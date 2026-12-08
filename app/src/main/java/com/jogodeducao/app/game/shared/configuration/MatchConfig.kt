package com.jogodeducao.app.game.shared.configuration

/**
 * Configurações gerais de uma partida local, definidas antes do início.
 */
data class MatchConfig(
    val playerNames: List<String> = emptyList(),
    val playerPhotos: Map<String, String> = emptyMap(),
    val randomRolesMode: Boolean = true,
    val enabledRoleIds: Set<String> = emptySet(),
    val manualRoleCounts: Map<String, Int> = emptyMap(),
    val revealRoleOnDeath: Boolean = true,
    val noFirstNightDeaths: Boolean = false,
    val draculaCanConvert: Boolean = true,
    val allowSkipVote: Boolean = true,
    val hideVoteCounts: Boolean = false,
    val discussionSeconds: Int = 90,
    val soundEnabled: Boolean = true,
    val ghostVoteEnabled: Boolean = true
)
