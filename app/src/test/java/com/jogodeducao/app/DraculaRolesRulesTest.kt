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
 * Valida os 4 times, prioridades e ausência de contradições nas 35 classes.
 */
class DraculaRolesRulesTest {

    @Test
    fun `todas as 35 classes possuem ids unicos e os 4 times estao representados`() {
        val roles = DraculaTheme.allRoles
        val uniqueIds = roles.map { it.id }.toSet()
        val representedFactions = roles.map { it.faction }.toSet()

        assertEquals(35, roles.size)
        assertEquals(roles.size, uniqueIds.size)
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

        val resultKill = NightResolver.resolve(
            players = listOf(deadMorte, alvoCeifado),
            actions = listOf(NightAction.DeathPostMortemKill(deadMorte.id, alvoCeifado.id))
        )
        assertEquals(listOf(alvoCeifado.id), resultKill.killedPlayers.map { it.id })
    }
}
