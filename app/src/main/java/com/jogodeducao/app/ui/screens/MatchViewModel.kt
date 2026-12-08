package com.jogodeducao.app.ui.screens

import androidx.lifecycle.ViewModel
import com.jogodeducao.app.game.engine.phases.NightResolver
import com.jogodeducao.app.game.engine.setup.MatchSetupGenerator
import com.jogodeducao.app.game.engine.setup.SetupResult
import com.jogodeducao.app.game.engine.victory.VictoryChecker
import com.jogodeducao.app.game.shared.configuration.MatchConfig
import com.jogodeducao.app.game.shared.models.ActionTiming
import com.jogodeducao.app.game.shared.models.ChronicleEntry
import com.jogodeducao.app.game.shared.models.ChronicleLevel
import com.jogodeducao.app.game.shared.models.Faction
import com.jogodeducao.app.game.shared.models.MatchPhase
import com.jogodeducao.app.game.shared.models.MoonOmen
import com.jogodeducao.app.game.shared.models.NightAction
import com.jogodeducao.app.game.shared.models.PlayerState
import com.jogodeducao.app.game.themes.dracula.DraculaTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

data class PendingMartyrAlarm(
    val triggerRound: Int,
    val message: String
)

data class DraculaBluff(
    val roleName: String,
    val shownSummary: String
)

data class MatchUiState(
    val phase: MatchPhase = MatchPhase.SETUP,
    val round: Int = 1,
    val config: MatchConfig = MatchConfig(),
    val players: List<PlayerState> = emptyList(),
    val nightQueuePlayerIds: List<Int> = emptyList(),
    val nightQueueIndex: Int = 0,
    val isRoleRevealed: Boolean = false,
    val privateActionResult: String? = null,
    val pendingNightActions: List<NightAction> = emptyList(),
    val deathCauses: Map<Int, String> = emptyMap(),
    val lastNightKilled: List<PlayerState> = emptyList(),
    val lastChronicles: List<ChronicleEntry> = emptyList(),
    val draculaConversionsLeft: Int = 0,
    val draculaBluffs: List<DraculaBluff> = emptyList(),
    val currentMoonOmen: MoonOmen = MoonOmen.LUA_SERENA,
    val pendingMartyrAlarms: List<PendingMartyrAlarm> = emptyList(),
    val divaInterruptAtQueueIndex: Int? = null,
    val nightInterruptedByDiva: Boolean = false,
    val votingQueueIds: List<Int> = emptyList(),
    val votingIndex: Int = 0,
    val votesCast: Map<Int, Int?> = emptyMap(), // voterId -> targetId (null = pulou)
    val votingSniperKilledIds: Set<Int> = emptySet(),
    val votingSniperExposedDeadId: Int? = null,
    val lastLynchedPlayer: PlayerState? = null,
    val dayResultMessage: String = "",
    val winner: Faction? = null,
    val winReason: String = ""
) {
    val currentNightPlayer: PlayerState?
        get() = nightQueuePlayerIds.getOrNull(nightQueueIndex)?.let { id -> players.find { it.id == id } }

    val currentVotingPlayer: PlayerState?
        get() = votingQueueIds.getOrNull(votingIndex)?.let { id -> players.find { it.id == id } }

    val vampireAlliesForCurrentPlayer: List<String>
        get() {
            val current = currentNightPlayer ?: return emptyList()
            val hasVampireMimic = players.any {
                it.isAlive && it.mimicDisguiseFaction == Faction.VAMPIROS
            }
            return when (current.role.faction) {
                Faction.VAMPIROS -> players
                    .filter {
                        it.isAlive && it.id != current.id && (
                            it.role.faction == Faction.VAMPIROS ||
                                it.mimicDisguiseFaction == Faction.VAMPIROS
                            )
                    }
                    .map {
                        val shownRole = when {
                            hasVampireMimic -> "Clã dos Vampiros"
                            it.mimicDisguiseFaction == Faction.VAMPIROS -> "Cria de Sangue"
                            else -> it.role.name
                        }
                        "${it.name} ($shownRole)"
                    }
                Faction.ASSASSINOS -> players
                    .filter {
                        it.isAlive && it.id != current.id && (
                            it.role.faction == Faction.ASSASSINOS ||
                                it.mimicDisguiseFaction == Faction.ASSASSINOS
                            )
                    }
                    .map { "${it.name} (Clã dos Assassinos)" }
                else -> emptyList()
            }
        }
}

