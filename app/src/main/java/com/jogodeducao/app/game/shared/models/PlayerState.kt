package com.jogodeducao.app.game.shared.models

/**
 * Estado individual de um participante durante uma partida em andamento.
 */
data class PlayerState(
    val id: Int,
    val name: String,
    val role: RoleDefinition,
    val initialRole: RoleDefinition = role,
    val photoUri: String? = null,
    val isAlive: Boolean = true,
    val remainingUses: Int? = role.maxUses,
    val lastTargetId: Int? = null,
    val hasFeraArmor: Boolean = (role.id == "licantropo"),
    val witchHasHealPotion: Boolean = (role.id == "bruxa_grimorio"),
    val witchHasKillPotion: Boolean = (role.id == "bruxa_grimorio"),
    val illusionHasMirror: Boolean = (role.id == "ilusionista"),
    val mimicDisguiseFaction: Faction? = null,
    val avengerTargetId: Int? = null,
    val actionBlockedThisNight: Boolean = false,
    val voteBlockedTomorrow: Boolean = false,
    val isPoisonedPendingDeath: Boolean = false,
    val isOiled: Boolean = false,
    val bountyTargetId: Int? = null,
    val graveTargetId: Int? = null,
    val roleTransitionNotice: String? = null,
    val investigationHistory: List<String> = emptyList(),
    val hasGhostVote: Boolean = true
)

/**
 * Presságios da Lua: eventos góticos exclusivos por rodada a partir da 2ª noite.
 */
enum class MoonOmen(val title: String, val description: String) {
    LUA_SERENA("Lua Serena", "Noite comum na vila. Todas as regras padrão estão ativas."),
    ECLIPSE_DE_SANGUE("Eclipse de Sangue", "Nesta noite, Drácula não pode converter novos vampiros (apenas atacar)."),
    LUA_OCULTA("Lua Oculta", "Na votação de amanhã, a contagem de votos fica secreta até o resultado final."),
    JUIZO_DA_VILA("Juízo da Vila", "Na votação de amanhã, ninguém pode pular o voto!"),
    VENTOS_DA_CRIPTA("Ventos da Cripta", "Na discussão de amanhã, todos ganham +1 minuto extra para debater."),
    NEVOA_DENSA("Névoa Densa", "Na próxima manhã e votação, a função dos eliminados não é revelada."),
    PRESSA_DA_MEIA_NOITE("Pressa da Meia-Noite", "Na discussão de amanhã, o tempo para debater cai pela metade!"),
    LUA_CARMESIM("Lua Carmesim", "Nesta noite, o Alquimista protege contra TODOS os ataques (inclusive Assassinos)."),
    TEMPESTADE_ARCANA("Tempestade Arcana", "Nesta noite, bloqueios de poder (Sineiro e Carmilla) não funcionam."),
    LUA_DA_VERDADE("Lua da Verdade", "Na votação de amanhã, a contagem de votos fica visível em tempo real para todos."),
    LUA_DOS_SUSSURROS("Lua dos Sussurros", "Nesta noite, as investigações sofrem interferência silenciosa sem aviso.")
}

/**
 * Fluxo completo de telas do jogo base (estilo Narrador + Crônicas da Noite).
 */
enum class MatchPhase {
    SETUP,
    MASTER_INTRO,
    ROLE_REVEAL,
    NIGHT_INTRO,
    NIGHT_TURN,
    DAY_INTRO,
    CHRONICLES,
    DISCUSSION,
    VOTING,
    DAY_RESULT,
    GAME_OVER
}
