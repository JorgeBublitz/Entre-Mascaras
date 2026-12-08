package com.jogodeducao.app

import com.jogodeducao.app.game.shared.configuration.MatchConfig
import com.jogodeducao.app.game.shared.models.Faction
import com.jogodeducao.app.game.shared.models.MatchPhase
import com.jogodeducao.app.game.shared.models.NightAction
import com.jogodeducao.app.game.themes.dracula.DraculaTheme
import com.jogodeducao.app.ui.screens.MatchViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RoleDistributionFlowTest {

    @Test
    fun `fluxo completo da noite 1 passa pelos jogadores e avanca para o dia`() {
        val vm = MatchViewModel()
        val players = listOf("Ana", "Bruno", "Carla", "Diego", "Eva")
        val config = MatchConfig(
            playerNames = players,
            enabledRoleIds = setOf(
                DraculaTheme.dracula.id,
                DraculaTheme.criaDeSangue.id,
                DraculaTheme.alquimista.id,
                DraculaTheme.oraculoDaLua.id,
                DraculaTheme.campones.id
            )
        )

        val error = vm.startMatch(config, random = Random(7))
        assertNull(error)
        assertEquals(MatchPhase.MASTER_INTRO, vm.uiState.value.phase)

        vm.proceedFromMasterIntro()
        assertEquals(MatchPhase.ROLE_REVEAL, vm.uiState.value.phase)

        players.forEachIndexed { index, expectedName ->
            val revealState = vm.uiState.value
            assertEquals(index, revealState.nightQueueIndex)
            assertEquals(expectedName, revealState.currentNightPlayer?.name)
            assertFalse(revealState.isRoleRevealed)

            vm.revealNightPlayer()
            assertTrue(vm.uiState.value.isRoleRevealed)
            vm.confirmRoleRevealAndAdvance()
        }
        assertEquals(MatchPhase.NIGHT_INTRO, vm.uiState.value.phase)

        vm.startNightPhase()
        assertEquals(MatchPhase.NIGHT_TURN, vm.uiState.value.phase)

        players.forEachIndexed { index, expectedName ->
            val state = vm.uiState.value
            assertEquals(index, state.nightQueueIndex)
            assertEquals(expectedName, state.currentNightPlayer?.name)
            assertFalse(state.isRoleRevealed)

            vm.revealNightPlayer()
            assertTrue(vm.uiState.value.isRoleRevealed)

            val current = vm.uiState.value.currentNightPlayer!!
            val allies = vm.uiState.value.vampireAlliesForCurrentPlayer
            if (current.role.faction != Faction.VAMPIROS) {
                assertTrue(allies.isEmpty())
            }

            vm.submitNightAction(NightAction.None(current.id), null)
            if (vm.uiState.value.privateActionResult != null) {
                vm.confirmPrivateResultAndAdvance()
            }
        }

        assertEquals(MatchPhase.DAY_INTRO, vm.uiState.value.phase)
        vm.proceedFromDayIntro()
        assertEquals(MatchPhase.CHRONICLES, vm.uiState.value.phase)
    }

    @Test
    fun `diva da opera interrompe a noite ao sofrer ataque letal`() {
        val vm = MatchViewModel()
        val players = listOf("P1", "P2", "P3", "P4", "P5", "P6")
        val config = MatchConfig(
            playerNames = players,
            noFirstNightDeaths = false,
            enabledRoleIds = setOf(
                DraculaTheme.dracula.id,
                DraculaTheme.martirDoSino.id,
                DraculaTheme.campones.id
            )
        )
        assertNull(vm.startMatch(config, random = Random(11)))
        vm.proceedFromMasterIntro()
        repeat(players.size) {
            vm.revealNightPlayer()
            vm.confirmRoleRevealAndAdvance()
        }
        vm.startNightPhase()

        val dracula = vm.uiState.value.players.first { it.role.id == DraculaTheme.dracula.id }
        val diva = vm.uiState.value.players.first { it.role.id == DraculaTheme.martirDoSino.id }

        var steps = 0
        while (vm.uiState.value.phase == MatchPhase.NIGHT_TURN && steps < players.size) {
            val current = vm.uiState.value.currentNightPlayer!!
            vm.revealNightPlayer()
            val action = if (current.id == dracula.id) {
                NightAction.VampireVote(current.id, diva.id, convertInsteadOfKill = false)
            } else {
                NightAction.None(current.id)
            }
            vm.submitNightAction(action, null)
            if (vm.uiState.value.privateActionResult != null) {
                vm.confirmPrivateResultAndAdvance()
            }
            steps++
        }

        assertEquals(MatchPhase.DAY_INTRO, vm.uiState.value.phase)
        assertFalse(vm.uiState.value.players.first { it.id == diva.id }.isAlive)
        assertTrue(vm.uiState.value.lastChronicles.any { it.message.startsWith("Último eco da Diva da Ópera!") })
    }

    @Test
    fun `adivinho sombrio acerta alvo e erra entregando identidade na votacao`() {
        val vm = MatchViewModel()
        val players = listOf("A", "B", "C", "D", "E", "F")
        val config = MatchConfig(
            playerNames = players,
            enabledRoleIds = setOf(
                DraculaTheme.adivinhoSombrio.id,
                DraculaTheme.dracula.id,
                DraculaTheme.oraculoDaLua.id,
                DraculaTheme.campones.id
            )
        )
        assertNull(vm.startMatch(config, random = Random(3)))
        vm.proceedFromMasterIntro()
        repeat(players.size) {
            vm.revealNightPlayer()
            vm.confirmRoleRevealAndAdvance()
        }
        vm.startNightPhase()
        while (vm.uiState.value.phase == MatchPhase.NIGHT_TURN) {
            val current = vm.uiState.value.currentNightPlayer!!
            vm.revealNightPlayer()
            vm.submitNightAction(NightAction.None(current.id), null)
            if (vm.uiState.value.privateActionResult != null) {
                vm.confirmPrivateResultAndAdvance()
            }
        }
        vm.proceedFromDayIntro()
        vm.proceedFromChronicles()
        vm.startVoting()

        val sniper = vm.uiState.value.players.first { it.role.id == DraculaTheme.adivinhoSombrio.id }
        val oracle = vm.uiState.value.players.firstOrNull { it.role.id == DraculaTheme.oraculoDaLua.id }
            ?: vm.uiState.value.players.first { it.id != sniper.id }

        // Avança até a vez do Adivinho Sombrio
        while (vm.uiState.value.currentVotingPlayer?.id != sniper.id) {
            vm.castVote(null)
        }

        // Acerta a classe do alvo
        vm.castShadowVoteShot(oracle.id, oracle.role.id)
        assertFalse(vm.uiState.value.players.first { it.id == oracle.id }.isAlive)
        assertTrue(oracle.id in vm.uiState.value.votingSniperKilledIds)
        assertNull(vm.uiState.value.votingSniperExposedDeadId)

        // Erra a classe no segundo disparo e entrega o atirador na hora
        val wrongTarget = vm.uiState.value.players.first { it.isAlive && it.id != sniper.id }
        val wrongGuessId = if (wrongTarget.role.id == DraculaTheme.campones.id) {
            DraculaTheme.dracula.id
        } else {
            DraculaTheme.campones.id
        }
        vm.castShadowVoteShot(wrongTarget.id, wrongGuessId)
        assertFalse(vm.uiState.value.players.first { it.id == sniper.id }.isAlive)
        assertEquals(sniper.id, vm.uiState.value.votingSniperExposedDeadId)
    }

    @Test
    fun `voto fantasma permite morto votar uma unica vez e guardar se pular`() {
        val vm = MatchViewModel()
        val players = listOf("A", "B", "C", "D", "E")
        val config = MatchConfig(
            playerNames = players,
            ghostVoteEnabled = true,
            enabledRoleIds = setOf(
                DraculaTheme.dracula.id,
                DraculaTheme.campones.id
            )
        )
        assertNull(vm.startMatch(config, random = Random(9)))
        vm.proceedFromMasterIntro()
        repeat(players.size) {
            vm.revealNightPlayer()
            vm.confirmRoleRevealAndAdvance()
        }
        vm.startNightPhase()
        val dracula = vm.uiState.value.players.first { it.role.id == DraculaTheme.dracula.id }
        val victim = vm.uiState.value.players.first { it.id != dracula.id }
        while (vm.uiState.value.phase == MatchPhase.NIGHT_TURN) {
            val current = vm.uiState.value.currentNightPlayer!!
            vm.revealNightPlayer()
            val action = if (current.id == dracula.id) {
                NightAction.VampireVote(current.id, victim.id, convertInsteadOfKill = false)
            } else {
                NightAction.None(current.id)
            }
            vm.submitNightAction(action, null)
        }
        vm.proceedFromDayIntro()
        vm.proceedFromChronicles()
        vm.startVoting()

        // Morto entra na fila de votação com hasGhostVote = true
        assertTrue(victim.id in vm.uiState.value.votingQueueIds)
        while (vm.uiState.value.currentVotingPlayer?.id != victim.id) {
            vm.castVote(null)
        }
        // Usa o voto fantasma em um jogador vivo
        val target = vm.uiState.value.players.first { it.isAlive }
        vm.castVote(target.id)
        assertFalse(vm.uiState.value.players.first { it.id == victim.id }.hasGhostVote)

        // Finaliza votação e avança para o dia seguinte para conferir que não entra mais na fila
        while (vm.uiState.value.phase == MatchPhase.VOTING) {
            vm.castVote(null)
        }
        vm.proceedFromDayResult()
        if (vm.uiState.value.phase == MatchPhase.NIGHT_INTRO) {
            vm.startNightPhase()
            while (vm.uiState.value.phase == MatchPhase.NIGHT_TURN) {
                val current = vm.uiState.value.currentNightPlayer!!
                vm.revealNightPlayer()
                vm.submitNightAction(NightAction.None(current.id), null)
            }
            vm.proceedFromDayIntro()
            vm.proceedFromChronicles()
            vm.startVoting()
            assertFalse(victim.id in vm.uiState.value.votingQueueIds)
        }
    }
}
