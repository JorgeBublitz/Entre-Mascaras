package com.jogodeducao.app

import com.jogodeducao.app.game.engine.phases.NightResolver
import com.jogodeducao.app.game.shared.models.ActionTiming
import com.jogodeducao.app.game.shared.models.Faction
import com.jogodeducao.app.game.shared.models.NightAction
import com.jogodeducao.app.game.shared.models.PlayerState
import com.jogodeducao.app.game.themes.dracula.DraculaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Valida os 4 times, prioridades e ausência de contradições nas 32 classes iniciais + 4 pós-morte.
 */
class DraculaRolesRulesTest {

    @Test
    fun `todas as 32 classes iniciais e 4 pos-morte possuem ids unicos`() {
        val roles = DraculaTheme.allRoles
        val uniqueIds = roles.map { it.id }.toSet()
        val representedFactions = roles.map { it.faction }.toSet()

        assertEquals(32, roles.size)
        assertEquals(roles.size, uniqueIds.size)
        assertEquals(4, DraculaTheme.postMortemRoles.size)
        assertTrue(uniqueIds.intersect(DraculaTheme.postMortemRoleIds).isEmpty())
        assertEquals(
            setOf(Faction.VAMPIROS, Faction.VILA, Faction.ASSASSINOS, Faction.ESPECIAIS),
            representedFactions
        )
    }

    @Test
    fun `ordem de prioridade noturna respeita bloqueio defesa ataque pos-ataque e investigacao`() {
        assertTrue(DraculaTheme.sineiro.nightPriority < DraculaTheme.alquimista.nightPriority)
        assertTrue(DraculaTheme.alquimista.nightPriority < DraculaTheme.ilusionista.nightPriority)
        assertTrue(DraculaTheme.ilusionista.nightPriority < DraculaTheme.ceifador.nightPriority)
        assertTrue(DraculaTheme.ceifador.nightPriority < DraculaTheme.dracula.nightPriority)
        assertTrue(DraculaTheme.dracula.nightPriority < DraculaTheme.bruxaDoGrimorio.nightPriority)
        assertTrue(DraculaTheme.bruxaDoGrimorio.nightPriority < DraculaTheme.guardiaoDoRelogio.nightPriority)
        assertTrue(DraculaTheme.guardiaoDoRelogio.nightPriority < DraculaTheme.forjadorDeAlmas.nightPriority)
        assertTrue(DraculaTheme.forjadorDeAlmas.nightPriority < DraculaTheme.oraculoDaLua.nightPriority)
    }

    @Test
    fun `alquimista ilusionista e ceifador nao podem repetir alvo consecutivo`() {
        assertFalse(DraculaTheme.alquimista.canRepeatTargetConsecutively)
        assertFalse(DraculaTheme.ilusionista.canRepeatTargetConsecutively)
        assertFalse(DraculaTheme.ceifador.canRepeatTargetConsecutively)
    }

    @Test
    fun `ilusionista e ilimitado noturno e bruxa possui 2 usos`() {
        assertEquals(ActionTiming.NOTURNO_TODA_NOITE, DraculaTheme.ilusionista.timing)
        assertEquals(null, DraculaTheme.ilusionista.maxUses)
        assertEquals(ActionTiming.NOTURNO_LIMITADO, DraculaTheme.bruxaDoGrimorio.timing)
        assertEquals(2, DraculaTheme.bruxaDoGrimorio.maxUses)
    }

    @Test
    fun `classes com uso limitado possuem maxUses positivo`() {
        DraculaTheme.allRoles
            .filter { it.timing == ActionTiming.NOTURNO_LIMITADO }
            .forEach { role ->
                assertTrue("${role.id} deve ter maxUses > 0", (role.maxUses ?: 0) > 0)
            }
    }

    @Test
    fun `morte e anjo agem apos morrer e renascido vence ao ser ressuscitado`() {
        val deadMorte = PlayerState(1, "Morte", DraculaTheme.morte, isAlive = false, remainingUses = 1)
        val deadAnjo = PlayerState(2, "Anjo", DraculaTheme.anjo, isAlive = false, remainingUses = 2)
        val deadRenascido = PlayerState(3, "Renascido", DraculaTheme.renascido, isAlive = false)
        val medium = PlayerState(4, "Medium", DraculaTheme.mediumDoCemiterio, isAlive = true, remainingUses = 1)
        val alvoProtegido = PlayerState(5, "Alvo1", DraculaTheme.campones, isAlive = true)
        val alvoCeifado = PlayerState(6, "Alvo2", DraculaTheme.campones, isAlive = true)

        val resultProtected = NightResolver.resolve(
            players = listOf(deadMorte, deadAnjo, deadRenascido, medium, alvoProtegido, alvoCeifado),
            actions = listOf(
                NightAction.AngelPostMortemProtect(deadAnjo.id, alvoProtegido.id),
                NightAction.DeathPostMortemKill(deadMorte.id, alvoProtegido.id),
                NightAction.MediumRevive(medium.id, deadRenascido.id)
            )
        )

        assertTrue(resultProtected.killedPlayers.isEmpty())
        assertEquals(Faction.ESPECIAIS, resultProtected.immediateWinner)
        assertTrue(resultProtected.updatedPlayers.first { it.id == deadRenascido.id }.isAlive)
        assertEquals(0, resultProtected.updatedPlayers.first { it.id == deadMorte.id }.remainingUses)
        assertEquals(1, resultProtected.updatedPlayers.first { it.id == deadAnjo.id }.remainingUses)

        val alvoAmaldicoado = PlayerState(7, "Alvo3", DraculaTheme.campones, isAlive = true)
        val resultKill = NightResolver.resolve(
            players = listOf(deadMorte, alvoCeifado, alvoAmaldicoado),
            actions = listOf(NightAction.DeathPostMortemKill(deadMorte.id, alvoCeifado.id, alvoAmaldicoado.id))
        )
        assertEquals(listOf(alvoCeifado.id), resultKill.killedPlayers.map { it.id })
        assertEquals(DraculaTheme.morto.id, resultKill.updatedPlayers.first { it.id == alvoCeifado.id }.role.id)
        assertTrue(resultKill.updatedPlayers.first { it.id == alvoAmaldicoado.id }.isPoisonedPendingDeath)
    }

