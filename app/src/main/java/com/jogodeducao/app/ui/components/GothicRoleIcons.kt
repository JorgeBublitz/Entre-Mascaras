package com.jogodeducao.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jogodeducao.app.R
import com.jogodeducao.app.game.themes.dracula.DraculaTheme

/**
 * Ícones vetoriais góticos profissionais (game-icons) em medalhão da facção.
 */
@Composable
fun GothicRoleIcon(
    roleId: String,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    val drawableId = roleDrawableRes(roleId)
    val badgeBg = Brush.radialGradient(
        colors = listOf(tint.copy(alpha = 0.28f), Color(0xFF0E1324))
    )
    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = Color.Transparent,
        border = BorderStroke(1.5.dp, tint.copy(alpha = 0.60f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(badgeBg)
                .padding(size * 0.18f),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = drawableId),
                contentDescription = null,
                tint = if (roleId == DraculaTheme.martirDoSino.id) Color.Unspecified else Color.White,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@DrawableRes
private fun roleDrawableRes(roleId: String): Int = when (roleId) {
    DraculaTheme.dracula.id -> R.drawable.ic_role_dracula
    DraculaTheme.criaDeSangue.id -> R.drawable.ic_role_cria_sangue
    DraculaTheme.condessaCarmilla.id -> R.drawable.ic_role_carmilla
    DraculaTheme.gargulaDePedra.id -> R.drawable.ic_role_gargula_pedra
    DraculaTheme.morte.id -> R.drawable.ic_role_morte
    DraculaTheme.ceifador.id -> R.drawable.ic_role_ceifador
    DraculaTheme.licantropo.id -> R.drawable.ic_role_licantropo
    DraculaTheme.alquimistaDaPeste.id -> R.drawable.ic_role_alquimista_peste
    DraculaTheme.carrascoSombrio.id -> R.drawable.ic_role_carrasco_sombrio
    DraculaTheme.adivinhoSombrio.id -> R.drawable.ic_role_adivinho_sombrio
    DraculaTheme.sineiro.id -> R.drawable.ic_role_sineiro
    DraculaTheme.alquimista.id -> R.drawable.ic_role_alquimista
    DraculaTheme.ilusionista.id -> R.drawable.ic_role_ilusionista
    DraculaTheme.escudeiroLeal.id -> R.drawable.ic_role_escudeiro_leal
    DraculaTheme.anjo.id -> R.drawable.ic_role_anjo
    DraculaTheme.cacadorDeReliquias.id -> R.drawable.ic_role_cacador_reliquias
    DraculaTheme.cacadorDeVampiros.id -> R.drawable.ic_role_cacador_vampiros
    DraculaTheme.bruxaDoGrimorio.id -> R.drawable.ic_role_bruxa_grimorio
    DraculaTheme.guardiaoDoRelogio.id -> R.drawable.ic_role_guardiao_relogio
    DraculaTheme.forjadorDeAlmas.id -> R.drawable.ic_role_forjador_almas
    DraculaTheme.vultoDasMascaras.id -> R.drawable.ic_role_vulto_mascaras
    DraculaTheme.detetiveDaCripta.id -> R.drawable.ic_role_detetive_cripta
    DraculaTheme.vingador.id -> R.drawable.ic_role_vingador
    DraculaTheme.anfitriaoDaCasa.id -> R.drawable.ic_role_anfitriao_casa
    DraculaTheme.martirDoSino.id -> R.drawable.ic_role_martir_sino
    DraculaTheme.oraculoDaLua.id -> R.drawable.ic_role_oraculo_lua
    DraculaTheme.burgomestre.id -> R.drawable.ic_role_burgomestre
    DraculaTheme.sacerdoteDaCapela.id -> R.drawable.ic_role_sacerdote_capela
    DraculaTheme.mediumDoCemiterio.id -> R.drawable.ic_role_medium_cemiterio
    DraculaTheme.incendiarioDaCripta.id -> R.drawable.ic_role_incendiario_cripta
    DraculaTheme.cacadorDeRecompensas.id -> R.drawable.ic_role_cacador_recompensas
    DraculaTheme.ladraoDeTumulos.id -> R.drawable.ic_role_ladrao_tumulos
    DraculaTheme.arautoDaLoucura.id -> R.drawable.ic_role_arauto_loucura
    DraculaTheme.renascido.id -> R.drawable.ic_role_renascido
    DraculaTheme.morto.id -> R.drawable.ic_role_morto
    else -> R.drawable.ic_role_campones
}