/**
 * Orquestra o fluxo completo da partida (Setup -> Mestre -> Noite -> Crônicas -> Discussão -> Votação -> Vitória).
 */
class MatchViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MatchUiState())
    val uiState: StateFlow<MatchUiState> = _uiState.asStateFlow()

    fun startMatch(
        config: MatchConfig,
        random: Random = Random(java.security.SecureRandom().nextLong())
    ): String? {
        return when (val result = MatchSetupGenerator.generate(config, random = random)) {
            is SetupResult.Invalid -> result.reason
            is SetupResult.Valid -> {
                val hasVamps = result.assignments.values.any { it.faction == Faction.VAMPIROS }
                val hasAssassins = result.assignments.values.any { it.faction == Faction.ASSASSINOS }
                val disguiseOptions = buildList {
                    if (hasVamps) add(Faction.VAMPIROS)
                    if (hasAssassins) add(Faction.ASSASSINOS)
                }
                val disguiseQueue = disguiseOptions.shuffled(random).toMutableList()
                val basePlayers = config.playerNames.mapIndexed { index, rawName ->
                    val name = rawName.trim()
                    val role = result.assignments.getValue(name)
                    val isMimicRole = role.id == DraculaTheme.vultoDasMascaras.id
                    val assignedDisguise = if (isMimicRole && disguiseOptions.isNotEmpty()) {
                        if (disguiseQueue.isNotEmpty()) disguiseQueue.removeAt(0) else disguiseOptions.random(random)
                    } else null
                    PlayerState(
                        id = index,
                        name = name,
                        role = role,
                        photoUri = config.playerPhotos[name],
                        mimicDisguiseFaction = assignedDisguise
                    )
                }
                val playerStates = basePlayers.map { player ->
                    if (player.role.id == DraculaTheme.cacadorDeRecompensas.id) {
                        val villageTargets = basePlayers.filter { it.id != player.id && it.role.faction == Faction.VILA }
                        val fallbackTargets = basePlayers.filter { it.id != player.id }
                        val target = (villageTargets.ifEmpty { fallbackTargets }).randomOrNull(random)
                        player.copy(bountyTargetId = target?.id)
                    } else {
                        player
                    }
                }
                val conversions = random.nextInt(0, 2) // 0 ou 1 conversão aleatória por partida, independente de já haver 2+ vampiros
                val hasDracula = playerStates.any { it.role.id == DraculaTheme.dracula.id }
                val bluffs = if (hasDracula) {
                    val assignedRoleIds = playerStates.map { it.role.id }.toSet()
                    val allVilaSpecials = DraculaTheme.allRoles.filter {
                        it.faction == Faction.VILA && it.id != DraculaTheme.campones.id
                    }
                    val outOfPlayPool = allVilaSpecials.filter { role ->
                        role.id !in assignedRoleIds && (!config.randomRolesMode || role.id in config.enabledRoleIds)
                    }.ifEmpty {
                        allVilaSpecials.filter { it.id !in assignedRoleIds }
                    }
                    val bluffCount = random.nextInt(0, 4) // 0 a 3 blefes aleatórios (pode vir sem ajuda)
                    outOfPlayPool.shuffled(random).take(bluffCount).map { bluffRole ->
                        val useFakeSummary = random.nextBoolean()
                        val fakePool = allVilaSpecials.filter { it.id != bluffRole.id }
                        val shown = if (useFakeSummary && fakePool.isNotEmpty()) {
                            fakePool.random(random).summary
                        } else {
                            bluffRole.summary
                        }
                        DraculaBluff(roleName = bluffRole.name, shownSummary = shown)
                    }
                } else {
                    emptyList()
                }

                _uiState.value = MatchUiState(
                    phase = MatchPhase.MASTER_INTRO,
                    round = 1,
                    config = config,
                    players = playerStates,
                    draculaConversionsLeft = conversions,
                    draculaBluffs = bluffs
                )
                null
            }
        }
    }

    fun proceedFromMasterIntro() {
        _uiState.update { state ->
            state.copy(
                phase = MatchPhase.ROLE_REVEAL,
                nightQueuePlayerIds = state.players.filter { it.isAlive }.map { it.id },
                nightQueueIndex = 0,
                isRoleRevealed = false,
                privateActionResult = null
            )
        }
    }

    fun confirmRoleRevealAndAdvance() {
        _uiState.update { state ->
            val nextIndex = state.nightQueueIndex + 1
            if (nextIndex >= state.nightQueuePlayerIds.size) {
                state.copy(
                    phase = MatchPhase.NIGHT_INTRO,
                    nightQueuePlayerIds = emptyList(),
                    nightQueueIndex = 0,
                    isRoleRevealed = false
                )
            } else {
                state.copy(
                    nightQueueIndex = nextIndex,
                    isRoleRevealed = false
                )
            }
        }
    }

    fun startNightPhase() {
        _uiState.update { state ->
            val preVictory = VictoryChecker.checkGeneralVictory(state.players)
            if (preVictory != null) {
                return@update state.copy(
                    winner = preVictory.winner,
                    winReason = preVictory.reason,
                    phase = MatchPhase.GAME_OVER
                )
            }
            val alive = state.players.filter { it.isAlive }
            val anyDead = state.players.any { !it.isAlive }
            val anyRevivableDead = state.players.any { !it.isAlive && it.role.id !in DraculaTheme.nonRevivablePostMortemRoleIds }
            // Na Noite 1 todos passam pelo aparelho para ver sua função;
            // nas noites seguintes, apenas quem tem ação noturna disponível (ou foi bloqueado, para receber o aviso).
            val queue = if (state.round == 1) {
                alive.map { it.id }
            } else {
                val aliveQueue = alive.filter { p ->
                    val isPostMortemOnly = p.role.id == DraculaTheme.morte.id || p.role.id == DraculaTheme.anjo.id
                    val hasNightPower = p.role.timing != ActionTiming.PASSIVO
                    val hasUses = p.remainingUses == null || p.remainingUses > 0
                    val soulForgeAllowed = p.role.id != DraculaTheme.forjadorDeAlmas.id || anyDead
                    val mediumAllowed = p.role.id != DraculaTheme.mediumDoCemiterio.id ||
                        (state.round >= 3 && state.round % 2 == 1 && anyRevivableDead)
                    (!isPostMortemOnly && hasNightPower && hasUses && soulForgeAllowed && mediumAllowed) ||
                        p.actionBlockedThisNight ||
                        p.roleTransitionNotice != null
                }.map { it.id }
                val deadPostMortemQueue = state.players.filter { p ->
                    !p.isAlive &&
                        (p.role.id == DraculaTheme.morte.id || p.role.id == DraculaTheme.anjo.id) &&
                        (p.remainingUses ?: 0) > 0
                }.map { it.id }
                aliveQueue + deadPostMortemQueue
            }

            if (queue.isEmpty()) {
                // Caso raro onde ninguém tem ação noturna após a Noite 1
                state.copy(phase = MatchPhase.DAY_INTRO)
            } else {
                state.copy(
                    phase = MatchPhase.NIGHT_TURN,
                    nightQueuePlayerIds = queue,
                    nightQueueIndex = 0,
                    isRoleRevealed = false,
                    privateActionResult = null,
                    pendingNightActions = emptyList(),
                    divaInterruptAtQueueIndex = null,
                    nightInterruptedByDiva = false
                )
            }
        }
    }

    fun revealNightPlayer() {
        _uiState.update { it.copy(isRoleRevealed = true) }
    }

    fun submitNightAction(action: NightAction?, privateMessage: String? = null) {
        val state = _uiState.value
        val currentId = state.currentNightPlayer?.id
        val updatedActions = if (action != null) state.pendingNightActions + action else state.pendingNightActions
        val updatedPlayers = state.players.map { p ->
            if (p.id == currentId) {
                val newHistory = if (privateMessage != null) {
                    p.investigationHistory + "Noite ${state.round}: ${privateMessage.replace("\n", " ")}"
                } else {
                    p.investigationHistory
                }
                p.copy(roleTransitionNotice = null, investigationHistory = newHistory)
            } else {
                p
            }
        }

        if (privateMessage != null) {
            // Para Oráculo, Vulto, Médium e Forjador: mostra o resultado privado na hora e salva no histórico
            _uiState.update {
                it.copy(
                    players = updatedPlayers,
                    pendingNightActions = updatedActions,
                    privateActionResult = privateMessage
                )
            }
        } else {
            _uiState.update { it.copy(players = updatedPlayers) }
            advanceNightQueue(updatedActions)
        }
    }

    fun confirmPrivateResultAndAdvance() {
        advanceNightQueue(_uiState.value.pendingNightActions)
    }

    private fun isDivaFatallyTargeted(players: List<PlayerState>, actions: List<NightAction>): Boolean {
        val diva = players.find { it.isAlive && it.role.id == DraculaTheme.martirDoSino.id } ?: return false
        val isProtected = actions.any {
            (it is NightAction.AlchemistProtect && it.targetId == diva.id) ||
                (it is NightAction.BodyguardProtect && it.targetId == diva.id) ||
                (it is NightAction.IllusionProtect && it.targetId == diva.id)
        }
        val vampireHealed = actions.any { it is NightAction.WitchHealAllVampires }
        return actions.any { action ->
            when (action) {
                is NightAction.VampireVote -> action.targetId == diva.id && !action.convertInsteadOfKill && !isProtected && !vampireHealed
                is NightAction.AssassinAttack -> action.targetId == diva.id && !isProtected
                is NightAction.ExecutionerAttack -> action.targetId == diva.id && !isProtected
                is NightAction.WitchKill -> action.targetId == diva.id && !isProtected
                is NightAction.RelicAttack -> action.targetId == diva.id && !isProtected
                is NightAction.VampireHunterStake -> action.targetId == diva.id && !isProtected
                is NightAction.ShadowGuesserAttack -> action.targetId == diva.id && action.guessedRoleId == DraculaTheme.martirDoSino.id
                is NightAction.ArsonistIgnite -> diva.isOiled
                else -> false
            }
        }
    }

    private fun advanceNightQueue(actions: List<NightAction>) {
        val state = _uiState.value
        val nextIndex = state.nightQueueIndex + 1
        val preventDeaths = state.round == 1 && state.config.noFirstNightDeaths
        val scheduledInterruptIndex = if (
            state.divaInterruptAtQueueIndex == null &&
            !preventDeaths &&
            nextIndex < state.nightQueuePlayerIds.size &&
            isDivaFatallyTargeted(state.players, actions)
        ) {
            (nextIndex..state.nightQueuePlayerIds.lastIndex).random()
        } else {
            state.divaInterruptAtQueueIndex
        }

        val interruptedByDiva = scheduledInterruptIndex != null && nextIndex >= scheduledInterruptIndex
        if (nextIndex < state.nightQueuePlayerIds.size && !interruptedByDiva) {
            _uiState.update {
                it.copy(
                    nightQueueIndex = nextIndex,
                    isRoleRevealed = false,
                    privateActionResult = null,
                    pendingNightActions = actions,
                    divaInterruptAtQueueIndex = scheduledInterruptIndex
                )
            }
        } else {
            // Resolve a noite deterministicamente (completa ou interrompida pelo eco da Diva)
            val resolution = NightResolver.resolve(
                players = state.players,
                actions = actions,
                existingDeathCauses = state.deathCauses,
                preventDeathsThisNight = preventDeaths,
                moonOmen = state.currentMoonOmen
            )

            if (resolution.immediateWinner != null) {
                _uiState.update {
                    it.copy(
                        players = resolution.updatedPlayers,
                        deathCauses = resolution.deathCauses,
                        lastNightKilled = resolution.killedPlayers,
                        lastChronicles = resolution.chronicles,
                        winner = resolution.immediateWinner,
                        winReason = resolution.immediateWinReason ?: "",
                        phase = MatchPhase.GAME_OVER,
                        isRoleRevealed = false,
                        divaInterruptAtQueueIndex = null,
                        nightInterruptedByDiva = interruptedByDiva
                    )
                }
                return
            }

            val usedConversion = resolution.convertedPlayer != null
            val nextConversionsLeft = if (usedConversion) {
                (state.draculaConversionsLeft - 1).coerceAtLeast(0)
            } else {
                state.draculaConversionsLeft
            }

            // Dispara alarmes da Diva da Ópera: se interrompeu a noite, ecoa na hora; senão pode atrasar 0, 1 ou 2 noites
            val dueAlarms = state.pendingMartyrAlarms.filter { it.triggerRound <= state.round }
            val futureAlarms = state.pendingMartyrAlarms.filter { it.triggerRound > state.round }.toMutableList()
            val finalChronicles = mutableListOf<ChronicleEntry>()
            for (entry in resolution.chronicles) {
                if (entry.message.startsWith("Último eco da Diva da Ópera!")) {
                    val delayRounds = if (interruptedByDiva) 0 else listOf(0, 1, 1, 2).random()
                    if (delayRounds == 0) {
                        finalChronicles.add(entry)
                    } else {
                        futureAlarms.add(PendingMartyrAlarm(triggerRound = state.round + delayRounds, message = entry.message))
                    }
                } else {
                    finalChronicles.add(entry)
                }
            }
            dueAlarms.forEach { alarm ->
                finalChronicles.add(ChronicleEntry(ChronicleLevel.FATO_CONFIRMADO, alarm.message))
            }

            _uiState.update {
                it.copy(
                    players = resolution.updatedPlayers,
                    deathCauses = resolution.deathCauses,
                    lastNightKilled = resolution.killedPlayers,
                    lastChronicles = finalChronicles,
                    pendingMartyrAlarms = futureAlarms,
                    draculaConversionsLeft = nextConversionsLeft,
                    phase = MatchPhase.DAY_INTRO,
                    isRoleRevealed = false,
                    privateActionResult = null,
                    divaInterruptAtQueueIndex = null,
                    nightInterruptedByDiva = interruptedByDiva
                )
            }
        }
    }

    fun proceedFromDayIntro() {
        _uiState.update { it.copy(phase = MatchPhase.CHRONICLES) }
    }

    fun proceedFromChronicles() {
        val state = _uiState.value
        val victory = VictoryChecker.checkGeneralVictory(state.players)
        if (victory != null) {
            _uiState.update {
                it.copy(
                    winner = victory.winner,
                    winReason = victory.reason,
                    phase = MatchPhase.GAME_OVER
                )
            }
        } else {
            _uiState.update { it.copy(phase = MatchPhase.DISCUSSION) }
        }
    }

    fun startVoting() {
        _uiState.update { state ->
            val voterIds = state.players
                .filter { it.isAlive || (state.config.ghostVoteEnabled && it.hasGhostVote) }
                .map { it.id }
            state.copy(
                phase = MatchPhase.VOTING,
                votingQueueIds = voterIds,
                votingIndex = 0,
                votesCast = emptyMap(),
                votingSniperKilledIds = emptySet(),
                votingSniperExposedDeadId = null
            )
        }
    }

    fun castShadowVoteShot(targetId: Int, guessedRoleId: String) {
        val state = _uiState.value
        val shooter = state.currentVotingPlayer ?: return
        if (shooter.role.id != DraculaTheme.adivinhoSombrio.id || (shooter.remainingUses ?: 0) <= 0) return
        val target = state.players.find { it.id == targetId && it.isAlive } ?: return
        val nextUses = ((shooter.remainingUses ?: 1) - 1).coerceAtLeast(0)

        if (target.role.id == guessedRoleId) {
            val updatedPlayers = state.players.map { p ->
                when (p.id) {
                    shooter.id -> p.copy(remainingUses = nextUses)
                    target.id -> p.copy(isAlive = false, isOiled = false)
                    else -> p
                }
            }
            _uiState.update {
                it.copy(
                    players = updatedPlayers,
                    deathCauses = it.deathCauses + (target.id to "Abatido na votação pelo Adivinho Sombrio"),
                    votesCast = it.votesCast - target.id,
                    votingSniperKilledIds = it.votingSniperKilledIds + target.id
                )
            }
        } else {
            val updatedPlayers = state.players.map { p ->
                if (p.id == shooter.id) p.copy(isAlive = false, remainingUses = nextUses) else p
            }
            _uiState.update {
                it.copy(
                    players = updatedPlayers,
                    deathCauses = it.deathCauses + (shooter.id to "Tiro errado do Adivinho Sombrio na votação"),
                    votingSniperExposedDeadId = shooter.id
                )
            }
        }
    }

    fun confirmSniperDeathAndAdvance() {
        val state = _uiState.value
        val deadShooter = state.votingSniperExposedDeadId?.let { id -> state.players.find { it.id == id } }
        val victory = VictoryChecker.checkAfterDayLynch(deadShooter, state.players)
        if (victory != null) {
            _uiState.update {
                it.copy(
                    votingSniperExposedDeadId = null,
                    winner = victory.winner,
                    winReason = victory.reason,
                    phase = MatchPhase.GAME_OVER
                )
            }
            return
        }
        val nextIndex = state.votingIndex + 1
        if (nextIndex < state.votingQueueIds.size) {
            _uiState.update {
                it.copy(
                    votingSniperExposedDeadId = null,
                    votingIndex = nextIndex
                )
            }
        } else {
            _uiState.update { it.copy(votingSniperExposedDeadId = null) }
            resolveVoting(state.votesCast)
        }
    }

    fun confirmKilledVoterAdvance() {
        val state = _uiState.value
        val nextIndex = state.votingIndex + 1
        if (nextIndex < state.votingQueueIds.size) {
            _uiState.update { it.copy(votingIndex = nextIndex) }
        } else {
            resolveVoting(state.votesCast)
        }
    }

    fun castVote(targetId: Int?) {
        val state = _uiState.value
        val voter = state.currentVotingPlayer ?: return
        val updatedVotes = state.votesCast + (voter.id to targetId)
        val updatedPlayers = if (!voter.isAlive && targetId != null) {
            state.players.map { if (it.id == voter.id) it.copy(hasGhostVote = false) else it }
        } else {
            state.players
        }
        val nextIndex = state.votingIndex + 1

        if (nextIndex < state.votingQueueIds.size) {
            _uiState.update {
                it.copy(
                    players = updatedPlayers,
                    votesCast = updatedVotes,
                    votingIndex = nextIndex
                )
            }
        } else {
            _uiState.update { it.copy(players = updatedPlayers) }
            resolveVoting(updatedVotes)
        }
    }

    private fun resolveVoting(votes: Map<Int, Int?>) {
        val state = _uiState.value
        val playersById = state.players.associateBy { it.id }
        val weightedCounts = mutableMapOf<Int, Int>()
        votes.forEach { (voterId, targetId) ->
            if (targetId != null) {
                val voter = playersById[voterId]
                val weight = when {
                    voter == null -> 0
                    !voter.isAlive -> if (state.currentMoonOmen == MoonOmen.ECOS_DO_ALEM) 2 else 1 // Voto fantasma (2 sob Ecos do Além)
                    voter.voteBlockedTomorrow -> 0
                    voter.role.id == DraculaTheme.burgomestre.id -> 2
                    else -> 1
                }
                if (weight > 0) {
                    weightedCounts[targetId] = (weightedCounts[targetId] ?: 0) + weight
                }
            }
        }
        val sniperKilledNames = state.votingSniperKilledIds
            .mapNotNull { id -> playersById[id]?.name }
        val sniperMsg = if (sniperKilledNames.isNotEmpty()) {
            "\n🎯 Tiro na Votação: ${sniperKilledNames.joinToString(", ")} foi/foram abatido(a)(s) pelo Adivinho Sombrio!"
        } else ""

        if (weightedCounts.isEmpty()) {
            val transitionedPlayers = applyDayDeathTransitions(state.players, lynchedId = null)
            _uiState.update {
                it.copy(
                    players = transitionedPlayers,
                    votesCast = votes,
                    lastLynchedPlayer = null,
                    dayResultMessage = "Nenhum voto válido foi registrado. Ninguém foi eliminado pela urna.$sniperMsg",
                    phase = MatchPhase.DAY_RESULT
                )
            }
            return
        }

        val maxVotes = weightedCounts.values.maxOrNull() ?: 0
        val topCandidates = weightedCounts.filterValues { it == maxVotes }.keys

        if (topCandidates.size > 1) {
            // Eventos de desempate aleatórios na vila
            val tiedIds = topCandidates.toList()
            val mayor = state.players.find { it.isAlive && it.role.id == DraculaTheme.burgomestre.id }
            val mayorPick = mayor?.let { votes[it.id] }?.takeIf { it in tiedIds }
            val tieEvent = kotlin.random.Random.nextInt(4)
            when {
                tieEvent == 1 || (tieEvent == 3 && mayorPick != null) -> {
                    val chosenId = if (tieEvent == 3 && mayorPick != null) mayorPick else tiedIds.random()
                    var updatedPlayers = state.players.map {
                        if (it.id == chosenId) it.copy(isAlive = false) else it
                    }
                    val lynched = updatedPlayers.first { it.id == chosenId }
                    var extraRevengeMsg = ""
                    if (lynched.role.id == DraculaTheme.vingador.id && lynched.avengerTargetId != null) {
                        val revengeTarget = updatedPlayers.find { it.id == lynched.avengerTargetId && it.isAlive }
                        if (revengeTarget != null) {
                            updatedPlayers = updatedPlayers.map {
                                if (it.id == revengeTarget.id) it.copy(isAlive = false) else it
                            }
                            extraRevengeMsg = "\nPela vingança do Vingador, ${revengeTarget.name} também foi eliminado(a)!"
                        }
                    }
                    updatedPlayers = applyDayDeathTransitions(updatedPlayers, lynchedId = lynched.id)
                    val reason = if (tieEvent == 3 && mayorPick != null) {
                        "Empate ($maxVotes votos) — Desempate do Burgomestre! ${lynched.name} foi eliminado(a).$extraRevengeMsg$sniperMsg"
                    } else {
                        "Empate ($maxVotes votos) — Roleta das Sombras! O destino escolheu ${lynched.name} para ser eliminado(a).$extraRevengeMsg$sniperMsg"
                    }
                    _uiState.update {
                        it.copy(
                            players = updatedPlayers,
                            votesCast = votes,
                            lastLynchedPlayer = lynched,
                            dayResultMessage = reason,
                            phase = MatchPhase.DAY_RESULT
                        )
                    }
                }
                tieEvent == 2 -> {
                    val silencedPlayers = state.players.map { p ->
                        if (p.id in tiedIds && p.isAlive) p.copy(actionBlockedThisNight = true) else p
                    }
                    val transitionedPlayers = applyDayDeathTransitions(silencedPlayers, lynchedId = null)
                    val tiedNames = tiedIds.mapNotNull { playersById[it]?.name }.joinToString(", ")
                    _uiState.update {
                        it.copy(
                            players = transitionedPlayers,
                            votesCast = votes,
                            lastLynchedPlayer = null,
                            dayResultMessage = "Empate ($maxVotes votos) — Julgamento do Silêncio! Ninguém morreu, mas $tiedNames perderam o poder nesta noite.$sniperMsg",
                            phase = MatchPhase.DAY_RESULT
                        )
                    }
                }
                else -> {
                    val transitionedPlayers = applyDayDeathTransitions(state.players, lynchedId = null)
                    _uiState.update {
                        it.copy(
                            players = transitionedPlayers,
                            votesCast = votes,
                            lastLynchedPlayer = null,
                            dayResultMessage = "Houve empate na votação ($maxVotes votos). A vila absolveu os empatados e ninguém foi eliminado.$sniperMsg",
                            phase = MatchPhase.DAY_RESULT
                        )
                    }
                }
            }
            return
        }

        val eliminatedId = topCandidates.first()
        var updatedPlayers = state.players.map {
            if (it.id == eliminatedId) it.copy(isAlive = false, isOiled = false) else it
        }
        val lynched = updatedPlayers.first { it.id == eliminatedId }

        var extraRevengeMsg = ""
        if (lynched.role.id == DraculaTheme.vingador.id && lynched.avengerTargetId != null) {
            val revengeTarget = updatedPlayers.find { it.id == lynched.avengerTargetId && it.isAlive }
            if (revengeTarget != null) {
                updatedPlayers = updatedPlayers.map {
                    if (it.id == revengeTarget.id) it.copy(isAlive = false) else it
                }
                extraRevengeMsg = "\nPela vingança do Vingador, ${revengeTarget.name} também foi eliminado(a)!"
            }
        }

        updatedPlayers = applyDayDeathTransitions(updatedPlayers, lynchedId = lynched.id)

        _uiState.update {
            it.copy(
                players = updatedPlayers,
                votesCast = votes,
                lastLynchedPlayer = lynched,
                dayResultMessage = "${lynched.name} foi eliminado(a) pela vila com $maxVotes voto(s).$extraRevengeMsg$sniperMsg",
                phase = MatchPhase.DAY_RESULT
            )
        }
    }

    private fun applyDayDeathTransitions(players: List<PlayerState>, lynchedId: Int?): List<PlayerState> {
        val updatedById = players.associateBy { it.id }.toMutableMap()
        players.filter { it.isAlive && it.role.id == DraculaTheme.ladraoDeTumulos.id && it.graveTargetId != null }
            .forEach { robber ->
                val target = updatedById[robber.graveTargetId]
                if (target != null && !target.isAlive) {
                    updatedById[robber.id] = robber.copy(
                        role = target.role,
                        remainingUses = target.role.maxUses,
                        hasFeraArmor = (target.role.id == DraculaTheme.licantropo.id),
                        witchHasHealPotion = (target.role.id == DraculaTheme.bruxaDoGrimorio.id),
                        witchHasKillPotion = (target.role.id == DraculaTheme.bruxaDoGrimorio.id),
                        graveTargetId = null,
                        roleTransitionNotice = "Seu alvo morreu! Você assumiu a função de ${target.role.name} (${target.role.faction.displayName})."
                    )
                }
            }
        players.filter { it.isAlive && it.role.id == DraculaTheme.cacadorDeRecompensas.id && it.bountyTargetId != null }
            .forEach { hunter ->
                val target = updatedById[hunter.bountyTargetId]
                if (target != null && !target.isAlive && target.id != lynchedId) {
                    updatedById[hunter.id] = hunter.copy(
                        role = DraculaTheme.campones,
                        remainingUses = DraculaTheme.campones.maxUses,
                        bountyTargetId = null,
                        roleTransitionNotice = "Seu alvo do contrato morreu! Você perdeu o contrato e agora é Camponês da Vila."
                    )
                }
            }
        return updatedById.values.sortedBy { it.id }
    }

    fun proceedFromDayResult() {
        val state = _uiState.value
        val victory = VictoryChecker.checkAfterDayLynch(state.lastLynchedPlayer, state.players)
        if (victory != null) {
            _uiState.update {
                it.copy(
                    winner = victory.winner,
                    winReason = victory.reason,
                    phase = MatchPhase.GAME_OVER
                )
            }
        } else {
            val specialOmens = MoonOmen.entries
                .filter { it != MoonOmen.LUA_SERENA && it != state.currentMoonOmen }
            val nextOmen = specialOmens.random()
            _uiState.update {
                it.copy(
                    round = it.round + 1,
                    currentMoonOmen = nextOmen,
                    phase = MatchPhase.NIGHT_INTRO
                )
            }
        }
    }

    fun returnToSetup() {
        _uiState.value = MatchUiState(phase = MatchPhase.SETUP)
    }

    private fun extractActorId(act: NightAction): Int = when (act) {
        is NightAction.Silence -> act.actorId
        is NightAction.AlchemistProtect -> act.actorId
        is NightAction.IllusionProtect -> act.actorId
        is NightAction.RelicAttack -> act.actorId
        is NightAction.VampireHunterStake -> act.actorId
        is NightAction.VampireVote -> act.actorId
        is NightAction.AssassinAttack -> act.actorId
        is NightAction.WitchHealAllVampires -> act.actorId
        is NightAction.WitchKill -> act.actorId
        is NightAction.ClockRewind -> act.actorId
        is NightAction.SoulForgeInspect -> act.actorId
        is NightAction.OracleInspect -> act.actorId
        is NightAction.AvengerMark -> act.actorId
        is NightAction.HostDoorDecision -> act.actorId
        is NightAction.CarmillaHypnosis -> act.actorId
        is NightAction.GargoyleProtect -> act.actorId
        is NightAction.PlaguePoison -> act.actorId
        is NightAction.ExecutionerAttack -> act.actorId
        is NightAction.ArsonistOil -> act.actorId
        is NightAction.ArsonistIgnite -> act.actorId
        is NightAction.GraveRobberMark -> act.actorId
        is NightAction.PriestHolyWater -> act.actorId
        is NightAction.MediumRevive -> act.actorId
        is NightAction.DetectiveInspect -> act.actorId
        is NightAction.BodyguardProtect -> act.actorId
        is NightAction.ShadowGuesserAttack -> act.actorId
        is NightAction.DeathPostMortemKill -> act.actorId
        is NightAction.AngelPostMortemProtect -> act.actorId
        is NightAction.None -> -1
    }
}
