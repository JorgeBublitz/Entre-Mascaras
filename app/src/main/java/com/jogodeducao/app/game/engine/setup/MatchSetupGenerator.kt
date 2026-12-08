package com.jogodeducao.app.game.engine.setup

import com.jogodeducao.app.game.shared.configuration.MatchConfig
import com.jogodeducao.app.game.shared.models.Faction
import com.jogodeducao.app.game.shared.models.RoleDefinition
import com.jogodeducao.app.game.themes.dracula.DraculaTheme
import kotlin.random.Random

/**
 * Resultado da validação ou sorteio de composição de papéis.
 */
sealed class SetupResult {
    data class Valid(
        val assignments: Map<String, RoleDefinition>,
        val roleCounts: Map<RoleDefinition, Int>
    ) : SetupResult()

    data class Invalid(val reason: String) : SetupResult()
}

/**
 * Valida a configuração local e realiza o sorteio determinístico/aleatório de classes
 * respeitando o mínimo de 5 jogadores, teto de 3 Vampiros (máx. 1 Drácula) e classes ativadas.
 */
object MatchSetupGenerator {

    const val MIN_PLAYERS = 5

    fun validatePlayerNames(names: List<String>): String? {
        val cleaned = names.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleaned.size < MIN_PLAYERS) {
            return "Cadastre pelo menos $MIN_PLAYERS participantes."
        }
        val distinct = cleaned.map { it.lowercase() }.toSet()
        if (distinct.size != cleaned.size) {
            return "Existem nomes duplicados na lista de participantes."
        }
        return null
    }

    fun generate(
        config: MatchConfig,
        allRoles: List<RoleDefinition> = DraculaTheme.allRoles,
        random: Random = Random.Default
    ): SetupResult {
        val nameError = validatePlayerNames(config.playerNames)
        if (nameError != null) return SetupResult.Invalid(nameError)

        val cleanedNames = config.playerNames.map { it.trim() }
        val playerCount = cleanedNames.size

        // Modo manual (- / + por classe)
        if (!config.randomRolesMode) {
            val chosen = mutableListOf<RoleDefinition>()
            allRoles.forEach { role ->
                val qty = config.manualRoleCounts[role.id] ?: 0
                repeat(qty) { chosen.add(role) }
            }
            if (chosen.size != playerCount) {
                return SetupResult.Invalid("Selecione exatamente $playerCount funções (atual: ${chosen.size}).")
            }
            val hasAntagonist = chosen.any { it.faction == Faction.VAMPIROS || it.faction == Faction.ASSASSINOS }
            if (!hasAntagonist) {
                return SetupResult.Invalid("Inclua pelo menos 1 Vampiro ou Assassino.")
            }
            val shuffled = chosen.shuffled(random)
            return SetupResult.Valid(
                assignments = cleanedNames.zip(shuffled).toMap(),
                roleCounts = shuffled.groupingBy { it }.eachCount()
            )
        }

        val enabledRoles = allRoles.filter { it.id in config.enabledRoleIds }

        val enabledVampires = enabledRoles.filter { it.faction == Faction.VAMPIROS }
        val enabledAssassins = enabledRoles.filter { it.faction == Faction.ASSASSINOS }
        if (enabledVampires.isEmpty() && enabledAssassins.isEmpty()) {
            return SetupResult.Invalid("Ative pelo menos uma classe de Vampiros ou Assassinos.")
        }

        val chosenRoles = mutableListOf<RoleDefinition>()

        // 1. Garante antagonistas dentro do teto (máx. 3 Vampiros, máx. 1 Drácula)
        // mantendo maioria clara da Vila (máx. de inimigos <= (playerCount - 1) / 2)
        val maxTotalEnemies = ((playerCount - 1) / 2).coerceAtLeast(1)
        val dracula = enabledVampires.find { it.id == DraculaTheme.dracula.id }
        val cria = enabledVampires.find { it.id == DraculaTheme.criaDeSangue.id }
        val extraVampires = enabledVampires.filter {
            it.id != DraculaTheme.dracula.id && it.id != DraculaTheme.criaDeSangue.id
        }.shuffled(random)

        if (dracula != null) {
            chosenRoles.add(dracula)
        }
        val maxAllySlots = (minOf(DraculaTheme.MAX_VAMPIRES, maxTotalEnemies) - chosenRoles.count { it.faction == Faction.VAMPIROS })
            .coerceAtLeast(0)
        if (maxAllySlots > 0 && (cria != null || extraVampires.isNotEmpty())) {
            val targetAllies = if (dracula != null) {
                val options = when {
                    playerCount >= 10 -> listOf(0, 0, 1, 1, 2)
                    playerCount >= 7 -> listOf(0, 0, 1, 1)
                    else -> listOf(0, 0, 1)
                }
                minOf(options.random(random), maxAllySlots)
            } else {
                minOf(if (playerCount >= 8) 2 else 1, maxAllySlots).coerceAtLeast(1)
            }
            val allyPool = buildList {
                addAll(extraVampires)
                if (cria != null) {
                    repeat(cria.maxPerMatch ?: 2) { add(cria) }
                }
            }.shuffled(random)
            chosenRoles.addAll(allyPool.take(targetAllies))
        }

        // 2. Assassinos balanceados conforme quantidade de Vampiros:
        // - 1 Vampiro -> 1 ou 2 Assassinos (ou 0-1 em mesas de 5-6)
        // - 2 Vampiros -> 0 ou 1 Assassino (mais comum 0)
        // - 3 Vampiros -> 0 ou 1 Assassino (mais comum 0)
        val vampCount = chosenRoles.count { it.faction == Faction.VAMPIROS }
        val remainingEnemyBudget = (maxTotalEnemies - vampCount).coerceAtLeast(0)
        val desiredAssassins = when (vampCount) {
            0 -> listOf(1, 2).random(random)
            1 -> if (playerCount >= 8) listOf(0, 1, 1, 2).random(random) else listOf(0, 1).random(random)
            2 -> listOf(0, 0, 1).random(random)
            else -> listOf(0, 0, 0, 1).random(random)
        }.coerceAtMost(remainingEnemyBudget)

        enabledAssassins.shuffled(random).take(desiredAssassins).forEach { assassin ->
            chosenRoles.add(assassin)
        }

        // 3. Adiciona no máximo 1-2 Especiais habilitados para manter o foco na Vila
        val maxSpecials = if (playerCount >= 9) 2 else 1
        enabledRoles.filter { it.faction == Faction.ESPECIAIS }
            .shuffled(random)
            .take(maxSpecials)
            .forEach { special ->
                if (chosenRoles.size < playerCount - 1) {
                    chosenRoles.add(special)
                }
            }

        // 4. Adiciona papéis ativos da Vila (exceto Camponês), limitando excesso de defesas puras
        val hasRenascido = chosenRoles.any { it.id == DraculaTheme.renascido.id }
        val mediumRole = enabledRoles.find { it.id == DraculaTheme.mediumDoCemiterio.id }
        if (hasRenascido && mediumRole != null && chosenRoles.size < playerCount && chosenRoles.none { it.id == mediumRole.id }) {
            chosenRoles.add(mediumRole)
        }
        val villageSpecials = enabledRoles
            .filter { it.faction == Faction.VILA && it.id != DraculaTheme.campones.id && it !in chosenRoles }
            .shuffled(random)

        val pureDefenseIds = setOf(
            DraculaTheme.alquimista.id,
            DraculaTheme.ilusionista.id,
            DraculaTheme.guardiaoDoRelogio.id,
            DraculaTheme.escudeiroLeal.id
        )
        var defenseCount = 0
        val maxDefenses = if (playerCount >= 10) 2 else 1

        for (role in villageSpecials) {
            if (chosenRoles.size >= playerCount) break
            if (role.id in pureDefenseIds) {
                if (defenseCount >= maxDefenses) continue
                defenseCount++
            }
            chosenRoles.add(role)
        }

        // 5. Completa vagas restantes com Camponês da Vila (ou outros habilitados se Camponês estiver off)
        val filler = enabledRoles.find { it.id == DraculaTheme.campones.id }
            ?: DraculaTheme.campones

        while (chosenRoles.size < playerCount) {
            chosenRoles.add(filler)
        }

        val shuffledRoles = chosenRoles.shuffled(random)
        val assignments = cleanedNames.zip(shuffledRoles).toMap()
        val counts = shuffledRoles.groupingBy { it }.eachCount()

        return SetupResult.Valid(assignments = assignments, roleCounts = counts)
    }
}
