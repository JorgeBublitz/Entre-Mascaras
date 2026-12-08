package com.jogodeducao.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.jogodeducao.app.game.shared.models.ActionTiming
import com.jogodeducao.app.game.shared.models.RoleDefinition
import com.jogodeducao.app.ui.theme.ClipIndigoDark
import com.jogodeducao.app.ui.theme.ClipIndigoLight
import com.jogodeducao.app.ui.theme.ClipIndigoTop
import com.jogodeducao.app.ui.theme.ClipPink
import com.jogodeducao.app.ui.theme.GoldAccent
import com.jogodeducao.app.ui.theme.TextMuted
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dangerous
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.jogodeducao.app.game.shared.models.Faction
import com.jogodeducao.app.game.themes.dracula.DraculaTheme

/**
 * Cores e ícones temáticos para cada time e classe do universo do Drácula.
 */
object RoleVisuals {

    fun factionColor(faction: Faction): Color = when (faction) {
        Faction.VAMPIROS -> Color(0xFFD32F2F)   // Carmesim intenso
        Faction.ASSASSINOS -> Color(0xFF9C27B0) // Roxo sombrio
        Faction.VILA -> Color(0xFF29B6F6)       // Azul-lua
        Faction.ESPECIAIS -> Color(0xFFFFB300)  // Âmbar/Dourado
    }

    fun roleIcon(roleId: String): ImageVector = when (roleId) {
        DraculaTheme.dracula.id -> Icons.Rounded.Bedtime
        DraculaTheme.criaDeSangue.id -> Icons.Rounded.Dangerous
        DraculaTheme.ceifador.id -> Icons.Rounded.Close
        DraculaTheme.licantropo.id -> Icons.Rounded.Pets
        DraculaTheme.sineiro.id -> Icons.Rounded.NotificationsActive
        DraculaTheme.alquimista.id -> Icons.Rounded.LocalHospital
        DraculaTheme.ilusionista.id -> Icons.Rounded.AutoAwesome
        DraculaTheme.cacadorDeReliquias.id -> Icons.Rounded.VerifiedUser
        DraculaTheme.cacadorDeVampiros.id -> Icons.Rounded.Bolt
        DraculaTheme.bruxaDoGrimorio.id -> Icons.Rounded.AutoFixHigh
        DraculaTheme.guardiaoDoRelogio.id -> Icons.Rounded.History
        DraculaTheme.forjadorDeAlmas.id -> Icons.Rounded.Whatshot
        DraculaTheme.vultoDasMascaras.id -> Icons.Rounded.Psychology
        DraculaTheme.vingador.id -> Icons.Rounded.Gavel
        DraculaTheme.anfitriaoDaCasa.id -> Icons.Rounded.Shield
        DraculaTheme.oraculoDaLua.id -> Icons.Rounded.RemoveRedEye
        DraculaTheme.arautoDaLoucura.id -> Icons.Rounded.Psychology
        DraculaTheme.condessaCarmilla.id -> Icons.Rounded.AutoAwesome
        DraculaTheme.gargulaDePedra.id -> Icons.Rounded.Shield
        DraculaTheme.alquimistaDaPeste.id -> Icons.Rounded.Dangerous
        DraculaTheme.carrascoSombrio.id -> Icons.Rounded.Gavel
        DraculaTheme.incendiarioDaCripta.id -> Icons.Rounded.Whatshot
        DraculaTheme.cacadorDeRecompensas.id -> Icons.Rounded.VerifiedUser
        DraculaTheme.ladraoDeTumulos.id -> Icons.Rounded.Psychology
        DraculaTheme.burgomestre.id -> Icons.Rounded.Gavel
        DraculaTheme.sacerdoteDaCapela.id -> Icons.Rounded.AutoFixHigh
        DraculaTheme.mediumDoCemiterio.id -> Icons.Rounded.RemoveRedEye
        DraculaTheme.detetiveDaCripta.id -> Icons.Rounded.RemoveRedEye
        DraculaTheme.adivinhoSombrio.id -> Icons.Rounded.Dangerous
        DraculaTheme.escudeiroLeal.id -> Icons.Rounded.Shield
        DraculaTheme.martirDoSino.id -> Icons.Rounded.NotificationsActive
        DraculaTheme.morte.id -> Icons.Rounded.Dangerous
        DraculaTheme.anjo.id -> Icons.Rounded.Shield
        DraculaTheme.renascido.id -> Icons.Rounded.AutoAwesome
        DraculaTheme.morto.id -> Icons.Rounded.Close
        else -> Icons.Rounded.Group
    }

