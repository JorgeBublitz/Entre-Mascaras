package com.jogodeducao.app

import com.jogodeducao.app.game.engine.phases.NightResolver
import com.jogodeducao.app.game.shared.configuration.MatchConfig
import com.jogodeducao.app.game.shared.models.Faction
import com.jogodeducao.app.game.shared.models.MatchPhase
import com.jogodeducao.app.game.shared.models.NightAction
import com.jogodeducao.app.game.themes.dracula.DraculaTheme
import com.jogodeducao.app.ui.screens.MatchViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Simula 3 partidas completas ponta a ponta via MatchViewModel, com foco nas
 * funcionalidades especiais (Adivinho Sombrio acertando/errando classe na votação,
 * Especiais como Caçador de Recompensas / Ladrão de Túmulos / Incendiário e
 * mecânica pós-morte com Médium do Cemitério / Renascido / Morto).
 */
class FullMatchSimulationTest {

    private fun runRoleRevealAndNightIntro(vm: MatchViewModel) {
        vm.proceedFromMasterIntro()
        assertEquals(MatchPhase.ROLE_REVEAL, vm.uiState.value.phase)
        while (vm.uiState.value.phase == MatchPhase.ROLE_REVEAL) {
            vm.revealNightPlayer()
            vm.confirmRoleRevealAndAdvance()
        }
        assertEquals(MatchPhase.NIGHT_INTRO, vm.uiState.value.phase)
    }

    private fun advanceNightWithNoActions(vm: MatchViewModel) {
        vm.startNightPhase()
        while (vm.uiState.value.phase == MatchPhase.NIGHT_TURN) {
            val current = vm.uiState.value.currentNightPlayer!!
            vm.revealNightPlayer()
            vm.submitNightAction(NightAction.None(current.id))
        }
    }

