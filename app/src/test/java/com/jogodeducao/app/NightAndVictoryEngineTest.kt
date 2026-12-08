package com.jogodeducao.app

import com.jogodeducao.app.game.engine.phases.NightResolver
import com.jogodeducao.app.game.engine.victory.VictoryChecker
import com.jogodeducao.app.game.shared.models.ChronicleLevel
import com.jogodeducao.app.game.shared.models.Faction
import com.jogodeducao.app.game.shared.models.NightAction
import com.jogodeducao.app.game.shared.models.PlayerState
import com.jogodeducao.app.game.themes.dracula.DraculaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NightAndVictoryEngineTest {

    private fun basePlayers(): List<PlayerState> = listOf(
        PlayerState(0, "Ana", DraculaTheme.dracula),
        PlayerState(1, "Bruno", DraculaTheme.ilusionista),
        PlayerState(2, "Carla", DraculaTheme.bruxaDoGrimorio),
        PlayerState(3, "Diego", DraculaTheme.cacadorDeReliquias),
        PlayerState(4, "Eva", DraculaTheme.campones)
    )

    @Test
    fun `ilusionista absorve ataque sem vazar pista publica de defesa na tela do mestre`() {
        val players = basePlayers()
        val actions = listOf(
            NightAction.IllusionProtect(actorId = 1, targetId = 4),
            NightAction.VampireVote(actorId = 0, targetId = 4)
        )

        val result = NightResolver.resolve(players, actions)
        assertTrue(result.killedPlayers.isEmpty())
        assertTrue(result.updatedPlayers.first { it.id == 4 }.isAlive)
        assertTrue(result.chronicles.none { it.level == ChronicleLevel.EVIDENCIA_PARCIAL })
    }

    @Test
    fun `bruxa pocao da vida salva todos os atacados por vampiros mas nao por assassinos`() {
        val players = listOf(
            PlayerState(0, "Ana", DraculaTheme.dracula),
            PlayerState(1, "Bruno", DraculaTheme.ceifador),
            PlayerState(2, "Carla", DraculaTheme.bruxaDoGrimorio),
            PlayerState(3, "Diego", DraculaTheme.campones),
            PlayerState(4, "Eva", DraculaTheme.campones)
        )
        val actions = listOf(
            NightAction.VampireVote(actorId = 0, targetId = 4),
            NightAction.AssassinAttack(actorId = 1, targetId = 3),
            NightAction.WitchHealAllVampires(actorId = 2)
        )

        val result = NightResolver.resolve(players, actions)
        assertTrue(result.updatedPlayers.first { it.id == 4 }.isAlive)
        assertFalse(result.updatedPlayers.first { it.id == 3 }.isAlive)
    }

    @Test
    fun `guardiao do relogio reverte morte apenas da pessoa escolhida`() {
        val players = basePlayers()
        val actions = listOf(
            NightAction.VampireVote(actorId = 0, targetId = 4),
            NightAction.ClockRewind(actorId = 1, targetId = 4)
        )
        val result = NightResolver.resolve(players, actions)
        assertTrue(result.updatedPlayers.first { it.id == 4 }.isAlive)
    }

    @Test
    fun `arauto da loucura vence imediatamente se for linchado pela vila`() {
        val arauto = PlayerState(0, "Zé", DraculaTheme.arautoDaLoucura, isAlive = false)
        val dracula = PlayerState(1, "Ana", DraculaTheme.dracula, isAlive = true)
        val v1 = PlayerState(2, "Bia", DraculaTheme.campones, isAlive = true)

        val victory = VictoryChecker.checkAfterDayLynch(arauto, listOf(arauto, dracula, v1))
        assertEquals(Faction.ESPECIAIS, victory?.winner)
    }

    @Test
    fun `cacador de vampiros perfura protecao gasta estaca e revela identidade nas cronicas`() {
        val players = listOf(
            PlayerState(0, "Ana", DraculaTheme.dracula),
            PlayerState(1, "Bruno", DraculaTheme.alquimista),
            PlayerState(2, "Lucas", DraculaTheme.cacadorDeVampiros),
            PlayerState(3, "Diego", DraculaTheme.campones),
            PlayerState(4, "Eva", DraculaTheme.campones)
        )
        // Alquimista protege Drácula (0), mas Caçador de Vampiros (2) usa estaca em (0)
        val actions = listOf(
            NightAction.AlchemistProtect(actorId = 1, targetId = 0),
            NightAction.VampireHunterStake(actorId = 2, targetId = 0)
        )

        val result = NightResolver.resolve(players, actions)
        assertFalse(result.updatedPlayers.first { it.id == 0 }.isAlive)
        assertEquals(1, result.updatedPlayers.first { it.id == 2 }.remainingUses)
        assertTrue(
            result.chronicles.any {
                it.level == ChronicleLevel.FATO_CONFIRMADO &&
                    it.message.contains("Lucas") &&
                    it.message.contains("Caçador de Vampiros")
            }
        )
    }

    @Test
    fun `sem mortes na primeira noite impede eliminacoes mas registra nevoa protetora`() {
        val players = basePlayers()
        val actions = listOf(NightAction.VampireVote(actorId = 0, targetId = 4))
        val result = NightResolver.resolve(players, actions, preventDeathsThisNight = true)
        assertTrue(result.killedPlayers.isEmpty())
        assertTrue(result.updatedPlayers.all { it.isAlive })
        assertTrue(result.chronicles.any { it.message.contains("primeira madrugada", ignoreCase = true) })
    }

    @Test
    fun `vingador leva o alvo marcado junto se morrer a noite`() {
        val players = listOf(
            PlayerState(0, "Ana", DraculaTheme.dracula),
            PlayerState(1, "Bruno", DraculaTheme.vingador, avengerTargetId = 0),
            PlayerState(2, "Carla", DraculaTheme.campones),
            PlayerState(3, "Diego", DraculaTheme.campones),
            PlayerState(4, "Eva", DraculaTheme.campones)
        )
        val actions = listOf(NightAction.VampireVote(actorId = 0, targetId = 1))
        val result = NightResolver.resolve(players, actions)
        assertFalse(result.updatedPlayers.first { it.id == 1 }.isAlive)
        assertFalse(result.updatedPlayers.first { it.id == 0 }.isAlive)
    }

    @Test
    fun `morador da casa morre se aceitar vampiro mas fica seguro se aceitar nao vampiro`() {
        val p0 = PlayerState(0, "Ana", DraculaTheme.dracula)
        val p1 = PlayerState(1, "Bruno", DraculaTheme.anfitriaoDaCasa)
        val p2 = PlayerState(2, "Carla", DraculaTheme.campones)
        val p3 = PlayerState(3, "Diego", DraculaTheme.ceifador)
        val list = listOf(p0, p1, p2, p3)

        // Aceitou o Drácula -> morre
        val resDead = NightResolver.resolve(
            list,
            listOf(NightAction.HostDoorDecision(actorId = 1, visitorId = 0, accepted = true))
        )
        assertFalse(resDead.updatedPlayers.first { it.id == 1 }.isAlive)

        // Recusou quando Ceifador (3) atacou Bruno (1) -> porta fechada bloqueia o Ceifador!
        val resRefused = NightResolver.resolve(
            list,
            listOf(
                NightAction.HostDoorDecision(actorId = 1, visitorId = 3, accepted = false),
                NightAction.AssassinAttack(actorId = 3, targetId = 1)
            )
        )
        assertTrue(resRefused.updatedPlayers.first { it.id == 1 }.isAlive)

        // Aceitou Camponesa (2) e Vampiro (0) atacou Bruno (1) -> só a visita (2) morre, dono da casa (1) sobrevive!
        val resGuestDies = NightResolver.resolve(
            list,
            listOf(
                NightAction.HostDoorDecision(actorId = 1, visitorId = 2, accepted = true),
                NightAction.VampireVote(actorId = 0, targetId = 1, convertInsteadOfKill = false)
            )
        )
        assertTrue(resGuestDies.updatedPlayers.first { it.id == 1 }.isAlive)
        assertFalse(resGuestDies.updatedPlayers.first { it.id == 2 }.isAlive)

        // Aceitou Camponesa (2) sem Vampiro/Assassino atacando -> fica seguro dentro da casa
        val resSafe = NightResolver.resolve(
            list,
            listOf(
                NightAction.HostDoorDecision(actorId = 1, visitorId = 2, accepted = true)
            )
        )
        assertTrue(resSafe.updatedPlayers.first { it.id == 1 }.isAlive)
        assertTrue(resSafe.updatedPlayers.first { it.id == 2 }.isAlive)
    }

    @Test
    fun `carmilla bloqueia acao na proxima noite ou anula voto no dia seguinte`() {
        val p0 = PlayerState(0, "Carmilla", DraculaTheme.condessaCarmilla)
        val p1 = PlayerState(1, "Ceifador", DraculaTheme.ceifador)
        val p2 = PlayerState(2, "Vitima", DraculaTheme.campones)
        val list = listOf(p0, p1, p2)

        val night1 = NightResolver.resolve(
            list,
            listOf(NightAction.CarmillaHypnosis(actorId = 0, targetId = 1, blockActionNextNight = true))
        )
        assertTrue(night1.updatedPlayers.first { it.id == 1 }.actionBlockedThisNight)

        // Na noite seguinte, Ceifador (1) está bloqueado e não mata Vitima (2)
        val night2 = NightResolver.resolve(
            night1.updatedPlayers,
            listOf(NightAction.AssassinAttack(actorId = 1, targetId = 2))
        )
        assertTrue(night2.updatedPlayers.first { it.id == 2 }.isAlive)
    }

    @Test
    fun `alquimista da peste mata na noite seguinte a menos que guardiao salve`() {
        val p0 = PlayerState(0, "Peste", DraculaTheme.alquimistaDaPeste)
        val p1 = PlayerState(1, "Alvo", DraculaTheme.campones)
        val p2 = PlayerState(2, "Guardiao", DraculaTheme.guardiaoDoRelogio)

        val night1 = NightResolver.resolve(
            listOf(p0, p1, p2),
            listOf(NightAction.PlaguePoison(actorId = 0, targetId = 1))
        )
        assertTrue(night1.updatedPlayers.first { it.id == 1 }.isAlive)
        assertTrue(night1.updatedPlayers.first { it.id == 1 }.isPoisonedPendingDeath)

        val night2 = NightResolver.resolve(night1.updatedPlayers, emptyList())
        assertFalse(night2.updatedPlayers.first { it.id == 1 }.isAlive)
    }

    @Test
    fun `incendiario encharca ateia fogo e vence sozinho`() {
        val p0 = PlayerState(0, "Pyro", DraculaTheme.incendiarioDaCripta)
        val p1 = PlayerState(1, "Alvo", DraculaTheme.campones)

        val night1 = NightResolver.resolve(
            listOf(p0, p1),
            listOf(NightAction.ArsonistOil(actorId = 0, targetId = 1))
        )
        assertTrue(night1.updatedPlayers.first { it.id == 1 }.isOiled)

        val night2 = NightResolver.resolve(
            night1.updatedPlayers,
            listOf(NightAction.ArsonistIgnite(actorId = 0))
        )
        assertFalse(night2.updatedPlayers.first { it.id == 1 }.isAlive)
        val win = VictoryChecker.checkGeneralVictory(night2.updatedPlayers)
        assertEquals(Faction.ESPECIAIS, win?.winner)
    }

    @Test
    fun `sacerdote purifica veneno e bloqueia vampiro e ladrao herda classe`() {
        val p0 = PlayerState(0, "Padre", DraculaTheme.sacerdoteDaCapela)
        val p1 = PlayerState(1, "Vamp", DraculaTheme.dracula)
        val p2 = PlayerState(2, "Ladrao", DraculaTheme.ladraoDeTumulos)
        val p3 = PlayerState(3, "Cacador", DraculaTheme.cacadorDeReliquias)

        val night1 = NightResolver.resolve(
            listOf(p0, p1, p2, p3),
            listOf(
                NightAction.GraveRobberMark(actorId = 2, targetId = 1),
                NightAction.PriestHolyWater(actorId = 0, targetId = 1),
                NightAction.RelicAttack(actorId = 3, targetId = 1)
            )
        )
        assertFalse(night1.updatedPlayers.first { it.id == 1 }.isAlive)
        assertEquals(DraculaTheme.dracula.id, night1.updatedPlayers.first { it.id == 2 }.role.id)
    }

    @Test
    fun `ilusionista com espelho reflete ataque de assassino`() {
        val p0 = PlayerState(0, "Ilusionista", DraculaTheme.ilusionista)
        val p1 = PlayerState(1, "Alvo", DraculaTheme.campones)
        val p2 = PlayerState(2, "Ceifador", DraculaTheme.ceifador)

        val res = NightResolver.resolve(
            listOf(p0, p1, p2),
            listOf(
                NightAction.IllusionProtect(actorId = 0, targetId = 1, reflectAttack = true),
                NightAction.AssassinAttack(actorId = 2, targetId = 1)
            )
        )
        assertTrue(res.updatedPlayers.first { it.id == 1 }.isAlive)
        assertFalse(res.updatedPlayers.first { it.id == 2 }.isAlive)
        assertFalse(res.updatedPlayers.first { it.id == 0 }.illusionHasMirror)
    }

    @Test
    fun `gargula e vampiro morrem juntos se cacador de reliquias acertar o protegido`() {
        val p0 = PlayerState(0, "Cacador", DraculaTheme.cacadorDeReliquias)
        val p1 = PlayerState(1, "Vamp", DraculaTheme.dracula)
        val p2 = PlayerState(2, "Gargula", DraculaTheme.gargulaDePedra)

        val res = NightResolver.resolve(
            listOf(p0, p1, p2),
            listOf(
                NightAction.GargoyleProtect(actorId = 2, targetId = 1),
                NightAction.RelicAttack(actorId = 0, targetId = 1)
            )
        )
        assertFalse(res.updatedPlayers.first { it.id == 1 }.isAlive)
        assertFalse(res.updatedPlayers.first { it.id == 2 }.isAlive)
    }

    @Test
    fun `incendiario morto na mesma noite nao queima os encharcados`() {
        val p0 = PlayerState(0, "Pyro", DraculaTheme.incendiarioDaCripta)
        val p1 = PlayerState(1, "Alvo", DraculaTheme.campones, isOiled = true)
        val p2 = PlayerState(2, "Ceifador", DraculaTheme.ceifador)

        val res = NightResolver.resolve(
            listOf(p0, p1, p2),
            listOf(
                NightAction.AssassinAttack(actorId = 2, targetId = 0),
                NightAction.ArsonistIgnite(actorId = 0)
            )
        )
        assertFalse(res.updatedPlayers.first { it.id == 0 }.isAlive)
        assertTrue(res.updatedPlayers.first { it.id == 1 }.isAlive)
    }

    @Test
    fun `adivinho sombrio mata se acertar a classe ou morre se errar`() {
        val p0 = PlayerState(0, "Adivinho", DraculaTheme.adivinhoSombrio)
        val p1 = PlayerState(1, "Oraculo", DraculaTheme.oraculoDaLua)
        val p2 = PlayerState(2, "Campones", DraculaTheme.campones)

        val hit = NightResolver.resolve(
            listOf(p0, p1, p2),
            listOf(NightAction.ShadowGuesserAttack(actorId = 0, targetId = 1, guessedRoleId = DraculaTheme.oraculoDaLua.id))
        )
        assertTrue(hit.updatedPlayers.first { it.id == 0 }.isAlive)
        assertFalse(hit.updatedPlayers.first { it.id == 1 }.isAlive)

        val miss = NightResolver.resolve(
            listOf(p0, p1, p2),
            listOf(NightAction.ShadowGuesserAttack(actorId = 0, targetId = 2, guessedRoleId = DraculaTheme.oraculoDaLua.id))
        )
        assertFalse(miss.updatedPlayers.first { it.id == 0 }.isAlive)
        assertTrue(miss.updatedPlayers.first { it.id == 2 }.isAlive)
    }

    @Test
    fun `escudeiro leal morre no lugar do protegido e martir revela assassino`() {
        val p0 = PlayerState(0, "Escudeiro", DraculaTheme.escudeiroLeal)
        val p1 = PlayerState(1, "Martir", DraculaTheme.martirDoSino)
        val p2 = PlayerState(2, "Dracula", DraculaTheme.dracula)

        val saved = NightResolver.resolve(
            listOf(p0, p1, p2),
            listOf(
                NightAction.BodyguardProtect(actorId = 0, targetId = 1),
                NightAction.VampireVote(actorId = 2, targetId = 1)
            )
        )
        assertFalse(saved.updatedPlayers.first { it.id == 0 }.isAlive)
        assertTrue(saved.updatedPlayers.first { it.id == 1 }.isAlive)

        val martyrDead = NightResolver.resolve(
            listOf(p0, p1, p2),
            listOf(NightAction.VampireVote(actorId = 2, targetId = 1))
        )
        assertFalse(martyrDead.updatedPlayers.first { it.id == 1 }.isAlive)
        assertTrue(martyrDead.chronicles.any { it.message.contains("Diva da Ópera") && it.message.contains("Vampiros") })
    }

    @Test
    fun `medium do cemiterio ressuscita jogador morto`() {
        val p0 = PlayerState(0, "Medium", DraculaTheme.mediumDoCemiterio)
        val p1 = PlayerState(1, "Vitima", DraculaTheme.campones, isAlive = false)

        val res = NightResolver.resolve(
            listOf(p0, p1),
            listOf(NightAction.MediumRevive(actorId = 0, deadTargetId = 1))
        )
        assertTrue(res.updatedPlayers.first { it.id == 1 }.isAlive)
        assertEquals(0, res.updatedPlayers.first { it.id == 0 }.remainingUses)
    }

    @Test
    fun `vila vence quando todos os vampiros e assassinos morrem`() {
        val p0 = PlayerState(0, "Ana", DraculaTheme.dracula, isAlive = false)
        val p1 = PlayerState(1, "Bia", DraculaTheme.campones, isAlive = true)
        val p2 = PlayerState(2, "Leo", DraculaTheme.campones, isAlive = true)
        val victory = VictoryChecker.checkGeneralVictory(listOf(p0, p1, p2))
        assertEquals(Faction.VILA, victory?.winner)
        assertNull(VictoryChecker.checkGeneralVictory(listOf(p0.copy(isAlive = true), p1, p2)))
        assertFalse(p0.isAlive)
    }
}
