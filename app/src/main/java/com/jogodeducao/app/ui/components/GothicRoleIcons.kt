package com.jogodeducao.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jogodeducao.app.game.themes.dracula.DraculaTheme

private val BoneWhite = Color(0xFFF6F1E9)
private val SilverSteel = Color(0xFFD5DCE8)
private val RichGold = Color(0xFFE6B94D)
private val DeepShadow = Color(0xFF0B0D16)
private val EmberOrange = Color(0xFFFF7043)
private val MysticCyan = Color(0xFF4DD0E1)
private val ToxicGreen = Color(0xFF66BB6A)

/**
 * Ícones ilustrados multi-camadas inspirados em Wolvesville / Goose Goose Duck,
 * com preenchimento sólido, contornos, brilhos e detalhes em múltiplas cores.
 */
@Composable
fun GothicRoleIcon(
    roleId: String,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val thin = Stroke(width = w * 0.05f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val med = Stroke(width = w * 0.07f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Brasão/medalhão gótico com gradiente radial e brilho sutil
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tint.copy(alpha = 0.32f), Color(0xFF0E1324)),
                center = Offset(w * 0.5f, h * 0.42f),
                radius = w * 0.52f
            ),
            radius = w * 0.47f,
            center = Offset(w * 0.5f, h * 0.5f)
        )
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(RichGold.copy(alpha = 0.55f), tint.copy(alpha = 0.35f)),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            ),
            radius = w * 0.47f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = Stroke(w * 0.03f)
        )

        when (roleId) {
            DraculaTheme.dracula.id -> drawDraculaCrest(w, h, tint, thin)
            DraculaTheme.criaDeSangue.id -> drawBloodDropCrest(w, h, tint, thin)
            DraculaTheme.condessaCarmilla.id -> drawCarmillaCrest(w, h, tint, thin, med)
            DraculaTheme.gargulaDePedra.id -> drawGargoyleCrest(w, h, tint, thin, med)
            DraculaTheme.ceifador.id -> drawReaperCrest(w, h, tint, med)
            DraculaTheme.licantropo.id -> drawWerewolfCrest(w, h, tint, med)
            DraculaTheme.alquimistaDaPeste.id -> drawPlagueCrest(w, h, tint, thin, med)
            DraculaTheme.carrascoSombrio.id -> drawExecutionerCrest(w, h, tint, thin)
            DraculaTheme.adivinhoSombrio.id -> drawShadowGuesserCrest(w, h, tint, thin, med)
            DraculaTheme.sineiro.id -> drawBellCrest(w, h, tint, thin)
            DraculaTheme.alquimista.id -> drawAlchemistCrest(w, h, tint, thin, med)
            DraculaTheme.ilusionista.id -> drawIllusionistCrest(w, h, tint, thin, med)
            DraculaTheme.escudeiroLeal.id -> drawBodyguardCrest(w, h, tint, thin, med)
            DraculaTheme.cacadorDeReliquias.id -> drawRelicCrest(w, h, tint, thin)
            DraculaTheme.cacadorDeVampiros.id -> drawVampireHunterCrest(w, h, tint, med)
            DraculaTheme.bruxaDoGrimorio.id -> drawWitchCrest(w, h, tint, thin, med)
            DraculaTheme.guardiaoDoRelogio.id -> drawClockCrest(w, h, tint, thin, med)
            DraculaTheme.forjadorDeAlmas.id -> drawSoulLanternCrest(w, h, tint, thin, med)
            DraculaTheme.vultoDasMascaras.id -> drawMimicMasksCrest(w, h, tint, thin, med)
            DraculaTheme.detetiveDaCripta.id -> drawDetectiveCrest(w, h, tint, thin, med)
            DraculaTheme.vingador.id -> drawAvengerCrest(w, h, tint, thin, med)
            DraculaTheme.anfitriaoDaCasa.id -> drawHostDoorCrest(w, h, tint, thin, med)
            DraculaTheme.martirDoSino.id -> drawDivaOperaCrest(w, h, tint, thin, med)
            DraculaTheme.oraculoDaLua.id -> drawOracleCrest(w, h, tint, thin, med)
            DraculaTheme.burgomestre.id -> drawBurgomasterCrest(w, h, tint, thin, med)
            DraculaTheme.sacerdoteDaCapela.id -> drawPriestCrest(w, h, tint, thin, med)
            DraculaTheme.mediumDoCemiterio.id -> drawMediumCrest(w, h, tint, thin, med)
            DraculaTheme.incendiarioDaCripta.id -> drawArsonistCrest(w, h, tint)
            DraculaTheme.cacadorDeRecompensas.id -> drawBountyCrest(w, h, tint, thin, med)
            DraculaTheme.ladraoDeTumulos.id -> drawGraveRobberCrest(w, h, tint, thin, med)
            DraculaTheme.arautoDaLoucura.id -> drawJesterCrest(w, h, tint, thin, med)
            else -> drawVillagerCrest(w, h, tint, thin, med)
        }
    }
}