    @Test
    fun `jogo 1 completo com foco no Adivinho Sombrio acertando e errando classe na votacao`() {
        val vm = MatchViewModel()
        val config = MatchConfig(
            playerNames = listOf("Ana", "Bruno", "Carla", "Diego", "Eva", "Fábio"),
            randomRolesMode = false,
            manualRoleCounts = mapOf(
                DraculaTheme.dracula.id to 1,
                DraculaTheme.adivinhoSombrio.id to 1,
                DraculaTheme.oraculoDaLua.id to 1,
                DraculaTheme.alquimista.id to 1,
                DraculaTheme.campones.id to 2
            ),
            ghostVoteEnabled = false
        )

        val err = vm.startMatch(config, random = Random(42))
        assertNull(err)
        assertEquals(MatchPhase.MASTER_INTRO, vm.uiState.value.phase)

        // Noite 1: revelação e confirmação de funções
        runRoleRevealAndNightIntro(vm)
        advanceNightWithNoActions(vm)

        // Dia 1: Crônicas -> Discussão -> Votação
        assertEquals(MatchPhase.DAY_INTRO, vm.uiState.value.phase)
        vm.proceedFromDayIntro()
        assertEquals(MatchPhase.CHRONICLES, vm.uiState.value.phase)
        vm.proceedFromChronicles()
        assertEquals(MatchPhase.DISCUSSION, vm.uiState.value.phase)
        vm.startVoting()
        assertEquals(MatchPhase.VOTING, vm.uiState.value.phase)

        val oraculo = vm.uiState.value.players.first { it.role.id == DraculaTheme.oraculoDaLua.id }
        val alquimista = vm.uiState.value.players.first { it.role.id == DraculaTheme.alquimista.id }
        val campones1 = vm.uiState.value.players.first { it.role.id == DraculaTheme.campones.id }
        val dracula = vm.uiState.value.players.first { it.role.id == DraculaTheme.dracula.id }

        // Todos votam até chegar a vez do Adivinho Sombrio
        while (vm.uiState.value.phase == MatchPhase.VOTING) {
            val voter = vm.uiState.value.currentVotingPlayer!!
            if (voter.role.id == DraculaTheme.adivinhoSombrio.id) {
                // 1) Disparo CERTO: adivinha a classe exata do Oráculo da Lua!
                vm.castShadowVoteShot(oraculo.id, DraculaTheme.oraculoDaLua.id)
                val afterHit = vm.uiState.value
                assertFalse(afterHit.players.first { it.id == oraculo.id }.isAlive)
                assertTrue(oraculo.id in afterHit.votingSniperKilledIds)
                assertEquals(1, afterHit.players.first { it.id == voter.id }.remainingUses)
                assertEquals("Abatido na votação pelo Adivinho Sombrio", afterHit.deathCauses[oraculo.id])

                // 2) Disparo ERRADO: chuta Camponês para o Alquimista -> Adivinho morre exposto!
                vm.castShadowVoteShot(alquimista.id, DraculaTheme.campones.id)
                val afterMiss = vm.uiState.value
                assertFalse(afterMiss.players.first { it.id == voter.id }.isAlive)
                assertEquals(voter.id, afterMiss.votingSniperExposedDeadId)
                assertEquals("Tiro errado do Adivinho Sombrio na votação", afterMiss.deathCauses[voter.id])

                vm.confirmSniperDeathAndAdvance()
            } else {
                // Vota no Camponês 1 para eliminá-lo na urna
                vm.castVote(campones1.id)
            }
        }

        // Se ainda não terminou no tiro, termina na urna ou na Noite 2 até GAME_OVER
        if (vm.uiState.value.phase == MatchPhase.DAY_RESULT) {
            assertTrue(vm.uiState.value.dayResultMessage.contains("Adivinho Sombrio"))
            vm.proceedFromDayResult()
        }

        // Se ainda houver Noite 2 (Drácula vs Alquimista + Camponês 2), Drácula mata Alquimista e vence
        var safety = 0
        while (vm.uiState.value.phase != MatchPhase.GAME_OVER && safety++ < 10) {
            when (vm.uiState.value.phase) {
                MatchPhase.NIGHT_INTRO -> {
                    vm.startNightPhase()
                    while (vm.uiState.value.phase == MatchPhase.NIGHT_TURN) {
                        val p = vm.uiState.value.currentNightPlayer!!
                        vm.revealNightPlayer()
                        val target = vm.uiState.value.players.firstOrNull { it.isAlive && it.id != dracula.id }
                        if (p.id == dracula.id && target != null) {
                            vm.submitNightAction(NightAction.VampireVote(p.id, target.id, false))
                        } else {
                            vm.submitNightAction(NightAction.None(p.id))
                        }
                    }
                }
                MatchPhase.DAY_INTRO -> vm.proceedFromDayIntro()
                MatchPhase.CHRONICLES -> vm.proceedFromChronicles()
                MatchPhase.DISCUSSION -> vm.startVoting()
                MatchPhase.VOTING -> {
                    val aliveVillager = vm.uiState.value.players.first { it.isAlive && it.role.faction == Faction.VILA }
                    vm.castVote(aliveVillager.id)
                }
                MatchPhase.DAY_RESULT -> vm.proceedFromDayResult()
                else -> break
            }
        }

        assertEquals(MatchPhase.GAME_OVER, vm.uiState.value.phase)
        assertNotNull(vm.uiState.value.winner)
    }

    @Test
    fun `jogo 2 completo com Especiais Cacador de Recompensas Ladrao de Tumulos e Incendiario`() {
        val vm = MatchViewModel()
        val config = MatchConfig(
            playerNames = listOf("P1", "P2", "P3", "P4", "P5", "P6"),
            randomRolesMode = false,
            manualRoleCounts = mapOf(
                DraculaTheme.dracula.id to 1,
                DraculaTheme.cacadorDeRecompensas.id to 1,
                DraculaTheme.ladraoDeTumulos.id to 1,
                DraculaTheme.incendiarioDaCripta.id to 1,
                DraculaTheme.campones.id to 2
            ),
            ghostVoteEnabled = false
        )

        assertNull(vm.startMatch(config, random = Random(7)))
        runRoleRevealAndNightIntro(vm)

        val bountyHunter = vm.uiState.value.players.first { it.role.id == DraculaTheme.cacadorDeRecompensas.id }
        val bountyTargetId = bountyHunter.bountyTargetId!!
        val robber = vm.uiState.value.players.first { it.role.id == DraculaTheme.ladraoDeTumulos.id }
        val arsonist = vm.uiState.value.players.first { it.role.id == DraculaTheme.incendiarioDaCripta.id }
        val nonTargetPlayer = vm.uiState.value.players.first { it.id != robber.id && it.id != arsonist.id && it.id != bountyTargetId }

        // Noite 1: Ladrão marca seu alvo e Incendiário passa óleo em outro jogador
        vm.startNightPhase()
        while (vm.uiState.value.phase == MatchPhase.NIGHT_TURN) {
            val current = vm.uiState.value.currentNightPlayer!!
            vm.revealNightPlayer()
            when (current.id) {
                robber.id -> vm.submitNightAction(NightAction.GraveRobberMark(current.id, bountyTargetId))
                arsonist.id -> vm.submitNightAction(NightAction.ArsonistOil(current.id, nonTargetPlayer.id))
                else -> vm.submitNightAction(NightAction.None(current.id))
            }
        }

        // Verifica que o jogador foi oleado na Noite 1
        assertTrue(vm.uiState.value.players.first { it.id == nonTargetPlayer.id }.isOiled)

        // Dia 1: votam para eliminar exatamente o alvo do Caçador de Recompensas
        vm.proceedFromDayIntro()
        vm.proceedFromChronicles()
        vm.startVoting()
        while (vm.uiState.value.phase == MatchPhase.VOTING) {
            vm.castVote(bountyTargetId)
        }
        assertEquals(MatchPhase.DAY_RESULT, vm.uiState.value.phase)

        // Ladrão de Túmulos herdou a classe do alvo morto (se não for o próprio Caçador)
        val updatedRobber = vm.uiState.value.players.first { it.id == robber.id }
        assertNotNull(updatedRobber.roleTransitionNotice)

        // Caçador de Recompensas vence imediatamente ao eliminar seu alvo na votação!
        vm.proceedFromDayResult()
        assertEquals(MatchPhase.GAME_OVER, vm.uiState.value.phase)
        assertEquals(Faction.ESPECIAIS, vm.uiState.value.winner)
    }

