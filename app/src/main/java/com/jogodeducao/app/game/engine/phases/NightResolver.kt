package com.jogodeducao.app.game.engine.phases

import com.jogodeducao.app.game.shared.models.ChronicleEntry
import com.jogodeducao.app.game.shared.models.ChronicleLevel
import com.jogodeducao.app.game.shared.models.Faction
import com.jogodeducao.app.game.shared.models.MoonOmen
import com.jogodeducao.app.game.shared.models.NightAction
import com.jogodeducao.app.game.shared.models.NightResolutionResult
import com.jogodeducao.app.game.shared.models.PlayerState
import com.jogodeducao.app.game.themes.dracula.DraculaTheme
import kotlin.random.Random

/**
 * Motor determinístico da fase noturna.
 * Processa ações na ordem exata de prioridade:
 * Sineiro (5) -> Alquimista (10) -> Ilusionista (15) -> Caçador (25) ->
 * Ceifador/Vampiros/Fera (28-32) -> Bruxa (35) -> Guardião do Relógio (40).
 */
object NightResolver {

    fun resolve(
        players: List<PlayerState>,
        actions: List<NightAction>,
        existingDeathCauses: Map<Int, String> = emptyMap(),
        preventDeathsThisNight: Boolean = false,
        moonOmen: MoonOmen = MoonOmen.LUA_SERENA,
        random: Random = Random.Default
    ): NightResolutionResult {
        val mutablePlayers = players.associateBy { it.id }.toMutableMap()
        val alreadyDeadIdsBeforeNight = players.filter { !it.isAlive }.map { it.id }.toSet()
        val chronicles = mutableListOf<ChronicleEntry>()
        val newDeathCauses = existingDeathCauses.toMutableMap()
        val pendingKills = linkedMapOf<Int, String>() // targetId -> cause

        val ignoreBlocks = moonOmen == MoonOmen.TEMPESTADE_ARCANA
        // Limpa bloqueios da rodada anterior e dispara venenos retardados da noite passada
        val preBlockedActors = if (ignoreBlocks) {
            mutableSetOf()
        } else {
            mutablePlayers.values
                .filter { it.actionBlockedThisNight }
                .map { it.id }
                .toMutableSet()
        }

        mutablePlayers.values.forEach { p ->
            var updated = p.copy(actionBlockedThisNight = false, voteBlockedTomorrow = false)
            if (moonOmen == MoonOmen.LUA_PROTETORA && updated.isPoisonedPendingDeath) {
                updated = updated.copy(isPoisonedPendingDeath = false)
            } else if (p.isAlive && p.isPoisonedPendingDeath) {
                pendingKills.putIfAbsent(p.id, "Assassinos (Veneno da Peste)")
                updated = updated.copy(isPoisonedPendingDeath = false)
            }
            mutablePlayers[p.id] = updated
        }

        // 1. Sineiro (prioridade 5) — age em silêncio (não revela na tela pública)
        val silencedId = if (ignoreBlocks) {
            null
        } else {
            actions.filterIsInstance<NightAction.Silence>()
                .firstOrNull { it.actorId !in preBlockedActors }?.targetId
        }
        if (silencedId != null) {
            preBlockedActors.add(silencedId)
            actions.filterIsInstance<NightAction.Silence>()
                .first { it.targetId == silencedId }.let { act ->
                    mutablePlayers[act.actorId]?.let { actor ->
                        mutablePlayers[actor.id] = actor.copy(remainingUses = (actor.remainingUses ?: 1) - 1)
                    }
                }
        }
        val blockedActors = if (ignoreBlocks) emptySet() else preBlockedActors.toSet()

        // 2. Alquimista (prioridade 10) — protege contra Vampiros e cura veneno da Peste
        val alchemistAction = actions.filterIsInstance<NightAction.AlchemistProtect>()
            .firstOrNull { it.actorId !in blockedActors }
        val alchemistProtectedId = alchemistAction?.targetId
        if (alchemistAction != null) {
            mutablePlayers[alchemistAction.actorId]?.let { actor ->
                mutablePlayers[actor.id] = actor.copy(lastTargetId = alchemistAction.targetId)
            }
            if (pendingKills[alchemistAction.targetId] == "Assassinos (Veneno da Peste)") {
                pendingKills.remove(alchemistAction.targetId)
            }
            mutablePlayers[alchemistAction.targetId]?.let { protectedTarget ->
                if (protectedTarget.isPoisonedPendingDeath) {
                    mutablePlayers[protectedTarget.id] = protectedTarget.copy(isPoisonedPendingDeath = false)
                }
            }
        }

        // 2b. Escudeiro Leal (prioridade 12) — escolta 1 alvo e morre no lugar dele se atacado
        val bodyguardTargetToGuard = mutableMapOf<Int, Int>()
        actions.filterIsInstance<NightAction.BodyguardProtect>()
            .filter { it.actorId !in blockedActors }
            .forEach { act ->
                mutablePlayers[act.actorId]?.let { actor ->
                    if (actor.isAlive) {
                        mutablePlayers[actor.id] = actor.copy(lastTargetId = act.targetId)
                        bodyguardTargetToGuard[act.targetId] = actor.id
                    }
                }
            }

        // 3. Ilusionista (prioridade 15) — Escudo Ilusório ou Espelho Ilusório (1x reflete ataque)
        val illusionAction = actions.filterIsInstance<NightAction.IllusionProtect>()
            .firstOrNull { it.actorId !in blockedActors }
        val illusionProtectedId = illusionAction?.targetId
        val illusionMirrorActive = illusionAction?.reflectAttack == true &&
            mutablePlayers[illusionAction.actorId]?.illusionHasMirror == true
        if (illusionAction != null) {
            mutablePlayers[illusionAction.actorId]?.let { actor ->
                mutablePlayers[actor.id] = actor.copy(
                    lastTargetId = illusionAction.targetId,
                    illusionHasMirror = if (illusionMirrorActive) false else actor.illusionHasMirror
                )
            }
        }

        // 3a. Gárgula de Pedra (prioridade 18) — protege 1 aliado vampiro contra Assassinos e Bruxa
        val gargoyleAction = actions.filterIsInstance<NightAction.GargoyleProtect>()
            .firstOrNull { it.actorId !in blockedActors }
        val gargoyleProtectedId = gargoyleAction?.targetId?.takeIf { tid ->
            mutablePlayers[tid]?.role?.faction == Faction.VAMPIROS
        }
        if (gargoyleAction != null) {
            mutablePlayers[gargoyleAction.actorId]?.let { actor ->
                mutablePlayers[actor.id] = actor.copy(lastTargetId = gargoyleAction.targetId)
            }
        }

        // 3b. Morador da Casa (prioridade 20) — aceita ou recusa visitante na porta
        var hostSafePlayerId: Int? = null
        val hostDecision = actions.filterIsInstance<NightAction.HostDoorDecision>()
            .firstOrNull { it.actorId !in blockedActors }
        val hostRefusedId: Int? = if (hostDecision != null && !hostDecision.accepted) hostDecision.actorId else null

        // 3c. Condessa Carmilla (prioridade 22) — hipnotiza (voto amanhã ou bloqueio na próxima noite)
        actions.filterIsInstance<NightAction.CarmillaHypnosis>()
            .filter { it.actorId !in blockedActors }
            .forEach { hyp ->
                mutablePlayers[hyp.actorId]?.let { actor ->
                    mutablePlayers[actor.id] = actor.copy(lastTargetId = hyp.targetId)
                }
                mutablePlayers[hyp.targetId]?.let { target ->
                    if (target.isAlive) {
                        mutablePlayers[target.id] = if (hyp.blockActionNextNight) {
                            target.copy(actionBlockedThisNight = true)
                        } else {
                            target.copy(voteBlockedTomorrow = true)
                        }
                    }
                }
            }

        var pendingConversionTargetId: Int? = null
        var illusionTriggered = false

        if (hostDecision != null && hostDecision.accepted) {
            val hostId = hostDecision.actorId
            val targetedByVampire = actions.filterIsInstance<NightAction.VampireVote>()
                .any { it.actorId !in blockedActors && it.targetId == hostId }
            val targetedByAssassin = actions.any { act ->
                when (act) {
                    is NightAction.AssassinAttack -> act.actorId !in blockedActors && act.targetId == hostId
                    is NightAction.PlaguePoison -> act.actorId !in blockedActors && act.targetId == hostId
                    else -> false
                }
            }
            val visitor = mutablePlayers[hostDecision.visitorId]
            val visitorIsInnocent = visitor != null &&
                visitor.isAlive &&
                visitor.role.faction != Faction.VAMPIROS &&
                visitor.role.faction != Faction.ASSASSINOS
            when {
                targetedByVampire && visitorIsInnocent -> {
                    // Morador abriu a porta para um inocente na noite do ataque: só a visita morre, gerando dúvida!
                    hostSafePlayerId = hostId
                    pendingKills.putIfAbsent(visitor!!.id, "Vampiros (Visitou casa atacada)")
                }
                targetedByAssassin && visitorIsInnocent -> {
                    hostSafePlayerId = hostId
                    pendingKills.putIfAbsent(visitor!!.id, "Assassinos (Visitante em casa atacada)")
                }
                targetedByVampire || visitor?.role?.faction == Faction.VAMPIROS ->
                    pendingKills[hostId] = "Vampiros (Convidou à casa)"
                targetedByAssassin || visitor?.role?.faction == Faction.ASSASSINOS ->
                    pendingKills[hostId] = "Assassinos (Convidou à casa)"
                else -> hostSafePlayerId = hostId
            }
        }

        // 4. Caçador de Relíquias (prioridade 25)
        val relicAction = actions.filterIsInstance<NightAction.RelicAttack>()
            .firstOrNull { it.actorId !in blockedActors }
        if (relicAction != null) {
            mutablePlayers[relicAction.actorId]?.let { actor ->
                mutablePlayers[actor.id] = actor.copy(remainingUses = (actor.remainingUses ?: 1) - 1)
            }
            val target = mutablePlayers[relicAction.targetId]
            if (target != null && target.isAlive) {
                if (target.role.faction == Faction.VAMPIROS || target.role.faction == Faction.ASSASSINOS) {
                    if (target.hasFeraArmor) {
                        mutablePlayers[target.id] = target.copy(hasFeraArmor = false)
                    } else if (target.id == illusionProtectedId) {
                        illusionTriggered = true
                    } else {
                        pendingKills[target.id] = "Vila (Água Consagrada)"
                        if (target.role.faction == Faction.VAMPIROS && target.id == gargoyleProtectedId) {
                            gargoyleAction?.let { pendingKills.putIfAbsent(it.actorId, "Vila (Água Consagrada)") }
                        }
                    }
                } else {
                    // Errou em um inocente: o próprio Caçador cai
                    pendingKills[relicAction.actorId] = "Vila (Relíquia Consagrada)"
                }
            }
        }

        // 4b. Caçador de Vampiros (prioridade 26) — 2 estacas, perfura qualquer proteção, revela identidade ao usar
        val stakeAction = actions.filterIsInstance<NightAction.VampireHunterStake>()
            .firstOrNull { it.actorId !in blockedActors }
        if (stakeAction != null) {
            val actor = mutablePlayers[stakeAction.actorId]
            if (actor != null && actor.isAlive && (actor.remainingUses ?: 0) > 0) {
                mutablePlayers[actor.id] = actor.copy(
                    remainingUses = (actor.remainingUses ?: 1) - 1,
                    lastTargetId = stakeAction.targetId
                )
                val target = mutablePlayers[stakeAction.targetId]
                if (target != null && target.isAlive) {
                    // Mata qualquer um, mesmo protegido por Alquimista, Ilusionista ou Pele Espessa
                    pendingKills[target.id] = "Vila (Estaca do Caçador de Vampiros)"
                }
                chronicles.add(
                    ChronicleEntry(
                        ChronicleLevel.FATO_CONFIRMADO,
                        "Uma estaca de freixo foi cravada na madrugada! ${actor.name} revelou-se como o Caçador de Vampiros."
                    )
                )
            }
        }

        // 4c. Sacerdote da Capela (prioridade 27) — 2 usos: purifica veneno/óleo, impede conversão e bloqueia Vampiros
        var priestBlessedId: Int? = null
        val priestAction = actions.filterIsInstance<NightAction.PriestHolyWater>()
            .firstOrNull { it.actorId !in blockedActors }
        if (priestAction != null) {
            val actor = mutablePlayers[priestAction.actorId]
            if (actor != null && actor.isAlive && (actor.remainingUses ?: 0) > 0) {
                mutablePlayers[actor.id] = actor.copy(remainingUses = (actor.remainingUses ?: 1) - 1)
                val target = mutablePlayers[priestAction.targetId]
                if (target != null && target.isAlive) {
                    priestBlessedId = target.id
                    // Limpa veneno da Peste e óleo do Incendiário
                    var updatedTarget = target.copy(isPoisonedPendingDeath = false, isOiled = false)
                    if (pendingKills[target.id] == "Assassinos (Veneno da Peste)") {
                        pendingKills.remove(target.id)
                    }
                    // Se o alvo for Vampiro, fica bloqueado na próxima noite
                    if (target.role.faction == Faction.VAMPIROS) {
                        updatedTarget = updatedTarget.copy(actionBlockedThisNight = true)
                    }
                    mutablePlayers[target.id] = updatedTarget
                }
            }
        }

        // 5. Ceifador (prioridade 28), Carrasco Sombrio (29), Fera (32) e Alquimista da Peste (31)
        val assassinActions = actions.filterIsInstance<NightAction.AssassinAttack>()
            .filter { it.actorId !in blockedActors }
        for (act in assassinActions) {
            val actor = mutablePlayers[act.actorId] ?: continue
            mutablePlayers[actor.id] = actor.copy(lastTargetId = act.targetId)
            val target = mutablePlayers[act.targetId] ?: continue
            if (!target.isAlive) continue

            if (target.id == gargoyleProtectedId || target.id == hostRefusedId) {
                // Protegido pela Gárgula ou porta recusada do Morador da Casa
            } else if (moonOmen == MoonOmen.LUA_CARMESIM && target.id == alchemistProtectedId) {
                // Sob Lua Carmesim, o Alquimista protege contra TODOS os ataques
            } else if (target.id == illusionProtectedId || target.id == hostSafePlayerId) {
                if (target.id == illusionProtectedId) {
                    illusionTriggered = true
                    if (illusionMirrorActive) {
                        pendingKills.putIfAbsent(actor.id, "Vila (Espelho do Ilusionista)")
                    }
                }
            } else {
                // Ceifador ignora Alquimista; Fera também (Alquimista só protege contra Vampiros)
                pendingKills.putIfAbsent(target.id, "Assassinos")
            }
        }

        // 5b. Carrasco Sombrio (prioridade 29) — perfura escudos e proteções (Alquimista, Ilusionista, Morador)
        val executionerActions = actions.filterIsInstance<NightAction.ExecutionerAttack>()
            .filter { it.actorId !in blockedActors }
        for (act in executionerActions) {
            val actor = mutablePlayers[act.actorId] ?: continue
            mutablePlayers[actor.id] = actor.copy(lastTargetId = act.targetId)
            val target = mutablePlayers[act.targetId] ?: continue
            if (!target.isAlive) continue
            if (target.id != gargoyleProtectedId) {
                pendingKills.putIfAbsent(target.id, "Assassinos (Carrasco Sombrio)")
            }
        }

        // 5b-2. Adivinho Sombrio (prioridade 29) — aposta a classe exata: acerta -> mata ignorando escudos; erra -> morre
        actions.filterIsInstance<NightAction.ShadowGuesserAttack>()
            .filter { it.actorId !in blockedActors }
            .forEach { act ->
                val actor = mutablePlayers[act.actorId]
                val target = mutablePlayers[act.targetId]
                if (actor != null && actor.isAlive && (actor.remainingUses ?: 0) > 0 && target != null && target.isAlive) {
                    mutablePlayers[actor.id] = actor.copy(remainingUses = (actor.remainingUses ?: 1) - 1)
                    if (target.role.id == act.guessedRoleId) {
                        pendingKills.putIfAbsent(target.id, "Assassinos (Adivinho Sombrio)")
                    } else {
                        pendingKills.putIfAbsent(actor.id, "Assassinos (Palpite Errado)")
                    }
                }
            }

        // 5c. Alquimista da Peste (prioridade 31) — envenena para morrer na noite seguinte
        val plagueActions = actions.filterIsInstance<NightAction.PlaguePoison>()
            .filter { it.actorId !in blockedActors }
        for (act in plagueActions) {
            val actor = mutablePlayers[act.actorId] ?: continue
            mutablePlayers[actor.id] = actor.copy(lastTargetId = act.targetId)
            val target = mutablePlayers[act.targetId] ?: continue
            if (target.isAlive && target.id != gargoyleProtectedId && target.id != hostRefusedId) {
                mutablePlayers[target.id] = target.copy(isPoisonedPendingDeath = true)
            }
        }

        // 6. Clã dos Vampiros (prioridade 30)
        val vampireVotes = actions.filterIsInstance<NightAction.VampireVote>()
            .filter { it.actorId !in blockedActors }
        if (vampireVotes.isNotEmpty()) {
            val draculaVote = vampireVotes.firstOrNull {
                mutablePlayers[it.actorId]?.role?.id == DraculaTheme.dracula.id
            }
            val totalVampires = mutablePlayers.values.count { it.role.faction == Faction.VAMPIROS }

            // Decisão por maioria simples (em empate, prioriza o voto do Drácula; sem Drácula no empate, sorteia)
            val voteCounts = vampireVotes.groupingBy { it.targetId }.eachCount()
            val maxVoteCount = voteCounts.values.maxOrNull() ?: 0
            val tiedTargets = voteCounts.filterValues { it == maxVoteCount }.keys
            val topTargetId = when {
                tiedTargets.size == 1 -> tiedTargets.first()
                draculaVote != null && draculaVote.targetId in tiedTargets -> draculaVote.targetId
                tiedTargets.isNotEmpty() -> tiedTargets.random(random)
                else -> null
            }

            val wantsConvert = draculaVote?.convertInsteadOfKill == true

            if (topTargetId != null) {
                if (topTargetId == alchemistProtectedId || topTargetId == hostSafePlayerId || topTargetId == hostRefusedId) {
                    // Protegido pelo Alquimista, seguro dentro da casa ou recusou a entrada na porta
                } else if (topTargetId == illusionProtectedId) {
                    illusionTriggered = true
                    if (illusionMirrorActive) {
                        val reflectedId = draculaVote?.actorId ?: vampireVotes.first().actorId
                        pendingKills.putIfAbsent(reflectedId, "Vila (Espelho do Ilusionista)")
                    }
                } else if (wantsConvert) {
                    if (topTargetId != priestBlessedId) {
                        pendingConversionTargetId = topTargetId
                    }
                } else {
                    val targetPlayer = mutablePlayers[topTargetId]
                    if (targetPlayer != null && targetPlayer.hasFeraArmor) {
                        mutablePlayers[topTargetId] = targetPlayer.copy(hasFeraArmor = false)
                    } else {
                        pendingKills.putIfAbsent(topTargetId, "Vampiros")
                    }
                }
            }
        }

        // 6b. Incendiário da Cripta — encharcar alvo (atear fogo ocorre após resoluções de morte/salvamento)
        actions.filterIsInstance<NightAction.ArsonistOil>()
            .filter { it.actorId !in blockedActors }
            .forEach { oil ->
                mutablePlayers[oil.targetId]?.let { target ->
                    if (target.isAlive) {
                        mutablePlayers[target.id] = target.copy(isOiled = true)
                    }
                }
            }

        // 7. Bruxa do Grimório (prioridade 35)
        var immediateWinner: Faction? = null
        var immediateWinReason: String? = null

        val witchHealAll = actions.filterIsInstance<NightAction.WitchHealAllVampires>()
            .firstOrNull { it.actorId !in blockedActors }
        if (witchHealAll != null) {
            mutablePlayers[witchHealAll.actorId]?.let { actor ->
                if (actor.witchHasHealPotion) {
                    mutablePlayers[actor.id] = actor.copy(
                        witchHasHealPotion = false,
                        remainingUses = (actor.remainingUses ?: 1) - 1
                    )
                    // Poção da Vida salva TODOS os atacados pelos Vampiros nesta noite
                    val vampireVictims = pendingKills.filterValues { it == "Vampiros" }.keys.toList()
                    vampireVictims.forEach { pendingKills.remove(it) }
                }
            }
        }

        val witchKill = actions.filterIsInstance<NightAction.WitchKill>()
            .firstOrNull { it.actorId !in blockedActors }
        if (witchKill != null) {
            mutablePlayers[witchKill.actorId]?.let { actor ->
                if (actor.witchHasKillPotion) {
                    mutablePlayers[actor.id] = actor.copy(
                        witchHasKillPotion = false,
                        remainingUses = (actor.remainingUses ?: 1) - 1
                    )
                    val target = mutablePlayers[witchKill.targetId]
                    if (target != null && target.isAlive) {
                        if (target.id == gargoyleProtectedId) {
                            // Protegido pela Gárgula de Pedra contra a Bruxa
                        } else if (target.hasFeraArmor) {
                            mutablePlayers[target.id] = target.copy(hasFeraArmor = false)
                        } else if (target.id != illusionProtectedId) {
                            pendingKills.putIfAbsent(target.id, "Vila (Poção da Morte)")
                        }
                    }
                }
            }
        }

        // 8. Guardião da Torre do Relógio (prioridade 40) — escolhe 1 pessoa para reverter morte/veneno/transformação
        val rewind = actions.filterIsInstance<NightAction.ClockRewind>()
            .firstOrNull { it.actorId !in blockedActors }
        if (rewind != null) {
            mutablePlayers[rewind.actorId]?.let { actor ->
                mutablePlayers[actor.id] = actor.copy(remainingUses = (actor.remainingUses ?: 1) - 1)
            }
            if (pendingConversionTargetId == rewind.targetId) {
                pendingConversionTargetId = null
            }
            if (pendingKills[rewind.targetId] != "Assassinos (Carrasco Sombrio)") {
                pendingKills.remove(rewind.targetId)
            }
            mutablePlayers[rewind.targetId]?.let { t ->
                if (t.isPoisonedPendingDeath) {
                    mutablePlayers[t.id] = t.copy(isPoisonedPendingDeath = false)
                }
            }
        }

        // 8a. Incendiário da Cripta (atear fogo): só queima os encharcados vivos se o Incendiário sobreviver à noite
        val burnedNames = mutableListOf<String>()
        actions.filterIsInstance<NightAction.ArsonistIgnite>()
            .filter { it.actorId !in blockedActors }
            .forEach { ignite ->
                val arsonist = mutablePlayers[ignite.actorId]
                if (arsonist != null && arsonist.isAlive && !pendingKills.containsKey(arsonist.id)) {
                    mutablePlayers.values.filter { it.isAlive && it.isOiled }.forEach { target ->
                        pendingKills.putIfAbsent(target.id, "Incendiário (Fogo)")
                        mutablePlayers[target.id] = target.copy(isOiled = false)
                        burnedNames.add(target.name)
                    }
                }
            }
        if (burnedNames.isNotEmpty()) {
            chronicles.add(
                ChronicleEntry(
                    ChronicleLevel.FATO_CONFIRMADO,
                    "🔥 Chamas na madrugada! ${burnedNames.joinToString(", ")} foi/foram incinerado(a)(s) pelo fogo!"
                )
            )
        }

        // Consolida conversão (se não foi revertida nem bloqueada por Lua Protetora)
        var convertedPlayer: PlayerState? = null
        if (pendingConversionTargetId != null && moonOmen != MoonOmen.LUA_PROTETORA) {
            mutablePlayers[pendingConversionTargetId]?.let { victim ->
                if (victim.isAlive && !pendingKills.containsKey(victim.id)) {
                    val converted = victim.copy(
                        role = DraculaTheme.criaDeSangue,
                        remainingUses = DraculaTheme.criaDeSangue.maxUses,
                        hasFeraArmor = false,
                        roleTransitionNotice = "Você foi mordido(a) pelo Drácula e agora é uma Cria de Sangue (Vampiros)!"
                    )
                    mutablePlayers[victim.id] = converted
                    convertedPlayer = converted
                }
            }
        }

        // 8b. Médium do Cemitério (prioridade 45) — ressuscita 1 jogador morto
        actions.filterIsInstance<NightAction.MediumRevive>()
            .filter { it.actorId !in blockedActors }
            .forEach { act ->
                val actor = mutablePlayers[act.actorId]
                val deadTarget = mutablePlayers[act.deadTargetId]
                if (actor != null && actor.isAlive && (actor.remainingUses ?: 0) > 0 &&
                    deadTarget != null && !deadTarget.isAlive &&
                    deadTarget.role.id !in DraculaTheme.nonRevivablePostMortemRoleIds
                ) {
                    mutablePlayers[actor.id] = actor.copy(remainingUses = (actor.remainingUses ?: 1) - 1)
                    mutablePlayers[deadTarget.id] = deadTarget.copy(
                        isAlive = true,
                        roleTransitionNotice = "Você foi ressuscitado(a) pelo Médium do Cemitério e voltou à partida!"
                    )
                    newDeathCauses.remove(deadTarget.id)
                    chronicles.add(
                        ChronicleEntry(
                            ChronicleLevel.FATO_CONFIRMADO,
                            "Milagre da madrugada! ${deadTarget.name} foi ressuscitado(a) pelo Médium do Cemitério."
                        )
                    )
                    if (deadTarget.role.id == DraculaTheme.renascido.id) {
                        immediateWinner = Faction.ESPECIAIS
                        immediateWinReason = "${deadTarget.name} (Renascido) voltou dos mortos e venceu a partida!"
                    }
                }
            }

        actions.filterIsInstance<NightAction.GraveRobberMark>()
            .filter { it.actorId !in blockedActors }
            .forEach { act ->
                mutablePlayers[act.actorId]?.let { actor ->
                    mutablePlayers[actor.id] = actor.copy(
                        graveTargetId = act.targetId,
                        remainingUses = (actor.remainingUses ?: 1) - 1
                    )
                }
            }

        // 9. Vingador (prioridade 55) — atualiza marcação e dispara vingança se ele morrer
        val avengerMarks = actions.filterIsInstance<NightAction.AvengerMark>()
            .filter { it.actorId !in blockedActors }
        for (mark in avengerMarks) {
            mutablePlayers[mark.actorId]?.let { avenger ->
                mutablePlayers[avenger.id] = avenger.copy(avengerTargetId = mark.targetId)
            }
        }

        // 9b. Anjo (pós-morte) — protege 1 jogador vivo contra ataques noturnos e purifica maldições
        val angelProtectedIds = mutableSetOf<Int>()
        actions.filterIsInstance<NightAction.AngelPostMortemProtect>().forEach { act ->
            val actor = mutablePlayers[act.actorId]
            val target = mutablePlayers[act.targetId]
            if (actor != null && !actor.isAlive && (actor.remainingUses ?: 0) > 0 && target != null && target.isAlive) {
                mutablePlayers[actor.id] = actor.copy(
                    remainingUses = (actor.remainingUses ?: 1) - 1,
                    lastTargetId = target.id
                )
                if (target.isPoisonedPendingDeath) {
                    mutablePlayers[target.id] = target.copy(isPoisonedPendingDeath = false)
                }
                if (pendingKills[target.id] == "Assassinos (Veneno da Peste)" ||
                    pendingKills[target.id] == "Vampiros (Marca da Morte)"
                ) {
                    pendingKills.remove(target.id)
                }
                angelProtectedIds.add(target.id)
            }
        }

        // 9c. Morte (pós-morte) — 1x por partida, Sentença da Morte: ceifa 1 alvo (perfurante + sela alma) e amaldiçoa um 2º alvo
        val deathSealedIds = mutableSetOf<Int>()
        actions.filterIsInstance<NightAction.DeathPostMortemKill>().forEach { act ->
            val actor = mutablePlayers[act.actorId]
            val target = mutablePlayers[act.targetId]
            if (actor != null && !actor.isAlive && (actor.remainingUses ?: 0) > 0 && target != null && target.isAlive) {
                mutablePlayers[actor.id] = actor.copy(remainingUses = (actor.remainingUses ?: 1) - 1)
                if (target.id !in angelProtectedIds) {
                    pendingKills[target.id] = "Vampiros (Sentença da Morte)"
                    deathSealedIds.add(target.id)
                }
                val curseTarget = act.curseTargetId?.let { mutablePlayers[it] }
                if (curseTarget != null && curseTarget.isAlive && curseTarget.id != target.id && curseTarget.id !in angelProtectedIds) {
                    mutablePlayers[curseTarget.id] = curseTarget.copy(isPoisonedPendingDeath = true)
                    chronicles.add(
                        ChronicleEntry(
                            ChronicleLevel.EVIDENCIA_PARCIAL,
                            "Um presságio fúnebre pairou sobre alguém marcado pela Morte para a próxima madrugada."
                        )
                    )
                }
            }
        }

        // Proteção do Anjo bloqueia eliminações noturnas
        for (protectedId in angelProtectedIds) {
            if (pendingKills.remove(protectedId) != null) {
                chronicles.add(
                    ChronicleEntry(
                        ChronicleLevel.EVIDENCIA_PARCIAL,
                        "Asas invisíveis de um Anjo guardião protegeram alguém na escuridão."
                    )
                )
            }
        }

        // Consolida mortes da noite (respeitando proteção da 1ª noite, se configurada)
        val killedPlayers = mutableListOf<PlayerState>()
        if (preventDeathsThisNight && pendingKills.isNotEmpty()) {
            chronicles.add(
                ChronicleEntry(
                    ChronicleLevel.EVIDENCIA_PARCIAL,
                    "Uma névoa protetora impediu mortes durante a primeira madrugada."
                )
            )
        } else {
            // Escudeiro Leal intercepta ataques fatais ao protegido e morre no lugar (exceto Sentença da Morte)
            for (protectedId in pendingKills.keys.toList()) {
                if (protectedId in deathSealedIds) continue
                val guardId = bodyguardTargetToGuard[protectedId] ?: continue
                val guard = mutablePlayers[guardId]
                if (guard != null && guard.isAlive && !pendingKills.containsKey(guardId)) {
                    val cause = pendingKills.remove(protectedId) ?: "Ataque noturno"
                    pendingKills.putIfAbsent(guardId, "$cause (Sacrifício do Escudeiro)")
                }
            }

            // Se um Vingador morrer esta noite, o alvo marcado por ele cai junto
            val avengersDying = pendingKills.keys
                .mapNotNull { mutablePlayers[it] }
                .filter { it.role.id == DraculaTheme.vingador.id && it.avengerTargetId != null }
            for (avenger in avengersDying) {
                val revengeId = avenger.avengerTargetId ?: continue
                if (mutablePlayers[revengeId]?.isAlive == true) {
                    pendingKills.putIfAbsent(revengeId, "Vila (Vingança)")
                }
            }

            for ((targetId, cause) in pendingKills) {
                val target = mutablePlayers[targetId] ?: continue
                if (target.isAlive) {
                    val deadPlayer = target.copy(isAlive = false, isOiled = false)
                    mutablePlayers[targetId] = deadPlayer
                    killedPlayers.add(deadPlayer)
                    newDeathCauses[targetId] = cause
                    if (deadPlayer.role.id == DraculaTheme.martirDoSino.id) {
                        chronicles.add(
                            ChronicleEntry(
                                ChronicleLevel.FATO_CONFIRMADO,
                                "Último eco da Diva da Ópera! ${deadPlayer.name} foi eliminada por: $cause."
                            )
                        )
                    }
                }
            }

            // Ladrão de Túmulos herda a classe do alvo se o alvo morreu nesta noite
            mutablePlayers.values
                .filter { it.isAlive && it.role.id == DraculaTheme.ladraoDeTumulos.id && it.graveTargetId != null }
                .forEach { robber ->
                    val target = mutablePlayers[robber.graveTargetId]
                    if (target != null && !target.isAlive) {
                        mutablePlayers[robber.id] = robber.copy(
                            role = target.role,
                            remainingUses = target.role.maxUses,
                            hasFeraArmor = (target.role.id == DraculaTheme.licantropo.id),
                            witchHasHealPotion = (target.role.id == DraculaTheme.bruxaDoGrimorio.id),
                            witchHasKillPotion = (target.role.id == DraculaTheme.bruxaDoGrimorio.id),
                            graveTargetId = null,
                            roleTransitionNotice = "Seu alvo morreu à noite! Você assumiu a função de ${target.role.name} (${target.role.faction.displayName})."
                        )
                    }
                }

            // Vítimas ceifadas pela Sentença da Morte têm a alma selada (não podem ser ressuscitadas)
            for (sealedId in deathSealedIds) {
                val sealed = mutablePlayers[sealedId]
                if (sealed != null && !sealed.isAlive) {
                    mutablePlayers[sealedId] = sealed.copy(
                        role = DraculaTheme.morto,
                        remainingUses = null,
                        roleTransitionNotice = "Sua alma foi selada pela Morte: você não pode ser ressuscitado."
                    )
                }
            }

            // Caçador de Recompensas perde o contrato e vira Camponês se o alvo morrer à noite
            mutablePlayers.values
                .filter { it.isAlive && it.role.id == DraculaTheme.cacadorDeRecompensas.id && it.bountyTargetId != null }
                .forEach { hunter ->
                    val target = mutablePlayers[hunter.bountyTargetId]
                    if (target != null && !target.isAlive) {
                        mutablePlayers[hunter.id] = hunter.copy(
                            role = DraculaTheme.campones,
                            remainingUses = DraculaTheme.campones.maxUses,
                            bountyTargetId = null,
                            roleTransitionNotice = "Seu alvo do contrato morreu à noite! Você agora é Camponês da Vila."
                        )
                    }
                }
        }

        // 11. Sorteio de classe pós-morte (apenas se houver alguém vivo capaz de reviver na partida)
        val canSomeoneRevive = mutablePlayers.values.any {
            it.isAlive && it.role.id == DraculaTheme.mediumDoCemiterio.id && (it.remainingUses ?: 0) > 0
        }
        if (canSomeoneRevive) {
            val eligibleDead = mutablePlayers.values.filter {
                !it.isAlive &&
                    it.id in alreadyDeadIdsBeforeNight &&
                    it.role.id !in DraculaTheme.postMortemRoleIds
            }
            val raffleThreshold = if (moonOmen == MoonOmen.SOMBRAS_INQUIETAS) 1.0f else 0.5f
            if (eligibleDead.isNotEmpty() && random.nextFloat() < raffleThreshold) {
                val existingPostMortemIds = mutablePlayers.values
                    .map { it.role.id }
                    .filter { it in DraculaTheme.postMortemRoleIds }
                    .toSet()
                val availableRoles = buildList {
                    if (DraculaTheme.morte.id !in existingPostMortemIds) add(DraculaTheme.morte)
                    if (DraculaTheme.anjo.id !in existingPostMortemIds) add(DraculaTheme.anjo)
                    if (DraculaTheme.renascido.id !in existingPostMortemIds) add(DraculaTheme.renascido)
                    add(DraculaTheme.morto)
                }
                val chosenDead = eligibleDead.random(random)
                val chosenRole = availableRoles.random(random)
                val notice = when (chosenRole.id) {
                    DraculaTheme.morte.id -> "No além, você recebeu a classe pós-morte Morte (Vampiros)! Você acorda à noite 1x para ceifar 1 jogador vivo."
                    DraculaTheme.anjo.id -> "No além, você recebeu a classe pós-morte Anjo (Vila)! Você acorda à noite até 2x para proteger 1 jogador vivo."
                    DraculaTheme.renascido.id -> "No além, você recebeu a classe pós-morte Renascido! Se o Médium do Cemitério te ressuscitar, você vence na hora!"
                    else -> "No além, você se tornou Morto. Você não pode ser ressuscitado e não possui ações."
                }
                mutablePlayers[chosenDead.id] = chosenDead.copy(
                    role = chosenRole,
                    remainingUses = chosenRole.maxUses,
                    lastTargetId = null,
                    roleTransitionNotice = notice
                )
            }
        }

        // Fatos confirmados no topo das Crônicas
        if (killedPlayers.isEmpty()) {
            chronicles.add(
                0,
                ChronicleEntry(
                    ChronicleLevel.FATO_CONFIRMADO,
                    "O amanhecer chegou sem nenhuma vítima fatal na vila."
                )
            )
        } else {
            val names = if (killedPlayers.size == 1) {
                killedPlayers.first().name
            } else {
                "${killedPlayers.dropLast(1).joinToString(", ") { it.name }} e ${killedPlayers.last().name}"
            }
            chronicles.add(
                0,
                ChronicleEntry(
                    ChronicleLevel.FATO_CONFIRMADO,
                    if (killedPlayers.size == 1) "$names não sobreviveu à noite."
                    else "$names não sobreviveram à noite."
                )
            )
        }

        val finalChronicles = if (moonOmen == MoonOmen.LUA_SILENCIOSA) {
            chronicles.filter { it.level == ChronicleLevel.FATO_CONFIRMADO && !it.message.contains("Chamas") }.toMutableList()
        } else {
            chronicles
        }

        return NightResolutionResult(
            updatedPlayers = mutablePlayers.values.sortedBy { it.id },
            killedPlayers = killedPlayers,
            convertedPlayer = convertedPlayer,
            deathCauses = newDeathCauses,
            chronicles = finalChronicles,
            immediateWinner = immediateWinner,
            immediateWinReason = immediateWinReason
        )
    }
}
