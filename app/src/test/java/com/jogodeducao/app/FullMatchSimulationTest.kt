package com.jogodeducao.app

import com.jogodeducao.app.game.engine.phases.NightResolver
import com.jogodeducao.app.game.shared.configuration.MatchConfig
import com.jogodeducao.app.game.shared.models.Faction
import com.jogodeducao.app.game.shared.models.MatchPhase
import com.jogodeducao.app.game.shared.models.MoonOmen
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
 * Simula 6 partidas completas ponta a ponta via MatchViewModel:
 * - Jogos 1 e 2 com validação tela a tela (MASTER_INTRO -> ROLE_REVEAL -> NIGHT_INTRO ->
 *   NIGHT_TURN [PassPhone -> Action -> Visão Privada] -> DAY_INTRO -> CHRONICLES ->
 *   DISCUSSION -> VOTING -> DAY_RESULT -> GAME_OVER).
 * - Jogos 3 a 6 com validação rápida de regras especiais, presságios e pós-morte.
 */
class FullMatchSimulationTest {

    private fun verifyAndRunRoleReveal(vm: MatchViewModel, expectedCount: Int) {
        assertEquals(MatchPhase.MASTER_INTRO, vm.uiState.value.phase)
        vm.proceedFromMasterIntro()
        assertEquals(MatchPhase.ROLE_REVEAL, vm.uiState.value.phase)
        assertEquals(expectedCount, vm.uiState.value.nightQueuePlayerIds.size)
        var seen = 0
        while (vm.uiState.value.phase == MatchPhase.ROLE_REVEAL) {
            assertFalse(vm.uiState.value.isRoleRevealed)
            assertNotNull(vm.uiState.value.currentNightPlayer)
            vm.revealNightPlayer()
            assertTrue(vm.uiState.value.isRoleRevealed)
            vm.confirmRoleRevealAndAdvance()
            seen++
        }
        assertEquals(expectedCount, seen)
        assertEquals(MatchPhase.NIGHT_INTRO, vm.uiState.value.phase)
    }

    private fun runFastRoleReveal(vm: MatchViewModel) {
        vm.proceedFromMasterIntro()
        while (vm.uiState.value.phase == MatchPhase.ROLE_REVEAL) {
            vm.revealNightPlayer()
            vm.confirmRoleRevealAndAdvance()
        }
    }

    private fun advanceNightWithNoActions(vm: MatchViewModel) {
        vm.startNightPhase()
        while (vm.uiState.value.phase == MatchPhase.NIGHT_TURN) {
            val current = vm.uiState.value.currentNightPlayer!!
            vm.revealNightPlayer()
            vm.submitNightAction(NightAction.None(current.id))
            if (vm.uiState.value.privateActionResult != null) {
                vm.confirmPrivateResultAndAdvance()
            }
        }
    }