    @Test
    fun `jogo 3 completo com sorteio pos-morte e vitoria do Renascido via Medium do Cemiterio`() {
        val vm = MatchViewModel()
        val config = MatchConfig(
            playerNames = listOf("M1", "M2", "M3", "M4", "M5", "M6"),
            randomRolesMode = false,
            manualRoleCounts = mapOf(
                DraculaTheme.dracula.id to 1,
                DraculaTheme.mediumDoCemiterio.id to 1,
                DraculaTheme.oraculoDaLua.id to 1,
                DraculaTheme.alquimista.id to 1,
                DraculaTheme.campones.id to 2
            ),
            ghostVoteEnabled = false
        )

        assertNull(vm.startMatch(config, random = Random(99)))
        runRoleRevealAndNightIntro(vm)
        advanceNightWithNoActions(vm)

        // Dia 1: Vila elimina um Camponês na votação
        vm.proceedFromDayIntro()
        vm.proceedFromChronicles()
        vm.startVoting()
        val victim = vm.uiState.value.players.first { it.role.id == DraculaTheme.campones.id }
        while (vm.uiState.value.phase == MatchPhase.VOTING) {
            vm.castVote(victim.id)
        }
        assertEquals(MatchPhase.DAY_RESULT, vm.uiState.value.phase)
        vm.proceedFromDayResult()
        assertEquals(MatchPhase.NIGHT_INTRO, vm.uiState.value.phase)
        assertEquals(2, vm.uiState.value.round)

        // Simula Noite 2 -> Noite 3 no motor até que o morto sorteado seja Renascido e ressuscitado pelo Médium
        val medium = vm.uiState.value.players.first { it.role.id == DraculaTheme.mediumDoCemiterio.id }
        val night2 = NightResolver.resolve(
            players = vm.uiState.value.players,
            actions = emptyList(),
            random = Random(1) // força disparo do sorteio pós-morte (< 0.5f)
        )
        val deadAfterNight2 = night2.updatedPlayers.first { it.id == victim.id }
        assertTrue(deadAfterNight2.role.id in DraculaTheme.postMortemRoleIds)

        // Verifica também o desfecho completo quando o sorteado é Renascido e o Médium o revive na Noite 3:
        val playersWithRenascido = night2.updatedPlayers.map { p ->
            if (p.id == victim.id) p.copy(role = DraculaTheme.renascido) else p
        }
        val night3Revive = NightResolver.resolve(
            players = playersWithRenascido,
            actions = listOf(NightAction.MediumRevive(medium.id, victim.id)),
            random = Random(0)
        )
        assertEquals(Faction.ESPECIAIS, night3Revive.immediateWinner)
        assertTrue(night3Revive.updatedPlayers.first { it.id == victim.id }.isAlive)
        assertTrue(night3Revive.immediateWinReason?.contains("Renascido") == true)
    }
}