private fun DrawScope.drawDraculaCrest(w: Float, h: Float, tint: Color, thin: Stroke) {
    // Lua vermelha atrás do morcego
    drawCircle(tint.copy(alpha = 0.35f), radius = w * 0.28f, center = Offset(w * 0.50f, h * 0.44f))
    val bat = Path().apply {
        moveTo(w * 0.50f, h * 0.34f)
        lineTo(w * 0.43f, h * 0.22f)
        lineTo(w * 0.47f, h * 0.32f)
        cubicTo(w * 0.28f, h * 0.16f, w * 0.12f, h * 0.26f, w * 0.08f, h * 0.52f)
        cubicTo(w * 0.18f, h * 0.48f, w * 0.25f, h * 0.52f, w * 0.27f, h * 0.60f)
        cubicTo(w * 0.34f, h * 0.54f, w * 0.40f, h * 0.58f, w * 0.43f, h * 0.68f)
        lineTo(w * 0.50f, h * 0.58f)
        lineTo(w * 0.57f, h * 0.68f)
        cubicTo(w * 0.60f, h * 0.58f, w * 0.66f, h * 0.54f, w * 0.73f, h * 0.60f)
        cubicTo(w * 0.75f, h * 0.52f, w * 0.82f, h * 0.48f, w * 0.92f, h * 0.52f)
        cubicTo(w * 0.88f, h * 0.26f, w * 0.72f, h * 0.16f, w * 0.53f, h * 0.32f)
        lineTo(w * 0.57f, h * 0.22f)
        close()
    }
    drawPath(bat, color = tint)
    drawPath(bat, color = BoneWhite.copy(alpha = 0.45f), style = Stroke(w * 0.025f))
    // Olhos dourados + presas brancas
    drawCircle(RichGold, radius = w * 0.035f, center = Offset(w * 0.45f, h * 0.44f))
    drawCircle(RichGold, radius = w * 0.035f, center = Offset(w * 0.55f, h * 0.44f))
    val f1 = Path().apply { moveTo(w * 0.41f, h * 0.68f); lineTo(w * 0.46f, h * 0.68f); lineTo(w * 0.435f, h * 0.84f); close() }
    val f2 = Path().apply { moveTo(w * 0.54f, h * 0.68f); lineTo(w * 0.59f, h * 0.68f); lineTo(w * 0.565f, h * 0.84f); close() }
    drawPath(f1, color = BoneWhite)
    drawPath(f2, color = BoneWhite)
}

private fun DrawScope.drawBloodDropCrest(w: Float, h: Float, tint: Color, thin: Stroke) {
    val drop = Path().apply {
        moveTo(w * 0.50f, h * 0.12f)
        cubicTo(w * 0.82f, h * 0.46f, w * 0.82f, h * 0.84f, w * 0.50f, h * 0.88f)
        cubicTo(w * 0.18f, h * 0.84f, w * 0.18f, h * 0.46f, w * 0.50f, h * 0.12f)
        close()
    }
    drawPath(drop, color = tint)
    drawPath(drop, color = BoneWhite.copy(alpha = 0.55f), style = thin)
    val f1 = Path().apply { moveTo(w * 0.35f, h * 0.48f); lineTo(w * 0.45f, h * 0.48f); lineTo(w * 0.40f, h * 0.72f); close() }
    val f2 = Path().apply { moveTo(w * 0.55f, h * 0.48f); lineTo(w * 0.65f, h * 0.48f); lineTo(w * 0.60f, h * 0.72f); close() }
    drawPath(f1, color = BoneWhite)
    drawPath(f2, color = BoneWhite)
}

private fun DrawScope.drawCarmillaCrest(w: Float, h: Float, tint: Color, thin: Stroke, med: Stroke) {
    // Cálice de sangue com coroa dourada
    val cup = Path().apply {
        moveTo(w * 0.30f, h * 0.32f)
        lineTo(w * 0.70f, h * 0.32f)
        cubicTo(w * 0.68f, h * 0.58f, w * 0.56f, h * 0.64f, w * 0.50f, h * 0.64f)
        cubicTo(w * 0.44f, h * 0.64f, w * 0.32f, h * 0.58f, w * 0.30f, h * 0.32f)
        close()
    }
    drawPath(cup, color = tint)
    drawPath(cup, color = RichGold, style = thin)
    drawLine(RichGold, Offset(w * 0.50f, h * 0.64f), Offset(w * 0.50f, h * 0.82f), strokeWidth = med.width, cap = StrokeCap.Round)
    drawLine(RichGold, Offset(w * 0.34f, h * 0.82f), Offset(w * 0.66f, h * 0.82f), strokeWidth = med.width, cap = StrokeCap.Round)
    val crown = Path().apply {
        moveTo(w * 0.34f, h * 0.24f)
        lineTo(w * 0.41f, h * 0.14f)
        lineTo(w * 0.50f, h * 0.22f)
        lineTo(w * 0.59f, h * 0.14f)
        lineTo(w * 0.66f, h * 0.24f)
    }
    drawPath(crown, color = RichGold, style = med)
}

