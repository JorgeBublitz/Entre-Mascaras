package com.jogodeducao.app.game.shared.models

/**
 * Definição imutável de uma classe/papel do jogo.
 * Separa os metadados e regras determinísticas da lógica de execução do motor.
 *
 * @property id Identificador único técnico da classe.
 * @property name Nome exibido ao jogador.
 * @property faction Facção a que pertence.
 * @property maxPerMatch Quantidade máxima permitida em uma partida (null = sem limite).
 * @property timing Quando a habilidade pode ser ativada.
 * @property maxUses Limite de usos na partida quando timing == NOTURNO_LIMITADO (null = ilimitado).
 * @property nightPriority Ordem determinística de resolução à noite (menor executa primeiro).
 * @property canTargetSelf Se o jogador pode escolher a si mesmo como alvo.
 * @property canRepeatTargetConsecutively Se pode escolher o mesmo alvo em noites seguidas.
 * @property summary Resumo curto exibido na carta secreta do jogador.
 * @property ruleNotes Regra detalhada de o que pode fazer, quando e restrições.
 */
data class RoleDefinition(
    val id: String,
    val name: String,
    val faction: Faction,
    val maxPerMatch: Int?,
    val timing: ActionTiming,
    val maxUses: Int? = null,
    val nightPriority: Int,
    val canTargetSelf: Boolean = false,
    val canRepeatTargetConsecutively: Boolean = true,
    val summary: String,
    val ruleNotes: String
)