    @Test
    fun `sorteio pos-morte ocorre apenas com alguem que pode reviver e morto nao pode ser revivido`() {
        val medium = PlayerState(1, "Medium", DraculaTheme.mediumDoCemiterio, isAlive = true, remainingUses = 1)
        val deadCampones = PlayerState(2, "Morto1", DraculaTheme.campones, isAlive = false)
        val deadMorto = PlayerState(3, "MortoFixo", DraculaTheme.morto, isAlive = false)

        // Sem ninguém que possa reviver: morto continua com classe original
        val noReviveResult = NightResolver.resolve(
            players = listOf(deadCampones),
            actions = emptyList()
        )
        assertEquals(DraculaTheme.campones.id, noReviveResult.updatedPlayers.first().role.id)

        // Com Médium vivo e com usos: quando o sorteio dispara, morto não revivido recebe classe pós-morte
        val triggerRandom = kotlin.random.Random(1) // nextFloat() == 0.089... < 0.5f
        val raffleResult = NightResolver.resolve(
            players = listOf(medium, deadCampones),
            actions = emptyList(),
            random = triggerRandom
        )
        assertTrue(raffleResult.updatedPlayers.first { it.id == deadCampones.id }.role.id in DraculaTheme.postMortemRoleIds)

        // Quando o sorteio não dispara naquela noite, ninguém vira classe pós-morte
        val skipRandom = kotlin.random.Random(0) // nextFloat() == 0.549... >= 0.5f
        val noRaffleTonightResult = NightResolver.resolve(
            players = listOf(medium, deadCampones),
            actions = emptyList(),
            random = skipRandom
        )
        assertEquals(DraculaTheme.campones.id, noRaffleTonightResult.updatedPlayers.first { it.id == deadCampones.id }.role.id)

        // Classe Morto não pode ser ressuscitada pelo Médium
        val reviveMortoResult = NightResolver.resolve(
            players = listOf(medium, deadMorto),
            actions = listOf(NightAction.MediumRevive(medium.id, deadMorto.id))
        )
        assertFalse(reviveMortoResult.updatedPlayers.first { it.id == deadMorto.id }.isAlive)
    }

    @Test
    fun `morador da casa bloqueia vampiro e assassino ao recusar mas carrasco quebra a regra e assassinos vencem juntos`() {
        val host = PlayerState(1, "Morador", DraculaTheme.anfitriaoDaCasa, isAlive = true)
        val vamp = PlayerState(2, "Dracula", DraculaTheme.dracula, isAlive = true)
        val ceifador = PlayerState(3, "Ceifador", DraculaTheme.ceifador, isAlive = true)
        val carrasco = PlayerState(4, "Carrasco", DraculaTheme.carrascoSombrio, isAlive = true)

        // Recusar bloqueia Vampiro e Ceifador
        val refusedResult = NightResolver.resolve(
            players = listOf(host, vamp, ceifador),
            actions = listOf(
                NightAction.VampireVote(vamp.id, host.id, false),
                NightAction.AssassinAttack(ceifador.id, host.id),
                NightAction.HostDoorDecision(host.id, vamp.id, accepted = false)
            )
        )
        assertTrue(refusedResult.killedPlayers.isEmpty())

        // Carrasco Sombrio ignora recusa e mata o Morador
        val executionerResult = NightResolver.resolve(
            players = listOf(host, carrasco),
            actions = listOf(
                NightAction.ExecutionerAttack(carrasco.id, host.id),
                NightAction.HostDoorDecision(host.id, carrasco.id, accepted = false)
            )
        )
        assertEquals(listOf(host.id), executionerResult.killedPlayers.map { it.id })

        // Assassinos têm vitórias únicas/individuais (vence apenas quando sobra 1 único sobrevivente)
        val notYetSolo = com.jogodeducao.app.game.engine.victory.VictoryChecker.checkGeneralVictory(
            listOf(ceifador, carrasco, PlayerState(5, "Campones", DraculaTheme.campones, isAlive = true))
        )
        assertEquals(null, notYetSolo)
        val soloWin = com.jogodeducao.app.game.engine.victory.VictoryChecker.checkGeneralVictory(listOf(ceifador))
        assertEquals(Faction.ASSASSINOS, soloWin?.winner)
    }
}