    @Test
    fun `jogo 1 tela a tela - Adivinho Sombrio Visao Privada e Detetive`() {
        val vm = MatchViewModel()
        val config = MatchConfig(
            playerNames = listOf("Ana", "Bruno", "Carla", "Diego", "Eva", "Fábio"),
            randomRolesMode = false,
            manualRoleCounts = mapOf(
                DraculaTheme.dracula.id to 1,
                DraculaTheme.adivinhoSombrio.id to 1,
                DraculaTheme.detetiveDaCripta.id to 1,
                DraculaTheme.oraculoDaLua.id to 1,
                DraculaTheme.alquimista.id to 1,
                DraculaTheme.campones.id to 1
            ),
            ghostVoteEnabled = false
        )

        assertNull(vm.startMatch(config, random = Random(42)))
        // Blefes do Drácula: 0 a 3 classes da Vila que não estão em jogo
        val inPlayNames = vm.uiState.value.players.map { it.role.name }.toSet()
        assertTrue(vm.uiState.value.draculaBluffs.size in 0..3)
        assertTrue(vm.uiState.value.draculaBluffs.all { it.roleName !in inPlayNames })
        // Tela 1 & 2: MASTER_INTRO -> ROLE_REVEAL (cada jogador vê sua função)
        verifyAndRunRoleReveal(vm, expectedCount = 6)

        // Tela 3 & 4: NIGHT_INTRO -> NIGHT_TURN (PassPhone -> Ação -> Visão Privada)
        vm.startNightPhase()
        assertEquals(MatchPhase.NIGHT_TURN, vm.uiState.value.phase)
        val players = vm.uiState.value.players
        val oraculo = players.first { it.role.id == DraculaTheme.oraculoDaLua.id }
        val detetive = players.first { it.role.id == DraculaTheme.detetiveDaCripta.id }
        val dracula = players.first { it.role.id == DraculaTheme.dracula.id }
        val alquimista = players.first { it.role.id == DraculaTheme.alquimista.id }
        val campones = players.first { it.role.id == DraculaTheme.campones.id }

        while (vm.uiState.value.phase == MatchPhase.NIGHT_TURN) {
            assertFalse(vm.uiState.value.isRoleRevealed) // Tela PassPhone
            val current = vm.uiState.value.currentNightPlayer!!
            vm.revealNightPlayer()
            assertTrue(vm.uiState.value.isRoleRevealed) // Tela NightActionScreen

            when (current.id) {
                detetive.id -> {
                    vm.submitNightAction(
                        NightAction.DetectiveInspect(current.id, oraculo.id, alquimista.id),
                        "${oraculo.name} e ${alquimista.name}:\nSão do MESMO TIME!"
                    )
                    // Tela Visão Privada deve estar visível
                    assertNotNull(vm.uiState.value.privateActionResult)
                    assertTrue(vm.uiState.value.players.first { it.id == detetive.id }.investigationHistory.isNotEmpty())
                    vm.confirmPrivateResultAndAdvance()
                    assertNull(vm.uiState.value.privateActionResult)
                }
                oraculo.id -> {
                    vm.submitNightAction(
                        NightAction.OracleInspect(current.id, dracula.id),
                        "${dracula.name} é:\nDrácula (Vampiros)"
                    )
                    assertNotNull(vm.uiState.value.privateActionResult)
                    vm.confirmPrivateResultAndAdvance()
                }
                else -> vm.submitNightAction(NightAction.None(current.id))
            }
        }

        // Tela 5, 6, 7: DAY_INTRO -> CHRONICLES -> DISCUSSION -> VOTING
        assertEquals(MatchPhase.DAY_INTRO, vm.uiState.value.phase)
        vm.proceedFromDayIntro()
        assertEquals(MatchPhase.CHRONICLES, vm.uiState.value.phase)
        assertTrue(vm.uiState.value.lastChronicles.isNotEmpty())
        vm.proceedFromChronicles()
        assertEquals(MatchPhase.DISCUSSION, vm.uiState.value.phase)
        vm.startVoting()
        assertEquals(MatchPhase.VOTING, vm.uiState.value.phase)

        // Tela 8: VOTING com Adivinho Sombrio acertando Oráculo e errando Alquimista
        while (vm.uiState.value.phase == MatchPhase.VOTING) {
            val voter = vm.uiState.value.currentVotingPlayer!!
            if (voter.role.id == DraculaTheme.adivinhoSombrio.id) {
                vm.castShadowVoteShot(oraculo.id, DraculaTheme.oraculoDaLua.id)
                assertFalse(vm.uiState.value.players.first { it.id == oraculo.id }.isAlive)
                assertTrue(oraculo.id in vm.uiState.value.votingSniperKilledIds)

                vm.castShadowVoteShot(alquimista.id, DraculaTheme.campones.id)
                assertFalse(vm.uiState.value.players.first { it.id == voter.id }.isAlive)
                assertEquals(voter.id, vm.uiState.value.votingSniperExposedDeadId)
                vm.confirmSniperDeathAndAdvance()
            } else {
                vm.castVote(campones.id)
            }
        }

        // Tela 9: DAY_RESULT -> avança até GAME_OVER
        if (vm.uiState.value.phase == MatchPhase.DAY_RESULT) {
            assertTrue(vm.uiState.value.dayResultMessage.contains("Adivinho Sombrio"))
            vm.proceedFromDayResult()
        }
        var guard = 0
        while (vm.uiState.value.phase != MatchPhase.GAME_OVER && guard++ < 10) {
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
                MatchPhase.VOTING -> vm.castVote(vm.uiState.value.players.first { it.isAlive && it.role.faction == Faction.VILA }.id)
                MatchPhase.DAY_RESULT -> vm.proceedFromDayResult()
                else -> break
            }
        }
        assertEquals(MatchPhase.GAME_OVER, vm.uiState.value.phase)
        assertNotNull(vm.uiState.value.winner)
    }

    @Test
    fun `jogo 2 tela a tela - Especiais Cacador de Recompensas e Ladrao de Tumulos`() {
        val vm = MatchViewModel()
        val config = MatchConfig(
            playerNames = listOf("P1", "P2", "P3", "P4", "P5", "P6"),
            randomRolesMode = false,
            manualRoleCounts = mapOf(
                DraculaTheme.dracula.id to 1,
                DraculaTheme.cacadorDeRecompensas.id to 1,
                DraculaTheme.ladraoDeTumulos.id to 1,
                DraculaTheme.burgomestre.id to 1,
                DraculaTheme.campones.id to 2
            ),
            ghostVoteEnabled = false
        )

        assertNull(vm.startMatch(config, random = Random(7)))
        verifyAndRunRoleReveal(vm, expectedCount = 6)

        val bountyHunter = vm.uiState.value.players.first { it.role.id == DraculaTheme.cacadorDeRecompensas.id }
        val bountyTargetId = bountyHunter.bountyTargetId!!
        val robber = vm.uiState.value.players.first { it.role.id == DraculaTheme.ladraoDeTumulos.id }

        // NIGHT_TURN tela a tela
        vm.startNightPhase()
        assertEquals(MatchPhase.NIGHT_TURN, vm.uiState.value.phase)
        while (vm.uiState.value.phase == MatchPhase.NIGHT_TURN) {
            assertFalse(vm.uiState.value.isRoleRevealed)
            val current = vm.uiState.value.currentNightPlayer!!
            vm.revealNightPlayer()
            assertTrue(vm.uiState.value.isRoleRevealed)
            if (current.id == robber.id) {
                vm.submitNightAction(NightAction.GraveRobberMark(current.id, bountyTargetId))
            } else {
                vm.submitNightAction(NightAction.None(current.id))
            }
        }

        // DAY_INTRO -> CHRONICLES -> DISCUSSION -> VOTING -> DAY_RESULT -> GAME_OVER
        assertEquals(MatchPhase.DAY_INTRO, vm.uiState.value.phase)
        vm.proceedFromDayIntro()
        assertEquals(MatchPhase.CHRONICLES, vm.uiState.value.phase)
        vm.proceedFromChronicles()
        assertEquals(MatchPhase.DISCUSSION, vm.uiState.value.phase)
        vm.startVoting()
        assertEquals(MatchPhase.VOTING, vm.uiState.value.phase)

        while (vm.uiState.value.phase == MatchPhase.VOTING) {
            vm.castVote(bountyTargetId)
        }
        assertEquals(MatchPhase.DAY_RESULT, vm.uiState.value.phase)
        val updatedRobber = vm.uiState.value.players.first { it.id == robber.id }
        assertNotNull(updatedRobber.roleTransitionNotice)
        assertEquals(DraculaTheme.ladraoDeTumulos.id, updatedRobber.initialRole.id)

        vm.proceedFromDayResult()
        assertEquals(MatchPhase.GAME_OVER, vm.uiState.value.phase)
        assertEquals(Faction.ESPECIAIS, vm.uiState.value.winner)
    }

    @Test
    fun `jogo 3 rapido - Morador da Casa visita inocente morre sozinha e Carrasco atravessa`() {
        val vm = MatchViewModel()
        val config = MatchConfig(
            playerNames = listOf("A", "B", "C", "D", "E"),
            randomRolesMode = false,
            manualRoleCounts = mapOf(
                DraculaTheme.dracula.id to 1,
                DraculaTheme.anfitriaoDaCasa.id to 1,
                DraculaTheme.carrascoSombrio.id to 1,
                DraculaTheme.campones.id to 2
            ),
            ghostVoteEnabled = false
        )
        assertNull(vm.startMatch(config, random = Random(11)))
        runFastRoleReveal(vm)

        val host = vm.uiState.value.players.first { it.role.id == DraculaTheme.anfitriaoDaCasa.id }
        val dracula = vm.uiState.value.players.first { it.role.id == DraculaTheme.dracula.id }
        val guest = vm.uiState.value.players.first { it.role.id == DraculaTheme.campones.id }
        val carrasco = vm.uiState.value.players.first { it.role.id == DraculaTheme.carrascoSombrio.id }

        // Noite 1: Morador aceita inocente e Drácula ataca Morador -> só a visita morre!
        vm.startNightPhase()
        while (vm.uiState.value.phase == MatchPhase.NIGHT_TURN) {
            val p = vm.uiState.value.currentNightPlayer!!
            vm.revealNightPlayer()
            when (p.id) {
                host.id -> vm.submitNightAction(NightAction.HostDoorDecision(p.id, guest.id, accepted = true))
                dracula.id -> vm.submitNightAction(NightAction.VampireVote(p.id, host.id, false))
                else -> vm.submitNightAction(NightAction.None(p.id))
            }
        }
        assertTrue(vm.uiState.value.players.first { it.id == host.id }.isAlive)
        assertFalse(vm.uiState.value.players.first { it.id == guest.id }.isAlive)

        // Noite seguinte: Carrasco ataca Morador mesmo com porta recusada -> Morador cai e Carrasco vence se restar só ele
        val execRes = NightResolver.resolve(
            players = listOf(host, carrasco),
            actions = listOf(
                NightAction.HostDoorDecision(host.id, carrasco.id, accepted = false),
                NightAction.ExecutionerAttack(carrasco.id, host.id)
            )
        )
        assertFalse(execRes.updatedPlayers.first { it.id == host.id }.isAlive)
    }

    @Test
    fun `jogo 4 rapido - Incendiario da Cripta morte por fogo e vitoria imediata sem oleo em mortos`() {
        val vm = MatchViewModel()
        val config = MatchConfig(
            playerNames = listOf("I1", "I2", "I3", "I4", "I5"),
            randomRolesMode = false,
            manualRoleCounts = mapOf(
                DraculaTheme.dracula.id to 1,
                DraculaTheme.incendiarioDaCripta.id to 1,
                DraculaTheme.campones.id to 3
            ),
            ghostVoteEnabled = false
        )
        assertNull(vm.startMatch(config, random = Random(21)))
        runFastRoleReveal(vm)

        val arsonist = vm.uiState.value.players.first { it.role.id == DraculaTheme.incendiarioDaCripta.id }
        val others = vm.uiState.value.players.filter { it.id != arsonist.id }

        // Noite 1: Incendiário encharca others[0]; Drácula mata others[0]
        vm.startNightPhase()
        while (vm.uiState.value.phase == MatchPhase.NIGHT_TURN) {
            val p = vm.uiState.value.currentNightPlayer!!
            vm.revealNightPlayer()
            when (p.id) {
                arsonist.id -> vm.submitNightAction(NightAction.ArsonistOil(p.id, others[0].id))
                else -> if (p.role.id == DraculaTheme.dracula.id) {
                    vm.submitNightAction(NightAction.VampireVote(p.id, others[0].id, false))
                } else vm.submitNightAction(NightAction.None(p.id))
            }
        }
        // Morto não pode permanecer encharcado com óleo!
        val deadOiled = vm.uiState.value.players.first { it.id == others[0].id }
        assertFalse(deadOiled.isAlive)
        assertFalse(deadOiled.isOiled)

        // Simula Incendiário encharcando os 3 restantes e ateando fogo com morte especial de fogo
        val aliveOthers = vm.uiState.value.players.filter { it.isAlive && it.id != arsonist.id }.map { it.copy(isOiled = true) }
        val igniteRes = NightResolver.resolve(
            players = listOf(vm.uiState.value.players.first { it.id == arsonist.id }) + aliveOthers,
            actions = listOf(NightAction.ArsonistIgnite(arsonist.id))
        )
        assertEquals(3, igniteRes.killedPlayers.size)
        assertTrue(igniteRes.deathCauses.values.all { it.contains("Fogo") })
        assertTrue(igniteRes.chronicles.any { it.message.contains("🔥") })
    }

    @Test
    fun `jogo 5 rapido - Pos-morte com Sombras Inquietas Morte Anjo Morto e Renascido`() {
        val vm = MatchViewModel()
        val config = MatchConfig(
            playerNames = listOf("S1", "S2", "S3", "S4", "S5"),
            randomRolesMode = false,
            manualRoleCounts = mapOf(
                DraculaTheme.dracula.id to 1,
                DraculaTheme.mediumDoCemiterio.id to 1,
                DraculaTheme.campones.id to 3
            ),
            ghostVoteEnabled = false
        )
        assertNull(vm.startMatch(config, random = Random(33)))
        runFastRoleReveal(vm)
        advanceNightWithNoActions(vm)

        vm.proceedFromDayIntro()
        vm.proceedFromChronicles()
        vm.startVoting()
        val victim = vm.uiState.value.players.first { it.role.id == DraculaTheme.campones.id }
        while (vm.uiState.value.phase == MatchPhase.VOTING) {
            vm.castVote(victim.id)
        }
        vm.proceedFromDayResult()

        // Sob Sombras Inquietas, sorteio pós-morte ocorre com 100% de certeza independente da seed
        val medium = vm.uiState.value.players.first { it.role.id == DraculaTheme.mediumDoCemiterio.id }
        val night2 = NightResolver.resolve(
            players = vm.uiState.value.players,
            actions = emptyList(),
            moonOmen = MoonOmen.SOMBRAS_INQUIETAS,
            random = Random(0)
        )
        val transformed = night2.updatedPlayers.first { it.id == victim.id }
        assertTrue(transformed.role.id in DraculaTheme.postMortemRoleIds)
        assertEquals(DraculaTheme.campones.id, transformed.initialRole.id)

        // Quando vira Renascido e o Médium o revive -> vitória imediata
        val withRenascido = night2.updatedPlayers.map { if (it.id == victim.id) it.copy(role = DraculaTheme.renascido) else it }
        val night3 = NightResolver.resolve(
            players = withRenascido,
            actions = listOf(NightAction.MediumRevive(medium.id, victim.id))
        )
        assertEquals(Faction.ESPECIAIS, night3.immediateWinner)
    }

    @Test
    fun `jogo 6 rapido - Carmilla bloqueia acao e voto Lua Protetora purifica veneno e Vingador`() {
        val vm = MatchViewModel()
        val config = MatchConfig(
            playerNames = listOf("C1", "C2", "C3", "C4", "C5", "C6"),
            randomRolesMode = false,
            manualRoleCounts = mapOf(
                DraculaTheme.dracula.id to 1,
                DraculaTheme.condessaCarmilla.id to 1,
                DraculaTheme.alquimistaDaPeste.id to 1,
                DraculaTheme.vingador.id to 1,
                DraculaTheme.oraculoDaLua.id to 1,
                DraculaTheme.campones.id to 1
            ),
            ghostVoteEnabled = false
        )
        assertNull(vm.startMatch(config, random = Random(55)))
        runFastRoleReveal(vm)

        val carmilla = vm.uiState.value.players.first { it.role.id == DraculaTheme.condessaCarmilla.id }
        val plague = vm.uiState.value.players.first { it.role.id == DraculaTheme.alquimistaDaPeste.id }
        val avenger = vm.uiState.value.players.first { it.role.id == DraculaTheme.vingador.id }
        val oracle = vm.uiState.value.players.first { it.role.id == DraculaTheme.oraculoDaLua.id }
        val campones = vm.uiState.value.players.first { it.role.id == DraculaTheme.campones.id }

        // Noite 1: Carmilla anula voto de amanhã do Oráculo; Peste envenena Camponês; Vingador marca Peste
        vm.startNightPhase()
        while (vm.uiState.value.phase == MatchPhase.NIGHT_TURN) {
            val p = vm.uiState.value.currentNightPlayer!!
            vm.revealNightPlayer()
            when (p.id) {
                carmilla.id -> vm.submitNightAction(NightAction.CarmillaHypnosis(p.id, oracle.id, blockActionNextNight = false))
                plague.id -> vm.submitNightAction(NightAction.PlaguePoison(p.id, campones.id))
                avenger.id -> vm.submitNightAction(NightAction.AvengerMark(p.id, plague.id))
                else -> vm.submitNightAction(NightAction.None(p.id))
            }
        }
        assertTrue(vm.uiState.value.players.first { it.id == oracle.id }.voteBlockedTomorrow)
        assertTrue(vm.uiState.value.players.first { it.id == campones.id }.isPoisonedPendingDeath)

        // Dia 1: Oráculo tem voto bloqueado e todos eliminam o Vingador -> Peste marcada morre junto!
        vm.proceedFromDayIntro()
        vm.proceedFromChronicles()
        vm.startVoting()
        while (vm.uiState.value.phase == MatchPhase.VOTING) {
            val voter = vm.uiState.value.currentVotingPlayer!!
            if (voter.id == oracle.id) {
                assertTrue(voter.voteBlockedTomorrow)
                vm.castVote(null)
            } else {
                vm.castVote(avenger.id)
            }
        }
        assertFalse(vm.uiState.value.players.first { it.id == avenger.id }.isAlive)
        assertFalse(vm.uiState.value.players.first { it.id == plague.id }.isAlive)

        // Lua Protetora na noite seguinte purifica o veneno pendente do Camponês!
        val purified = NightResolver.resolve(
            players = vm.uiState.value.players,
            actions = emptyList(),
            moonOmen = MoonOmen.LUA_PROTETORA
        )
        assertTrue(purified.updatedPlayers.first { it.id == campones.id }.isAlive)
        assertFalse(purified.updatedPlayers.first { it.id == campones.id }.isPoisonedPendingDeath)
    }

    @Test
    fun `jogo 7 rapido - Cria Gargula Ceifador Fera Sineiro Ilusionista Escudeiro Cacadores Bruxa Guardiao e Sacerdote`() {
        val vm = MatchViewModel()
        val config = MatchConfig(
            playerNames = listOf("N1", "N2", "N3", "N4", "N5", "N6", "N7", "N8", "N9", "N10", "N11", "N12"),
            randomRolesMode = false,
            manualRoleCounts = mapOf(
                DraculaTheme.criaDeSangue.id to 1,
                DraculaTheme.gargulaDePedra.id to 1,
                DraculaTheme.ceifador.id to 1,
                DraculaTheme.licantropo.id to 1,
                DraculaTheme.sineiro.id to 1,
                DraculaTheme.ilusionista.id to 1,
                DraculaTheme.escudeiroLeal.id to 1,
                DraculaTheme.cacadorDeReliquias.id to 1,
                DraculaTheme.cacadorDeVampiros.id to 1,
                DraculaTheme.bruxaDoGrimorio.id to 1,
                DraculaTheme.guardiaoDoRelogio.id to 1,
                DraculaTheme.sacerdoteDaCapela.id to 1
            ),
            ghostVoteEnabled = false
        )
        assertNull(vm.startMatch(config, random = Random(77)))
        runFastRoleReveal(vm)

        val pMap = vm.uiState.value.players.associateBy { it.role.id }
        val cria = pMap.getValue(DraculaTheme.criaDeSangue.id)
        val gargula = pMap.getValue(DraculaTheme.gargulaDePedra.id)
        val ceifador = pMap.getValue(DraculaTheme.ceifador.id)
        val fera = pMap.getValue(DraculaTheme.licantropo.id)
        val sineiro = pMap.getValue(DraculaTheme.sineiro.id)
        val ilusionista = pMap.getValue(DraculaTheme.ilusionista.id)
        val escudeiro = pMap.getValue(DraculaTheme.escudeiroLeal.id)
        val reliquias = pMap.getValue(DraculaTheme.cacadorDeReliquias.id)
        val cacadorVamp = pMap.getValue(DraculaTheme.cacadorDeVampiros.id)
        val bruxa = pMap.getValue(DraculaTheme.bruxaDoGrimorio.id)
        val guardiao = pMap.getValue(DraculaTheme.guardiaoDoRelogio.id)
        val sacerdote = pMap.getValue(DraculaTheme.sacerdoteDaCapela.id)

        // Noite 1: Sineiro silencia Ceifador; Gárgula protege Cria; Sacerdote abençoa Guardião;
        // Escudeiro escolta Sacerdote; Ilusionista usa Espelho em Bruxa; Cria ataca Fera (absorvido pela armadura!);
        // Relíquias ataca Gargula (acerto -> Gargula cai!); Caçador de Vampiros estaca Cria (revela identidade);
        // Bruxa usa Poção da Vida e Guardião protege Sacerdote.
        val res = NightResolver.resolve(
            players = vm.uiState.value.players,
            actions = listOf(
                NightAction.Silence(sineiro.id, ceifador.id),
                NightAction.GargoyleProtect(gargula.id, cria.id),
                NightAction.PriestHolyWater(sacerdote.id, cria.id), // atordoa Cria na próxima noite
                NightAction.BodyguardProtect(escudeiro.id, sacerdote.id),
                NightAction.IllusionProtect(ilusionista.id, bruxa.id, reflectAttack = true),
                NightAction.AssassinAttack(ceifador.id, bruxa.id), // silenciado pelo Sineiro!
                NightAction.VampireVote(cria.id, fera.id, false), // Fera absorve com armadura!
                NightAction.RelicAttack(reliquias.id, gargula.id), // Gárgula é Vampiro -> morre!
                NightAction.VampireHunterStake(cacadorVamp.id, cria.id), // Estaca perfura proteção da Gárgula!
                NightAction.WitchHealAllVampires(bruxa.id),
                NightAction.ClockRewind(guardiao.id, sacerdote.id)
            )
        )
        assertFalse(res.updatedPlayers.first { it.id == gargula.id }.isAlive)
        assertFalse(res.updatedPlayers.first { it.id == cria.id }.isAlive)
        assertTrue(res.updatedPlayers.first { it.id == bruxa.id }.isAlive)
        assertTrue(res.updatedPlayers.first { it.id == fera.id }.isAlive)
        assertFalse(res.updatedPlayers.first { it.id == fera.id }.hasFeraArmor)
        assertTrue(res.chronicles.any { it.message.contains("Caçador de Vampiros") })

        // Bruxa usa Poção da Morte no Escudeiro -> como Escudeiro escolta Sacerdote, testamos também Poção da Morte
        val witchKillRes = NightResolver.resolve(
            players = res.updatedPlayers,
            actions = listOf(NightAction.WitchKill(bruxa.id, ceifador.id))
        )
        assertFalse(witchKillRes.updatedPlayers.first { it.id == ceifador.id }.isAlive)
    }

    @Test
    fun `jogo 8 rapido - Forjador Vulto Diva Arauto da Loucura e pos-morte Morte Anjo Morto`() {
        val vm = MatchViewModel()
        val config = MatchConfig(
            playerNames = listOf("F1", "F2", "F3", "F4", "F5", "F6"),
            randomRolesMode = false,
            manualRoleCounts = mapOf(
                DraculaTheme.dracula.id to 1,
                DraculaTheme.forjadorDeAlmas.id to 1,
                DraculaTheme.vultoDasMascaras.id to 1,
                DraculaTheme.martirDoSino.id to 1,
                DraculaTheme.arautoDaLoucura.id to 1,
                DraculaTheme.campones.id to 1
            ),
            ghostVoteEnabled = false
        )
        assertNull(vm.startMatch(config, random = Random(88)))
        runFastRoleReveal(vm)

        val pMap = vm.uiState.value.players.associateBy { it.role.id }
        val dracula = pMap.getValue(DraculaTheme.dracula.id)
        val forjador = pMap.getValue(DraculaTheme.forjadorDeAlmas.id)
        val vulto = pMap.getValue(DraculaTheme.vultoDasMascaras.id)
        val diva = pMap.getValue(DraculaTheme.martirDoSino.id)
        val arauto = pMap.getValue(DraculaTheme.arautoDaLoucura.id)
        val campones = pMap.getValue(DraculaTheme.campones.id)

        // Noite 1: Drácula mata Diva da Ópera -> ecoa nas Crônicas; Vulto investiga
        val night1 = NightResolver.resolve(
            players = vm.uiState.value.players,
            actions = listOf(
                NightAction.VampireVote(dracula.id, diva.id, false),
                NightAction.OracleInspect(vulto.id, dracula.id)
            )
        )
        assertFalse(night1.updatedPlayers.first { it.id == diva.id }.isAlive)
        assertTrue(night1.chronicles.any { it.message.contains("Diva da Ópera") })

        // Noite 2: Forjador consulta a causa da morte da Diva; Morte e Anjo pós-morte agem em paralelo
        val deadMorte = com.jogodeducao.app.game.shared.models.PlayerState(90, "MortePM", DraculaTheme.morte, isAlive = false, remainingUses = 1)
        val deadAnjo = com.jogodeducao.app.game.shared.models.PlayerState(91, "AnjoPM", DraculaTheme.anjo, isAlive = false, remainingUses = 2)
        val deadMorto = com.jogodeducao.app.game.shared.models.PlayerState(92, "MortoPM", DraculaTheme.morto, isAlive = false)
        val night2 = NightResolver.resolve(
            players = night1.updatedPlayers + listOf(deadMorte, deadAnjo, deadMorto),
            actions = listOf(
                NightAction.SoulForgeInspect(forjador.id, diva.id),
                NightAction.AngelPostMortemProtect(deadAnjo.id, campones.id),
                NightAction.DeathPostMortemKill(deadMorte.id, forjador.id, campones.id)
            ),
            existingDeathCauses = night1.deathCauses
        )
        assertFalse(night2.updatedPlayers.first { it.id == forjador.id }.isAlive)
        assertEquals(DraculaTheme.morto.id, night2.updatedPlayers.first { it.id == forjador.id }.role.id)
        assertTrue(night2.updatedPlayers.first { it.id == campones.id }.isAlive) // protegido pelo Anjo!

        // Dia: Arauto da Loucura é linchado na votação -> vitória imediata dos Especiais!
        val arautoWin = com.jogodeducao.app.game.engine.victory.VictoryChecker.checkAfterDayLynch(
            lynchedPlayer = arauto.copy(isAlive = false),
            players = night2.updatedPlayers
        )
        assertEquals(Faction.ESPECIAIS, arautoWin?.winner)
    }
}