private fun DrawScope.drawGargoyleCrest(w: Float, h: Float, tint: Color, thin: Stroke, med: Stroke) {
    val leftWing = Path().apply {
        moveTo(w * 0.30f, h * 0.36f)
        cubicTo(w * 0.14f, h * 0.22f, w * 0.08f, h * 0.36f, w * 0.14f, h * 0.54f)
        lineTo(w * 0.28f, h * 0.50f)
        close()
    }
    val rightWing = Path().apply {
        moveTo(w * 0.70f, h * 0.36f)
        cubicTo(w * 0.86f, h * 0.22f, w * 0.92f, h * 0.36f, w * 0.86f, h * 0.54f)
        lineTo(w * 0.72f, h * 0.50f)
        close()
    }
    drawPath(leftWing, color = SilverSteel.copy(alpha = 0.85f))
    drawPath(rightWing, color = SilverSteel.copy(alpha = 0.85f))
    val shield = Path().apply {
        moveTo(w * 0.28f, h * 0.28f)
        lineTo(w * 0.50f, h * 0.18f)
        lineTo(w * 0.72f, h * 0.28f)
        lineTo(w * 0.68f, h * 0.64f)
        cubicTo(w * 0.62f, h * 0.78f, w * 0.54f, h * 0.84f, w * 0.50f, h * 0.86f)
        cubicTo(w * 0.46f, h * 0.84f, w * 0.38f, h * 0.78f, w * 0.32f, h * 0.64f)
        close()
    }
    drawPath(shield, color = tint)
    drawPath(shield, color = SilverSteel, style = thin)
    drawLine(RichGold, Offset(w * 0.50f, h * 0.34f), Offset(w * 0.50f, h * 0.68f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(RichGold, Offset(w * 0.38f, h * 0.48f), Offset(w * 0.62f, h * 0.48f), strokeWidth = thin.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawReaperCrest(w: Float, h: Float, tint: Color, med: Stroke) {
    drawLine(tint, Offset(w * 0.26f, h * 0.86f), Offset(w * 0.72f, h * 0.16f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
    val blade = Path().apply {
        moveTo(w * 0.72f, h * 0.16f)
        cubicTo(w * 0.42f, h * 0.08f, w * 0.16f, h * 0.22f, w * 0.14f, h * 0.48f)
        cubicTo(w * 0.30f, h * 0.32f, w * 0.48f, h * 0.26f, w * 0.66f, h * 0.30f)
        close()
    }
    drawPath(blade, color = SilverSteel)
    drawCircle(RichGold, radius = w * 0.06f, center = Offset(w * 0.71f, h * 0.18f))
    drawLine(RichGold, Offset(w * 0.38f, h * 0.58f), Offset(w * 0.52f, h * 0.66f), strokeWidth = med.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawWerewolfCrest(w: Float, h: Float, tint: Color, med: Stroke) {
    drawCircle(tint, radius = w * 0.31f, center = Offset(w * 0.50f, h * 0.50f))
    drawLine(BoneWhite, Offset(w * 0.24f, h * 0.26f), Offset(w * 0.44f, h * 0.78f), strokeWidth = med.width, cap = StrokeCap.Round)
    drawLine(BoneWhite, Offset(w * 0.44f, h * 0.18f), Offset(w * 0.60f, h * 0.82f), strokeWidth = med.width, cap = StrokeCap.Round)
    drawLine(BoneWhite, Offset(w * 0.64f, h * 0.24f), Offset(w * 0.76f, h * 0.72f), strokeWidth = med.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawPlagueCrest(w: Float, h: Float, tint: Color, thin: Stroke, med: Stroke) {
    val hood = Path().apply {
        moveTo(w * 0.18f, h * 0.72f)
        cubicTo(w * 0.16f, h * 0.28f, w * 0.34f, h * 0.16f, w * 0.54f, h * 0.20f)
        lineTo(w * 0.86f, h * 0.56f)
        lineTo(w * 0.54f, h * 0.62f)
        lineTo(w * 0.44f, h * 0.80f)
        close()
    }
    drawPath(hood, color = BoneWhite)
    drawPath(hood, color = tint, style = med)
    drawCircle(DeepShadow, radius = w * 0.09f, center = Offset(w * 0.40f, h * 0.40f))
    drawCircle(ToxicGreen, radius = w * 0.055f, center = Offset(w * 0.40f, h * 0.40f))
    drawCircle(ToxicGreen, radius = w * 0.05f, center = Offset(w * 0.76f, h * 0.72f))
    drawCircle(ToxicGreen, radius = w * 0.035f, center = Offset(w * 0.66f, h * 0.82f))
    drawLine(DeepShadow, Offset(w * 0.56f, h * 0.48f), Offset(w * 0.74f, h * 0.54f), strokeWidth = thin.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawExecutionerCrest(w: Float, h: Float, tint: Color, thin: Stroke) {
    drawLine(RichGold, Offset(w * 0.50f, h * 0.14f), Offset(w * 0.50f, h * 0.88f), strokeWidth = w * 0.085f, cap = StrokeCap.Round)
    val leftBlade = Path().apply {
        moveTo(w * 0.46f, h * 0.26f)
        cubicTo(w * 0.22f, h * 0.16f, w * 0.12f, h * 0.36f, w * 0.16f, h * 0.56f)
        cubicTo(w * 0.26f, h * 0.54f, w * 0.38f, h * 0.50f, w * 0.46f, h * 0.46f)
        close()
    }
    val rightBlade = Path().apply {
        moveTo(w * 0.54f, h * 0.26f)
        cubicTo(w * 0.78f, h * 0.16f, w * 0.88f, h * 0.36f, w * 0.84f, h * 0.56f)
        cubicTo(w * 0.74f, h * 0.54f, w * 0.62f, h * 0.50f, w * 0.54f, h * 0.46f)
        close()
    }
    drawPath(leftBlade, color = SilverSteel)
    drawPath(rightBlade, color = SilverSteel)
    drawCircle(tint, radius = w * 0.08f, center = Offset(w * 0.50f, h * 0.36f))
    drawCircle(BoneWhite, radius = w * 0.08f, center = Offset(w * 0.50f, h * 0.36f), style = thin)
}

private fun DrawScope.drawShadowGuesserCrest(w: Float, h: Float, tint: Color, thin: Stroke, med: Stroke) {
    drawRoundRect(tint, topLeft = Offset(w * 0.25f, h * 0.15f), size = Size(w * 0.50f, h * 0.70f), cornerRadius = CornerRadius(w * 0.08f))
    drawRoundRect(RichGold, topLeft = Offset(w * 0.25f, h * 0.15f), size = Size(w * 0.50f, h * 0.70f), cornerRadius = CornerRadius(w * 0.08f), style = med)
    drawCircle(BoneWhite, radius = w * 0.12f, center = Offset(w * 0.50f, h * 0.42f), style = thin)
    drawCircle(RichGold, radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.42f))
    drawCircle(BoneWhite, radius = w * 0.05f, center = Offset(w * 0.50f, h * 0.66f))
}

private fun DrawScope.drawBellCrest(w: Float, h: Float, tint: Color, thin: Stroke) {
    val bell = Path().apply {
        moveTo(w * 0.50f, h * 0.16f)
        cubicTo(w * 0.30f, h * 0.20f, w * 0.28f, h * 0.54f, w * 0.18f, h * 0.72f)
        lineTo(w * 0.82f, h * 0.72f)
        cubicTo(w * 0.72f, h * 0.54f, w * 0.70f, h * 0.20f, w * 0.50f, h * 0.16f)
        close()
    }
    drawPath(bell, color = RichGold)
    drawPath(bell, color = BoneWhite.copy(alpha = 0.55f), style = thin)
    drawCircle(tint, radius = w * 0.08f, center = Offset(w * 0.50f, h * 0.82f))
    drawArc(tint, -40f, 80f, false, Offset(w * 0.76f, h * 0.30f), Size(w * 0.16f, h * 0.28f), style = thin)
    drawArc(tint, 140f, 80f, false, Offset(w * 0.08f, h * 0.30f), Size(w * 0.16f, h * 0.28f), style = thin)
}

private fun DrawScope.drawAlchemistCrest(w: Float, h: Float, tint: Color, thin: Stroke, med: Stroke) {
    val flask = Path().apply {
        moveTo(w * 0.42f, h * 0.18f)
        lineTo(w * 0.42f, h * 0.38f)
        lineTo(w * 0.18f, h * 0.80f)
        lineTo(w * 0.82f, h * 0.80f)
        lineTo(w * 0.58f, h * 0.38f)
        lineTo(w * 0.58f, h * 0.18f)
        close()
    }
    drawPath(flask, color = tint.copy(alpha = 0.25f))
    val liquid = Path().apply {
        moveTo(w * 0.27f, h * 0.58f)
        lineTo(w * 0.73f, h * 0.58f)
        lineTo(w * 0.81f, h * 0.79f)
        lineTo(w * 0.19f, h * 0.79f)
        close()
    }
    drawPath(liquid, color = tint)
    drawPath(flask, color = BoneWhite, style = med)
    drawLine(RichGold, Offset(w * 0.36f, h * 0.16f), Offset(w * 0.64f, h * 0.16f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawCircle(BoneWhite, radius = w * 0.045f, center = Offset(w * 0.44f, h * 0.50f))
    drawCircle(RichGold, radius = w * 0.035f, center = Offset(w * 0.56f, h * 0.42f))
}

private fun DrawScope.drawIllusionistCrest(w: Float, h: Float, tint: Color, thin: Stroke, med: Stroke) {
    val outer = Path().apply {
        moveTo(w * 0.50f, h * 0.12f)
        lineTo(w * 0.84f, h * 0.50f)
        lineTo(w * 0.50f, h * 0.88f)
        lineTo(w * 0.16f, h * 0.50f)
        close()
    }
    drawPath(outer, color = tint)
    drawPath(outer, color = BoneWhite, style = med)
    val inner = Path().apply {
        moveTo(w * 0.50f, h * 0.28f)
        lineTo(w * 0.68f, h * 0.50f)
        lineTo(w * 0.50f, h * 0.72f)
        lineTo(w * 0.32f, h * 0.50f)
        close()
    }
    drawPath(inner, color = RichGold, style = thin)
    drawCircle(BoneWhite, radius = w * 0.065f, center = Offset(w * 0.50f, h * 0.50f))
}

private fun DrawScope.drawBodyguardCrest(w: Float, h: Float, tint: Color, thin: Stroke, med: Stroke) {
    val shield = Path().apply {
        moveTo(w * 0.22f, h * 0.20f)
        lineTo(w * 0.78f, h * 0.20f)
        lineTo(w * 0.74f, h * 0.62f)
        cubicTo(w * 0.68f, h * 0.78f, w * 0.56f, h * 0.86f, w * 0.50f, h * 0.88f)
        cubicTo(w * 0.44f, h * 0.86f, w * 0.32f, h * 0.78f, w * 0.26f, h * 0.62f)
        close()
    }
    drawPath(shield, color = tint)
    drawPath(shield, color = RichGold, style = med)
    drawLine(BoneWhite, Offset(w * 0.50f, h * 0.28f), Offset(w * 0.50f, h * 0.74f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(BoneWhite, Offset(w * 0.36f, h * 0.46f), Offset(w * 0.64f, h * 0.46f), strokeWidth = thin.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawRelicCrest(w: Float, h: Float, tint: Color, thin: Stroke) {
    drawCircle(RichGold.copy(alpha = 0.28f), radius = w * 0.26f, center = Offset(w * 0.50f, h * 0.38f))
    drawCircle(RichGold, radius = w * 0.26f, center = Offset(w * 0.50f, h * 0.38f), style = thin)
    val cross = Path().apply {
        moveTo(w * 0.43f, h * 0.14f); lineTo(w * 0.57f, h * 0.14f)
        lineTo(w * 0.57f, h * 0.32f); lineTo(w * 0.78f, h * 0.32f)
        lineTo(w * 0.78f, h * 0.44f); lineTo(w * 0.57f, h * 0.44f)
        lineTo(w * 0.57f, h * 0.86f); lineTo(w * 0.43f, h * 0.86f)
        lineTo(w * 0.43f, h * 0.44f); lineTo(w * 0.22f, h * 0.44f)
        lineTo(w * 0.22f, h * 0.32f); lineTo(w * 0.43f, h * 0.32f)
        close()
    }
    drawPath(cross, color = BoneWhite)
    drawPath(cross, color = tint, style = Stroke(w * 0.03f))
}

private fun DrawScope.drawVampireHunterCrest(w: Float, h: Float, tint: Color, med: Stroke) {
    drawArc(RichGold, 200f, 140f, false, Offset(w * 0.16f, h * 0.20f), Size(w * 0.68f, h * 0.40f), style = med)
    drawLine(BoneWhite, Offset(w * 0.20f, h * 0.46f), Offset(w * 0.80f, h * 0.46f), strokeWidth = w * 0.04f)
    val stake = Path().apply {
        moveTo(w * 0.50f, h * 0.12f)
        lineTo(w * 0.59f, h * 0.30f)
        lineTo(w * 0.54f, h * 0.30f)
        lineTo(w * 0.54f, h * 0.88f)
        lineTo(w * 0.46f, h * 0.88f)
        lineTo(w * 0.46f, h * 0.30f)
        lineTo(w * 0.41f, h * 0.30f)
        close()
    }
    drawPath(stake, color = tint)
    drawPath(stake, color = BoneWhite, style = Stroke(w * 0.025f))
}

private fun DrawScope.drawWitchCrest(w: Float, h: Float, tint: Color, thin: Stroke, med: Stroke) {
    // Chapéu pontudo de bruxa com faixa dourada e brilho arcano
    val cone = Path().apply {
        moveTo(w * 0.52f, h * 0.14f)
        lineTo(w * 0.34f, h * 0.46f)
        lineTo(w * 0.24f, h * 0.68f)
        lineTo(w * 0.76f, h * 0.68f)
        lineTo(w * 0.60f, h * 0.34f)
        close()
    }
    drawPath(cone, color = Color(0xFF7E57C2))
    drawPath(cone, color = BoneWhite.copy(alpha = 0.45f), style = thin)
    // Aba do chapéu
    drawOval(
        color = Color(0xFF5E35B1),
        topLeft = Offset(w * 0.12f, h * 0.62f),
        size = Size(w * 0.76f, h * 0.18f)
    )
    drawOval(
        color = RichGold.copy(alpha = 0.7f),
        topLeft = Offset(w * 0.12f, h * 0.62f),
        size = Size(w * 0.76f, h * 0.18f),
        style = thin
    )
    // Faixa dourada + estrela mágica
    drawLine(RichGold, Offset(w * 0.27f, h * 0.62f), Offset(w * 0.73f, h * 0.62f), strokeWidth = med.width, cap = StrokeCap.Round)
    drawCircle(ToxicGreen, radius = w * 0.055f, center = Offset(w * 0.24f, h * 0.28f))
    drawCircle(RichGold, radius = w * 0.045f, center = Offset(w * 0.76f, h * 0.24f))
}

private fun DrawScope.drawClockCrest(w: Float, h: Float, tint: Color, thin: Stroke, med: Stroke) {
    drawCircle(DeepShadow, radius = w * 0.36f, center = Offset(w * 0.50f, h * 0.50f))
    drawCircle(RichGold, radius = w * 0.36f, center = Offset(w * 0.50f, h * 0.50f), style = med)
    drawCircle(tint, radius = w * 0.26f, center = Offset(w * 0.50f, h * 0.50f), style = thin)
    drawLine(BoneWhite, Offset(w * 0.50f, h * 0.50f), Offset(w * 0.50f, h * 0.28f), strokeWidth = med.width, cap = StrokeCap.Round)
    drawLine(RichGold, Offset(w * 0.50f, h * 0.50f), Offset(w * 0.68f, h * 0.60f), strokeWidth = med.width, cap = StrokeCap.Round)
    drawCircle(BoneWhite, radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.50f))
}

private fun DrawScope.drawSoulLanternCrest(w: Float, h: Float, tint: Color, thin: Stroke, med: Stroke) {
    drawLine(RichGold, Offset(w * 0.38f, h * 0.14f), Offset(w * 0.62f, h * 0.14f), strokeWidth = med.width, cap = StrokeCap.Round)
    drawRoundRect(DeepShadow, topLeft = Offset(w * 0.28f, h * 0.24f), size = Size(w * 0.44f, h * 0.54f), cornerRadius = CornerRadius(w * 0.08f))
    drawRoundRect(tint, topLeft = Offset(w * 0.28f, h * 0.24f), size = Size(w * 0.44f, h * 0.54f), cornerRadius = CornerRadius(w * 0.08f), style = med)
    val flame = Path().apply {
        moveTo(w * 0.50f, h * 0.32f)
        cubicTo(w * 0.62f, h * 0.48f, w * 0.58f, h * 0.68f, w * 0.50f, h * 0.68f)
        cubicTo(w * 0.42f, h * 0.68f, w * 0.38f, h * 0.48f, w * 0.50f, h * 0.32f)
        close()
    }
    drawPath(flame, color = MysticCyan)
    drawLine(RichGold, Offset(w * 0.24f, h * 0.84f), Offset(w * 0.76f, h * 0.84f), strokeWidth = thin.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawMimicMasksCrest(w: Float, h: Float, tint: Color, thin: Stroke, med: Stroke) {
    val leftHalf = Path().apply {
        moveTo(w * 0.50f, h * 0.22f)
        lineTo(w * 0.20f, h * 0.22f)
        lineTo(w * 0.24f, h * 0.56f)
        cubicTo(w * 0.27f, h * 0.76f, w * 0.38f, h * 0.86f, w * 0.50f, h * 0.88f)
        close()
    }
    val rightHalf = Path().apply {
        moveTo(w * 0.50f, h * 0.22f)
        lineTo(w * 0.80f, h * 0.22f)
        lineTo(w * 0.76f, h * 0.56f)
        cubicTo(w * 0.73f, h * 0.76f, w * 0.62f, h * 0.86f, w * 0.50f, h * 0.88f)
        close()
    }
    drawPath(leftHalf, color = BoneWhite)
    drawPath(rightHalf, color = tint)
    drawPath(leftHalf, color = RichGold, style = Stroke(w * 0.03f))
    drawPath(rightHalf, color = RichGold, style = med)
    drawCircle(DeepShadow, radius = w * 0.055f, center = Offset(w * 0.37f, h * 0.46f))
    drawCircle(BoneWhite, radius = w * 0.055f, center = Offset(w * 0.63f, h * 0.46f))
    drawArc(RichGold, 20f, 140f, false, Offset(w * 0.34f, h * 0.58f), Size(w * 0.32f, h * 0.14f), style = thin)
}

private fun DrawScope.drawInfiltratorCrest(w: Float, h: Float, tint: Color, thin: Stroke, med: Stroke) {
    val hood = Path().apply {
        moveTo(w * 0.50f, h * 0.14f)
        cubicTo(w * 0.76f, h * 0.24f, w * 0.82f, h * 0.62f, w * 0.84f, h * 0.86f)
        lineTo(w * 0.16f, h * 0.86f)
        cubicTo(w * 0.18f, h * 0.62f, w * 0.24f, h * 0.24f, w * 0.50f, h * 0.14f)
        close()
    }
    drawPath(hood, color = DeepShadow)
    drawPath(hood, color = tint, style = med)
    drawCircle(RichGold, radius = w * 0.06f, center = Offset(w * 0.39f, h * 0.48f))
    drawCircle(RichGold, radius = w * 0.06f, center = Offset(w * 0.61f, h * 0.48f))
    drawLine(BoneWhite, Offset(w * 0.36f, h * 0.68f), Offset(w * 0.64f, h * 0.68f), strokeWidth = thin.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawDetectiveCrest(w: Float, h: Float, tint: Color, thin: Stroke, med: Stroke) {
    // Lupa com lente translúcida e reflexo diagonal
    drawCircle(MysticCyan.copy(alpha = 0.28f), radius = w * 0.25f, center = Offset(w * 0.42f, h * 0.42f))
    drawCircle(RichGold, radius = w * 0.25f, center = Offset(w * 0.42f, h * 0.42f), style = med)
    drawLine(RichGold, Offset(w * 0.60f, h * 0.60f), Offset(w * 0.82f, h * 0.82f), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
    drawLine(BoneWhite.copy(alpha = 0.85f), Offset(w * 0.30f, h * 0.36f), Offset(w * 0.40f, h * 0.26f), strokeWidth = thin.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawAvengerCrest(w: Float, h: Float, tint: Color, thin: Stroke, med: Stroke) {
    drawCircle(tint.copy(alpha = 0.25f), radius = w * 0.28f, center = Offset(w * 0.50f, h * 0.56f))
    drawCircle(tint, radius = w * 0.28f, center = Offset(w * 0.50f, h * 0.56f), style = thin)
    val blade = Path().apply {
        moveTo(w * 0.50f, h * 0.88f)
        lineTo(w * 0.41f, h * 0.36f)
        lineTo(w * 0.59f, h * 0.36f)
        close()
    }
    drawPath(blade, color = SilverSteel)
    drawLine(RichGold, Offset(w * 0.26f, h * 0.34f), Offset(w * 0.74f, h * 0.34f), strokeWidth = med.width, cap = StrokeCap.Round)
    drawLine(RichGold, Offset(w * 0.50f, h * 0.14f), Offset(w * 0.50f, h * 0.34f), strokeWidth = med.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawHostDoorCrest(w: Float, h: Float, tint: Color, thin: Stroke, med: Stroke) {
    val door = Path().apply {
        moveTo(w * 0.24f, h * 0.86f)
        lineTo(w * 0.24f, h * 0.44f)
        cubicTo(w * 0.24f, h * 0.20f, w * 0.50f, h * 0.14f, w * 0.50f, h * 0.14f)
        cubicTo(w * 0.50f, h * 0.14f, w * 0.76f, h * 0.20f, w * 0.76f, h * 0.44f)
        lineTo(w * 0.76f, h * 0.86f)
        close()
    }
    drawPath(door, color = tint)
    drawPath(door, color = RichGold, style = med)
    drawLine(BoneWhite.copy(alpha = 0.55f), Offset(w * 0.50f, h * 0.16f), Offset(w * 0.50f, h * 0.86f), strokeWidth = thin.width)
    drawCircle(RichGold, radius = w * 0.06f, center = Offset(w * 0.62f, h * 0.56f))
    drawLine(BoneWhite, Offset(w * 0.16f, h * 0.86f), Offset(w * 0.84f, h * 0.86f), strokeWidth = med.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawDivaOperaCrest(w: Float, h: Float, tint: Color, thin: Stroke, med: Stroke) {
    // Máscara de ópera dourada com estrela
    val mask = Path().apply {
        moveTo(w * 0.18f, h * 0.38f)
        cubicTo(w * 0.34f, h * 0.28f, w * 0.66f, h * 0.28f, w * 0.82f, h * 0.38f)
        cubicTo(w * 0.82f, h * 0.64f, w * 0.62f, h * 0.74f, w * 0.50f, h * 0.74f)
        cubicTo(w * 0.38f, h * 0.74f, w * 0.18f, h * 0.64f, w * 0.18f, h * 0.38f)
        close()
    }
    drawPath(mask, color = RichGold)
    drawPath(mask, color = BoneWhite, style = med)
    drawCircle(DeepShadow, radius = w * 0.065f, center = Offset(w * 0.36f, h * 0.48f))
    drawCircle(DeepShadow, radius = w * 0.065f, center = Offset(w * 0.64f, h * 0.48f))
    drawCircle(tint, radius = w * 0.07f, center = Offset(w * 0.50f, h * 0.20f))
    drawLine(RichGold, Offset(w * 0.82f, h * 0.54f), Offset(w * 0.86f, h * 0.86f), strokeWidth = thin.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawOracleCrest(w: Float, h: Float, tint: Color, thin: Stroke, med: Stroke) {
    val eye = Path().apply {
        moveTo(w * 0.12f, h * 0.50f)
        cubicTo(w * 0.28f, h * 0.24f, w * 0.72f, h * 0.24f, w * 0.88f, h * 0.50f)
        cubicTo(w * 0.72f, h * 0.76f, w * 0.28f, h * 0.76f, w * 0.12f, h * 0.50f)
        close()
    }
    drawPath(eye, color = BoneWhite)
    drawPath(eye, color = tint, style = med)
    drawCircle(tint, radius = w * 0.14f, center = Offset(w * 0.50f, h * 0.50f))
    drawCircle(RichGold, radius = w * 0.065f, center = Offset(w * 0.50f, h * 0.50f))
    drawLine(RichGold, Offset(w * 0.50f, h * 0.12f), Offset(w * 0.50f, h * 0.20f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(RichGold, Offset(w * 0.50f, h * 0.80f), Offset(w * 0.50f, h * 0.88f), strokeWidth = thin.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawBurgomasterCrest(w: Float, h: Float, tint: Color, thin: Stroke, med: Stroke) {
    val crown = Path().apply {
        moveTo(w * 0.18f, h * 0.72f)
        lineTo(w * 0.14f, h * 0.30f)
        lineTo(w * 0.34f, h * 0.48f)
        lineTo(w * 0.50f, h * 0.20f)
        lineTo(w * 0.66f, h * 0.48f)
        lineTo(w * 0.86f, h * 0.30f)
        lineTo(w * 0.82f, h * 0.72f)
        close()
    }
    drawPath(crown, color = RichGold)
    drawPath(crown, color = BoneWhite, style = med)
    drawLine(tint, Offset(w * 0.18f, h * 0.80f), Offset(w * 0.82f, h * 0.80f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawCircle(tint, radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.54f))
}

private fun DrawScope.drawPriestCrest(w: Float, h: Float, tint: Color, thin: Stroke, med: Stroke) {
    val cup = Path().apply {
        moveTo(w * 0.26f, h * 0.28f)
        lineTo(w * 0.74f, h * 0.28f)
        cubicTo(w * 0.74f, h * 0.56f, w * 0.56f, h * 0.60f, w * 0.50f, h * 0.62f)
        cubicTo(w * 0.44f, h * 0.60f, w * 0.26f, h * 0.56f, w * 0.26f, h * 0.28f)
        close()
    }
    drawPath(cup, color = RichGold)
    drawPath(cup, color = BoneWhite, style = med)
    drawLine(RichGold, Offset(w * 0.50f, h * 0.62f), Offset(w * 0.50f, h * 0.84f), strokeWidth = med.width)
    drawLine(RichGold, Offset(w * 0.32f, h * 0.86f), Offset(w * 0.68f, h * 0.86f), strokeWidth = med.width, cap = StrokeCap.Round)
    drawLine(tint, Offset(w * 0.50f, h * 0.10f), Offset(w * 0.50f, h * 0.22f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(tint, Offset(w * 0.43f, h * 0.16f), Offset(w * 0.57f, h * 0.16f), strokeWidth = thin.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawMediumCrest(w: Float, h: Float, tint: Color, thin: Stroke, med: Stroke) {
    val stone = Path().apply {
        moveTo(w * 0.24f, h * 0.84f)
        lineTo(w * 0.24f, h * 0.42f)
        cubicTo(w * 0.24f, h * 0.18f, w * 0.76f, h * 0.18f, w * 0.76f, h * 0.42f)
        lineTo(w * 0.76f, h * 0.84f)
        close()
    }
    drawPath(stone, color = SilverSteel.copy(alpha = 0.25f))
    drawPath(stone, color = SilverSteel, style = med)
    drawLine(MysticCyan, Offset(w * 0.50f, h * 0.34f), Offset(w * 0.50f, h * 0.64f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(MysticCyan, Offset(w * 0.38f, h * 0.46f), Offset(w * 0.62f, h * 0.46f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(tint, Offset(w * 0.16f, h * 0.86f), Offset(w * 0.84f, h * 0.86f), strokeWidth = med.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawArsonistCrest(w: Float, h: Float, tint: Color) {
    val outer = Path().apply {
        moveTo(w * 0.50f, h * 0.10f)
        cubicTo(w * 0.78f, h * 0.36f, w * 0.84f, h * 0.72f, w * 0.50f, h * 0.88f)
        cubicTo(w * 0.16f, h * 0.72f, w * 0.22f, h * 0.36f, w * 0.50f, h * 0.10f)
        close()
    }
    drawPath(outer, color = EmberOrange)
    val mid = Path().apply {
        moveTo(w * 0.50f, h * 0.30f)
        cubicTo(w * 0.68f, h * 0.48f, w * 0.68f, h * 0.76f, w * 0.50f, h * 0.84f)
        cubicTo(w * 0.32f, h * 0.76f, w * 0.32f, h * 0.48f, w * 0.50f, h * 0.30f)
        close()
    }
    drawPath(mid, color = tint)
    val core = Path().apply {
        moveTo(w * 0.50f, h * 0.50f)
        cubicTo(w * 0.58f, h * 0.62f, w * 0.56f, h * 0.78f, w * 0.50f, h * 0.82f)
        cubicTo(w * 0.44f, h * 0.78f, w * 0.42f, h * 0.62f, w * 0.50f, h * 0.50f)
        close()
    }
    drawPath(core, color = BoneWhite)
}

private fun DrawScope.drawBountyCrest(w: Float, h: Float, tint: Color, thin: Stroke, med: Stroke) {
    drawCircle(tint.copy(alpha = 0.25f), radius = w * 0.32f, center = Offset(w * 0.50f, h * 0.50f))
    drawCircle(RichGold, radius = w * 0.32f, center = Offset(w * 0.50f, h * 0.50f), style = med)
    drawCircle(BoneWhite, radius = w * 0.16f, center = Offset(w * 0.50f, h * 0.50f), style = thin)
    drawCircle(tint, radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.50f))
    drawLine(RichGold, Offset(w * 0.50f, h * 0.10f), Offset(w * 0.50f, h * 0.26f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(RichGold, Offset(w * 0.50f, h * 0.74f), Offset(w * 0.50f, h * 0.90f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(RichGold, Offset(w * 0.10f, h * 0.50f), Offset(w * 0.26f, h * 0.50f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(RichGold, Offset(w * 0.74f, h * 0.50f), Offset(w * 0.90f, h * 0.50f), strokeWidth = thin.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawGraveRobberCrest(w: Float, h: Float, tint: Color, thin: Stroke, med: Stroke) {
    drawLine(RichGold, Offset(w * 0.24f, h * 0.18f), Offset(w * 0.62f, h * 0.56f), strokeWidth = med.width, cap = StrokeCap.Round)
    drawLine(RichGold, Offset(w * 0.16f, h * 0.26f), Offset(w * 0.32f, h * 0.10f), strokeWidth = thin.width, cap = StrokeCap.Round)
    val spade = Path().apply {
        moveTo(w * 0.52f, h * 0.66f)
        lineTo(w * 0.70f, h * 0.48f)
        lineTo(w * 0.86f, h * 0.86f)
        close()
    }
    drawPath(spade, color = SilverSteel)
    drawCircle(tint, radius = w * 0.07f, center = Offset(w * 0.70f, h * 0.68f))
}

private fun DrawScope.drawJesterCrest(w: Float, h: Float, tint: Color, thin: Stroke, med: Stroke) {
    val crown = Path().apply {
        moveTo(w * 0.18f, h * 0.70f)
        lineTo(w * 0.14f, h * 0.34f)
        lineTo(w * 0.36f, h * 0.50f)
        lineTo(w * 0.50f, h * 0.20f)
        lineTo(w * 0.64f, h * 0.50f)
        lineTo(w * 0.86f, h * 0.34f)
        lineTo(w * 0.82f, h * 0.70f)
        close()
    }
    drawPath(crown, color = tint)
    drawPath(crown, color = BoneWhite, style = med)
    drawCircle(RichGold, radius = w * 0.06f, center = Offset(w * 0.14f, h * 0.30f))
    drawCircle(RichGold, radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.16f))
    drawCircle(RichGold, radius = w * 0.06f, center = Offset(w * 0.86f, h * 0.30f))
    drawLine(RichGold, Offset(w * 0.20f, h * 0.82f), Offset(w * 0.80f, h * 0.82f), strokeWidth = thin.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawVillagerCrest(w: Float, h: Float, tint: Color, thin: Stroke, med: Stroke) {
    drawLine(RichGold, Offset(w * 0.50f, h * 0.42f), Offset(w * 0.50f, h * 0.86f), strokeWidth = med.width, cap = StrokeCap.Round)
    drawLine(SilverSteel, Offset(w * 0.28f, h * 0.42f), Offset(w * 0.72f, h * 0.42f), strokeWidth = med.width, cap = StrokeCap.Round)
    drawLine(SilverSteel, Offset(w * 0.28f, h * 0.16f), Offset(w * 0.28f, h * 0.42f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(SilverSteel, Offset(w * 0.50f, h * 0.14f), Offset(w * 0.50f, h * 0.42f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(SilverSteel, Offset(w * 0.72f, h * 0.16f), Offset(w * 0.72f, h * 0.42f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawCircle(tint, radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.56f))
}
