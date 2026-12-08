package com.jogodeducao.app

import com.jogodeducao.app.data.local.AppDatabase
import com.jogodeducao.app.game.engine.setup.MatchSetupGenerator
import com.jogodeducao.app.game.engine.setup.SetupResult
import com.jogodeducao.app.game.shared.configuration.MatchConfig
import com.jogodeducao.app.game.shared.models.Faction
import com.jogodeducao.app.game.themes.dracula.DraculaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MatchSetupAndRandomizerTest {

    @Test
    fun `rejeita menos de 5 jogadores e nomes duplicados`() {
        val fewPlayers = MatchConfig(
            playerNames = listOf("Ana", "Bruno", "Carla", "Diego"),
            enabledRoleIds = DraculaTheme.allRoles.map { it.id }.toSet()
        )
        assertTrue(MatchSetupGenerator.generate(fewPlayers) is SetupResult.Invalid)

        val duplicateNames = MatchConfig(
            playerNames = listOf("Ana", "ana", "Carla", "Diego", "Eva"),
            enabledRoleIds = DraculaTheme.allRoles.map { it.id }.toSet()
        )
        assertTrue(MatchSetupGenerator.generate(duplicateNames) is SetupResult.Invalid)
    }

    @Test
    fun `exige pelo menos um antagonista habilitado`() {
        val onlyVillage = MatchConfig(
            playerNames = listOf("P1", "P2", "P3", "P4", "P5"),
            enabledRoleIds = setOf(DraculaTheme.campones.id, DraculaTheme.alquimista.id)
        )
        assertTrue(MatchSetupGenerator.generate(onlyVillage) is SetupResult.Invalid)
    }

    @Test
    fun `biblioteca padrao contem exatamente os 6 jogadores iniciais`() {
        assertEquals(
            listOf("Jogador 1", "Jogador 2", "Jogador 3", "Jogador 4", "Jogador 5", "Jogador 6"),
            AppDatabase.DEFAULT_LIBRARY_NAMES
        )
    }

    @Test
    fun `dracula pode comecar solo sem crias de sangue em sorteios aleatorios`() {
        val players = (1..8).map { "Jogador $it" }
        val config = MatchConfig(
            playerNames = players,
            enabledRoleIds = DraculaTheme.allRoles.map { it.id }.toSet()
        )
        val sawSoloDracula = (1..30).any { seed ->
            val result = MatchSetupGenerator.generate(config, random = Random(seed)) as SetupResult.Valid
            val vamps = result.assignments.values.filter { it.faction == Faction.VAMPIROS }
            vamps.size == 1 && vamps.first().id == DraculaTheme.dracula.id
        }
        assertTrue(sawSoloDracula)
    }

    @Test
    fun `respeita teto de 3 vampiros e maximo de 1 dracula com 14 jogadores`() {
        val players = (1..14).map { "Jogador $it" }
        val config = MatchConfig(
            playerNames = players,
            enabledRoleIds = DraculaTheme.allRoles.map { it.id }.toSet()
        )
        val result = MatchSetupGenerator.generate(config, random = Random(42))
        assertTrue(result is SetupResult.Valid)

        val valid = result as SetupResult.Valid
        assertEquals(14, valid.assignments.size)

        val draculaCount = valid.assignments.values.count { it.id == DraculaTheme.dracula.id }
        val vampireCount = valid.assignments.values.count { it.faction == Faction.VAMPIROS }

        assertTrue(draculaCount <= 1)
        assertTrue(vampireCount <= DraculaTheme.MAX_VAMPIRES)
    }

    @Test
    fun `garante maioria da vila e equilibrio entre vampiros e assassinos com 6 jogadores`() {
        val players = listOf("Jogador 1", "Jogador 2", "Jogador 3", "Jogador 4", "Jogador 5", "Jogador 6")
        val config = MatchConfig(
            playerNames = players,
            enabledRoleIds = DraculaTheme.allRoles.map { it.id }.toSet()
        )
        repeat(30) { seed ->
            val valid = MatchSetupGenerator.generate(config, random = Random(seed)) as SetupResult.Valid
            val vamps = valid.assignments.values.count { it.faction == Faction.VAMPIROS }
            val assassins = valid.assignments.values.count { it.faction == Faction.ASSASSINOS }
            val enemies = vamps + assassins
            assertTrue("Com 6 jogadores, inimigos ($enemies) deve ser <= 2", enemies <= 2)
        }
    }
}
