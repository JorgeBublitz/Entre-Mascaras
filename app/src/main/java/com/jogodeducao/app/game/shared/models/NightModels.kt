package com.jogodeducao.app.game.shared.models

/**
 * Representa uma ação escolhida por um jogador durante a fase noturna.
 */
sealed class NightAction {
    data class None(val playerId: Int) : NightAction()
    data class Silence(val actorId: Int, val targetId: Int) : NightAction()
    data class AlchemistProtect(val actorId: Int, val targetId: Int) : NightAction()
    data class IllusionProtect(val actorId: Int, val targetId: Int, val reflectAttack: Boolean = false) : NightAction()
    data class RelicAttack(val actorId: Int, val targetId: Int) : NightAction()
    data class VampireHunterStake(val actorId: Int, val targetId: Int) : NightAction()
    data class VampireVote(val actorId: Int, val targetId: Int, val convertInsteadOfKill: Boolean = false) : NightAction()
    data class AssassinAttack(val actorId: Int, val targetId: Int) : NightAction()
    data class WitchHealAllVampires(val actorId: Int) : NightAction()
    data class WitchKill(val actorId: Int, val targetId: Int) : NightAction()
    data class ClockRewind(val actorId: Int, val targetId: Int) : NightAction()
    data class SoulForgeInspect(val actorId: Int, val deadTargetId: Int) : NightAction()
    data class OracleInspect(val actorId: Int, val targetId: Int) : NightAction()
    data class AvengerMark(val actorId: Int, val targetId: Int) : NightAction()
    data class HostDoorDecision(val actorId: Int, val visitorId: Int, val accepted: Boolean) : NightAction()
    data class CarmillaHypnosis(val actorId: Int, val targetId: Int, val blockActionNextNight: Boolean) : NightAction()
    data class GargoyleProtect(val actorId: Int, val targetId: Int) : NightAction()
    data class PlaguePoison(val actorId: Int, val targetId: Int) : NightAction()
    data class ExecutionerAttack(val actorId: Int, val targetId: Int) : NightAction()
    data class ArsonistOil(val actorId: Int, val targetId: Int) : NightAction()
    data class ArsonistIgnite(val actorId: Int) : NightAction()
    data class GraveRobberMark(val actorId: Int, val targetId: Int) : NightAction()
    data class PriestHolyWater(val actorId: Int, val targetId: Int) : NightAction()
    data class MediumRevive(val actorId: Int, val deadTargetId: Int) : NightAction()
    data class DetectiveInspect(val actorId: Int, val target1Id: Int, val target2Id: Int) : NightAction()
    data class BodyguardProtect(val actorId: Int, val targetId: Int) : NightAction()
    data class ShadowGuesserAttack(val actorId: Int, val targetId: Int, val guessedRoleId: String) : NightAction()
    data class DeathPostMortemKill(val actorId: Int, val targetId: Int, val curseTargetId: Int? = null) : NightAction()
    data class AngelPostMortemProtect(val actorId: Int, val targetId: Int) : NightAction()
}

/**
 * Níveis de informação das Crônicas da Noite (Seção 5.1 do Documento Mestre).
 */
enum class ChronicleLevel {
    FATO_CONFIRMADO,
    EVIDENCIA_PARCIAL,
    INTERPRETACAO_INCERTA
}

data class ChronicleEntry(
    val level: ChronicleLevel,
    val message: String
)

data class NightResolutionResult(
    val updatedPlayers: List<PlayerState>,
    val killedPlayers: List<PlayerState>,
    val convertedPlayer: PlayerState?,
    val deathCauses: Map<Int, String>,
    val chronicles: List<ChronicleEntry>,
    val immediateWinner: Faction? = null,
    val immediateWinReason: String? = null
)