    fun actionPrompt(roleId: String): String = when (roleId) {
        DraculaTheme.dracula.id -> "Escolha quem você quer matar esta noite:"
        DraculaTheme.criaDeSangue.id -> "Vote em quem os vampiros devem matar:"
        DraculaTheme.condessaCarmilla.id -> "Escolha 1 jogador e decida se ele perde o voto amanhã ou o poder na próxima noite:"
        DraculaTheme.gargulaDePedra.id -> "Escolha 1 aliado vampiro para proteger contra Assassinos e Bruxa:"
        DraculaTheme.ceifador.id -> "Escolha 1 pessoa para matar (ignora o Alquimista):"
        DraculaTheme.licantropo.id -> "Escolha 1 pessoa para caçar esta noite:"
        DraculaTheme.alquimistaDaPeste.id -> "Escolha 1 pessoa para envenenar (morrerá na noite seguinte):"
        DraculaTheme.carrascoSombrio.id -> "A cada 2 noites, escolha 1 pessoa para executar (ignora proteções):"
        DraculaTheme.sineiro.id -> "Escolha quem vai ficar sem poder nesta noite:"
        DraculaTheme.alquimista.id -> "Escolha quem você quer proteger dos vampiros:"
        DraculaTheme.ilusionista.id -> "Escolha 1 pessoa para o Escudo Ilusório ou ative o Espelho Ilusório (1x) para refletir ataques:"
        DraculaTheme.cacadorDeReliquias.id -> "Escolha 1 suspeito para testar (se errar, você morre!):"
        DraculaTheme.cacadorDeVampiros.id -> "Escolha quem matar com a estaca (revela quem você é):"
        DraculaTheme.bruxaDoGrimorio.id -> "Use a Poção da Vida (salva todos dos Vampiros) ou toque em alguém para a Poção da Morte:"
        DraculaTheme.guardiaoDoRelogio.id -> "Escolha 1 pessoa para reverter morte, veneno ou transformação hoje:"
        DraculaTheme.forjadorDeAlmas.id -> "Toque em 1 morto para saber qual time o matou:"
        DraculaTheme.vultoDasMascaras.id -> "Você está infiltrado! Nos turnos pares, escolha 1 pessoa para ver a classe dela:"
        DraculaTheme.vingador.id -> "Escolha quem vai morrer junto com você caso você morra:"
        DraculaTheme.anfitriaoDaCasa.id -> "Alguém está batendo na sua porta. Você aceita ou recusa?"
        DraculaTheme.oraculoDaLua.id -> "Escolha 1 pessoa para descobrir a classe dela:"
        DraculaTheme.incendiarioDaCripta.id -> "Encharque 1 jogador com óleo ou ateie fogo em todos os marcados:"
        DraculaTheme.ladraoDeTumulos.id -> "Na 1ª noite, escolha 1 jogador para herdar a classe dele quando ele morrer:"
        DraculaTheme.sacerdoteDaCapela.id -> "Escolha 1 pessoa para abençoar (remove veneno/óleo, impede conversão e bloqueia Vampiro):"
        DraculaTheme.mediumDoCemiterio.id -> "Escolha 1 jogador morto para trazê-lo de volta à vida:"
        DraculaTheme.detetiveDaCripta.id -> "Escolha 2 jogadores vivos para comparar se pertencem ao mesmo time:"
        DraculaTheme.adivinhoSombrio.id -> "Seu poder acontece durante a votação! Volte a dormir."
        DraculaTheme.escudeiroLeal.id -> "Escolha 1 jogador para escoltar (se ele for atacado hoje, você morre no lugar):"
        DraculaTheme.morte.id -> "Sentença da Morte (1x): escolha 2 vivos — o 1º morre na hora e o 2º fica amaldiçoado para a próxima noite:"
        DraculaTheme.anjo.id -> "Do além, proteja 1 jogador vivo contra todos os ataques desta noite:"
        DraculaTheme.renascido.id -> "Se você morrer e for ressuscitado pelo Médium do Cemitério, você vence imediatamente!"
        DraculaTheme.morto.id -> "Você se tornou Morto: não possui poderes e não pode ser ressuscitado."
        else -> "Não há ação nesta noite. Volte a dormir."
    }

    val NightIcon: ImageVector = Icons.Rounded.Bedtime
    val ShieldIcon: ImageVector = Icons.Rounded.Shield
    val VoteIcon: ImageVector = Icons.Rounded.Gavel
    val RandomIcon: ImageVector = Icons.Rounded.Casino
}

@Composable
fun RoleDetailDialog(
    role: RoleDefinition,
    onDismiss: () -> Unit
) {
    val factionCol = RoleVisuals.factionColor(role.faction)
    val timingLabel = when {
        role.timing == ActionTiming.PASSIVO -> "Passivo"
        role.maxUses != null -> "${role.maxUses} uso(s)"
        else -> "Toda Noite"
    }
    val maxLabel = if (role.maxPerMatch == null) "Sem limite" else "Máx. ${role.maxPerMatch}/jogo"

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ClipIndigoTop),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, factionCol.copy(alpha = 0.75f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GothicRoleIcon(
                    roleId = role.id,
                    tint = factionCol,
                    size = 72.dp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = role.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = factionCol.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, factionCol.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = role.faction.displayName.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = factionCol,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        color = ClipIndigoLight,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 6.dp)) {
                            Text(timingLabel, style = MaterialTheme.typography.labelSmall, color = GoldAccent, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        color = ClipIndigoLight,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 6.dp)) {
                            Text(maxLabel, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    color = ClipIndigoDark,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = role.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.94f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (role.ruleNotes.isNotBlank()) {
                            Surface(
                                color = ClipIndigoLight.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "DETALHES & REGRAS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldAccent,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = role.ruleNotes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.88f)
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ClipPink)
                ) {
                    Text("ENTENDI", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
