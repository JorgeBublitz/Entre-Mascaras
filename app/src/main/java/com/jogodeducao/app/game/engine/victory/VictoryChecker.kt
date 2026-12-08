package com.jogodeducao.app.game.engine.victory

import com.jogodeducao.app.game.shared.models.Faction
import com.jogodeducao.app.game.shared.models.PlayerState

data class VictoryResult(
    val winner: Faction,
    val reason: String
)

/**
 * Avalia deterministicamente as condições de vitória entre os 4 times.
 */
object VictoryChecker {

    fun checkAfterDayLynch(lynchedPlayer: PlayerState?, players: List<PlayerState>): VictoryResult? {
        if (lynchedPlayer != null && lynchedPlayer.role.id == "arauto_loucura") {
            return VictoryResult(
                winner = Faction.ESPECIAIS,
                reason = "${lynchedPlayer.name} (${lynchedPlayer.role.name}) enganou a vila e foi condenado!"
            )
        }
        if (lynchedPlayer != null) {
            val bountyWinner = players.firstOrNull {
                it.isAlive && it.role.id == "cacador_recompensas" && it.bountyTargetId == lynchedPlayer.id
            }
            if (bountyWinner != null) {
                return VictoryResult(
                    winner = Faction.ESPECIAIS,
                    reason = "${bountyWinner.name} (Caçador de Recompensas) cumpriu o contrato ao eliminar ${lynchedPlayer.name}!"
                )
            }
        }
        return checkGeneralVictory(players)
    }

    fun checkGeneralVictory(players: List<PlayerState>): VictoryResult? {
        val alive = players.filter { it.isAlive }
        val vampires = alive.filter { it.role.faction == Faction.VAMPIROS }
        val assassins = alive.filter { it.role.faction == Faction.ASSASSINOS }
        val soloKillers = alive.filter { it.role.id == "incendiario_cripta" }

        if (alive.size == 1 && soloKillers.size == 1) {
            return VictoryResult(
                winner = Faction.ESPECIAIS,
                reason = "${soloKillers.first().name} (Incendiário da Cripta) reduziu a vila a cinzas e venceu sozinho!"
            )
        }

        if (vampires.isEmpty() && assassins.isEmpty() && soloKillers.isEmpty()) {
            return VictoryResult(
                winner = Faction.VILA,
                reason = "Todos os Vampiros e Assassinos foram eliminados. A vila está livre!"
            )
        }

        if (alive.size == 1 && assassins.size == 1) {
            return VictoryResult(
                winner = Faction.ASSASSINOS,
                reason = "${assassins.first().name} (${assassins.first().role.name}) foi o último sobrevivente!"
            )
        }

        if (vampires.isNotEmpty() && assassins.isEmpty() && soloKillers.isEmpty() && vampires.size >= (alive.size - vampires.size)) {
            return VictoryResult(
                winner = Faction.VAMPIROS,
                reason = "Os Vampiros dominaram a vila em número!"
            )
        }

        return null
    }
}
