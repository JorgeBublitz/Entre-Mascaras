package com.jogodeducao.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dangerous
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jogodeducao.app.ui.theme.ClipIndigoDark
import com.jogodeducao.app.game.shared.models.ActionTiming
import com.jogodeducao.app.game.shared.models.ChronicleLevel
import com.jogodeducao.app.game.shared.models.Faction
import com.jogodeducao.app.game.shared.models.MoonOmen
import com.jogodeducao.app.game.shared.models.NightAction
import com.jogodeducao.app.game.shared.models.PlayerState
import com.jogodeducao.app.game.themes.dracula.DraculaTheme
import com.jogodeducao.app.ui.components.PlayerAvatar
import com.jogodeducao.app.ui.components.RoleVisuals
import com.jogodeducao.app.ui.components.SoundEffects
import com.jogodeducao.app.ui.theme.ClipIndigoLight
import com.jogodeducao.app.ui.theme.ClipIndigoTop
import com.jogodeducao.app.ui.theme.ClipPink
import com.jogodeducao.app.ui.theme.CrimsonAccent
import com.jogodeducao.app.ui.theme.GoldAccent
import com.jogodeducao.app.ui.theme.MidnightBg
import com.jogodeducao.app.ui.theme.TextMuted
import kotlinx.coroutines.delay

@Composable
fun MasterIntroScreen(
    masterPlayer: PlayerState?,
    onReadyClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    BackHandler(enabled = true) { }
    val masterName = masterPlayer?.name ?: "Jogador 1"
    Scaffold(containerColor = MidnightBg) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(padding)
                .padding(28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (masterPlayer != null) {
                PlayerAvatar(
                    name = masterPlayer.name,
                    index = masterPlayer.id,
                    photoUri = masterPlayer.photoUri,
                    size = 96.dp,
                    showNameLabel = false
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(GoldAccent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("♛", style = MaterialTheme.typography.displayMedium, color = GoldAccent)
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "♛ $masterName é o(a) mestre(a) do jogo",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Sentem-se em círculo. O mestre recebe o aparelho no início de cada noite e dia para conduzir a rodada.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onReadyClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("PRONTO", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onCancelClick,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White.copy(alpha = 0.85f))
            ) { Text("Cancelar") }
        }
    }
}

@Composable
fun PhaseTransitionScreen(
    title: String,
    subtitle: String,
    buttonLabel: String = "PRONTO",
    omenBanner: String? = null,
    onReadyClick: () -> Unit,
    onExitMatchClick: (() -> Unit)? = null
) {
    val isDay = title.contains("Dia", ignoreCase = true)
    var showExitConfirm by remember { mutableStateOf(false) }
    BackHandler(enabled = true) { }
    Scaffold(containerColor = MidnightBg) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(padding)
        ) {
            if (onExitMatchClick != null) {
                IconButton(
                    onClick = { showExitConfirm = true },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Sair da partida", tint = TextMuted)
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val pulseTransition = rememberInfiniteTransition(label = "phasePulse")
                val pulseScale by pulseTransition.animateFloat(
                    initialValue = 0.96f,
                    targetValue = 1.06f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1600),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "pulseScale"
                )
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background((if (isDay) GoldAccent else CrimsonAccent).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isDay) Icons.Rounded.WbSunny else Icons.Rounded.Bedtime,
                        contentDescription = null,
                        tint = if (isDay) GoldAccent else Color.White,
                        modifier = Modifier.size(52.dp)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                if (omenBanner != null) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ClipIndigoTop),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.65f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "PRESSÁGIO DA LUA",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldAccent,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = omenBanner,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(36.dp))
                Button(
                    onClick = onReadyClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(buttonLabel, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
    if (showExitConfirm && onExitMatchClick != null) {
        ExitMatchDialog(
            onConfirm = { showExitConfirm = false; onExitMatchClick() },
            onDismiss = { showExitConfirm = false }
        )
    }
}

@Composable
fun ExitMatchDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Encerrar partida?") },
        text = { Text("O progresso desta rodada será perdido e você voltará para a tela inicial.") },
        confirmButton = {
            Button(onClick = onConfirm) { Text("ENCERRAR") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CONTINUAR") }
        }
    )
}

@Composable
private fun PassDevicePromptScreen(
    badgeText: String,
    player: PlayerState,
    subtitle: String,
    soundEnabled: Boolean,
    onRevealClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val nightBrush = Brush.verticalGradient(listOf(Color(0xFF090B12), ClipIndigoTop, Color(0xFF2E0B14)))
    Scaffold(containerColor = Color.Transparent) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(nightBrush)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(padding)
                .padding(28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.16f),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            PlayerAvatar(
                name = player.name,
                index = player.id,
                photoUri = player.photoUri,
                size = 116.dp,
                showNameLabel = false
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = player.name,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.88f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    SoundEffects.playCardReveal(soundEnabled)
                    onRevealClick()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ClipPink)
            ) {
                Text("MOSTRAR FUNÇÃO", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun RoleRevealScreen(
    state: MatchUiState,
    onRevealClick: () -> Unit,
    onConfirmClick: () -> Unit
) {
    BackHandler(enabled = true) { }
    val player = state.currentNightPlayer ?: return
    val haptic = LocalHapticFeedback.current

    if (!state.isRoleRevealed) {
        PassDevicePromptScreen(
            badgeText = "REVELAÇÃO · JOGADOR ${state.nightQueueIndex + 1}/${state.nightQueuePlayerIds.size}",
            player = player,
            subtitle = "Entregue o dispositivo para este(a) jogador(a) para revelar sua classe e aliados.",
            soundEnabled = state.config.soundEnabled,
            onRevealClick = onRevealClick
        )
        return
    }

    val role = player.role
    var showRuleHelp by remember(player.id) { mutableStateOf(false) }
    val factionAccent = when (role.faction) {
        Faction.VILA -> Color(0xFF42A5F5)
        Faction.VAMPIROS -> CrimsonAccent
        Faction.ASSASSINOS -> Color(0xFFAB47BC)
        Faction.ESPECIAIS -> GoldAccent
    }
    val revealBrush = remember(role.faction) {
        Brush.verticalGradient(
            when (role.faction) {
                Faction.VILA -> listOf(ClipIndigoTop, Color(0xFF15294A), MidnightBg)
                Faction.VAMPIROS -> listOf(ClipIndigoTop, Color(0xFF4A0A16), Color(0xFF28060D))
                Faction.ASSASSINOS -> listOf(ClipIndigoTop, Color(0xFF331147), Color(0xFF1B0926))
                Faction.ESPECIAIS -> listOf(ClipIndigoTop, Color(0xFF402D0A), Color(0xFF211705))
            }
        )
    }
    var iconEntered by remember(player.id) { mutableStateOf(false) }
    LaunchedEffect(player.id) { iconEntered = true }
    val iconScale by animateFloatAsState(
        targetValue = if (iconEntered) 1f else 0.82f,
        animationSpec = tween(320),
        label = "revealIconScale"
    )
    val medallionPulse = rememberInfiniteTransition(label = "medallionPulse")
    val glowAlpha by medallionPulse.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.90f,
        animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
        label = "glowAlpha"
    )
    val isLastPlayer = state.nightQueueIndex >= state.nightQueuePlayerIds.lastIndex

    Scaffold(
        containerColor = MidnightBg,
        bottomBar = {
            Surface(
                color = Color.Transparent,
                modifier = Modifier.navigationBarsPadding()
            ) {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onConfirmClick()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(54.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ClipPink, contentColor = Color.White)
                ) {
                    Text(
                        text = if (isLastPlayer) "INICIAR 1ª NOITE" else "ENTENDI · PASSAR O APARELHO",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(revealBrush)
                .statusBarsPadding()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    color = factionAccent.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, factionAccent.copy(alpha = 0.7f)),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Text(
                        text = role.faction.displayName.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
                IconButton(
                    onClick = { showRuleHelp = true },
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = "Ver regras da classe",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            Surface(
                modifier = Modifier
                    .size(124.dp)
                    .scale(iconScale),
                shape = CircleShape,
                color = factionAccent.copy(alpha = 0.18f),
                border = BorderStroke(2.dp, factionAccent.copy(alpha = glowAlpha))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    com.jogodeducao.app.ui.components.GothicRoleIcon(
                        roleId = role.id,
                        tint = Color.White,
                        size = 76.dp
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = role.name.uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = role.summary,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.92f),
                textAlign = TextAlign.Center
            )

            val specialNote = when {
                role.id == DraculaTheme.vultoDasMascaras.id ->
                    "Você está infiltrado às cegas entre os inimigos. Use seu disfarce!"
                role.id == DraculaTheme.cacadorDeRecompensas.id && player.bountyTargetId != null -> {
                    val bountyName = state.players.find { it.id == player.bountyTargetId }?.name ?: "Desconhecido"
                    "Alvo do seu contrato: $bountyName"
                }
                role.id == DraculaTheme.burgomestre.id ->
                    "Seu voto durante o dia vale por 2 votos!"
                role.id == DraculaTheme.dracula.id ->
                    if (state.draculaConversionsLeft > 0) {
                        "Conversões em Cria disponíveis: ${state.draculaConversionsLeft}"
                    } else {
                        "Sem conversões disponíveis nesta partida."
                    }
                else -> null
            }

            if (specialNote != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = specialNote,
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }

            if (role.faction == Faction.VAMPIROS || role.faction == Faction.ASSASSINOS) {
                Spacer(modifier = Modifier.height(20.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.35f)),
                    border = BorderStroke(1.dp, factionAccent.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "SEUS ALIADOS (${role.faction.displayName.uppercase()})",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        if (state.vampireAlliesForCurrentPlayer.isNotEmpty()) {
                            state.vampireAlliesForCurrentPlayer.forEach { ally ->
                                Text(
                                    text = "• $ally",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            Text(
                                text = "Você está agindo solo nesta partida.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            if (role.id == DraculaTheme.dracula.id) {
                Spacer(modifier = Modifier.height(14.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.35f)),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "MÁSCARAS PARA BLEFE (FORA DE JOGO)",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                        if (state.draculaBluffs.isEmpty()) {
                            Text(
                                text = "Sem ajuda de blefe nesta partida — confie apenas na sua lábia!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFCBD5E1),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Text(
                                text = "Classes da Vila ausentes na partida (cuidado: alguma descrição pode ser falsa!):",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF94A3B8),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            state.draculaBluffs.forEach { bluff ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "• ${bluff.roleName}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = bluff.shownSummary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFCBD5E1)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRuleHelp) {
        com.jogodeducao.app.ui.components.RoleDetailDialog(
            role = role,
            onDismiss = { showRuleHelp = false }
        )
    }
}

@Composable
fun NightTurnScreen(
    state: MatchUiState,
    onRevealClick: () -> Unit,
    onSubmitAction: (NightAction?, String?) -> Unit,
    onConfirmPrivateResult: () -> Unit
) {
    BackHandler(enabled = true) { }
    val player = state.currentNightPlayer ?: return

    if (!state.isRoleRevealed) {
        PassDevicePromptScreen(
            badgeText = "NOITE ${state.round} · JOGADOR ${state.nightQueueIndex + 1}/${state.nightQueuePlayerIds.size}",
            player = player,
            subtitle = "Entregue o dispositivo para este(a) jogador(a). Toque abaixo quando estiver pronto(a).",
            soundEnabled = state.config.soundEnabled,
            onRevealClick = onRevealClick
        )
    } else if (state.privateActionResult != null) {
        // Resultado privado imediato (Oráculo / Detetive / Forjador / Vulto)
        val privateBrush = Brush.verticalGradient(listOf(ClipIndigoTop, MidnightBg, Color(0xFF1B0912)))
        Scaffold(
            containerColor = MidnightBg,
            bottomBar = {
                Surface(
                    color = Color.Transparent,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    Button(
                        onClick = onConfirmPrivateResult,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 16.dp)
                            .height(54.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ClipPink,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "FEITO · PASSAR CELULAR",
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp
                        )
                    }
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(privateBrush)
                    .statusBarsPadding()
                    .padding(padding)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        color = GoldAccent.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "NOITE ${state.round} · VISÃO PRIVADA",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldAccent,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(22.dp))
                    com.jogodeducao.app.ui.components.GothicRoleIcon(
                        roleId = player.role.id,
                        tint = GoldAccent,
                        size = 76.dp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = player.role.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.8f),
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ClipIndigoDark),
                        border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = state.privateActionResult,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Memorize essa informação antes de passar o aparelho.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF94A3B8),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    } else {
        NightActionScreen(
            state = state,
            player = player,
            onSubmitAction = onSubmitAction
        )
    }
}

@Composable
private fun NightActionScreen(
    state: MatchUiState,
    player: PlayerState,
    onSubmitAction: (NightAction?, String?) -> Unit
) {
    val role = player.role
    var selectedTargetId by remember(player.id, state.round) { mutableStateOf<Int?>(null) }
    var selectedSecondTargetId by remember(player.id, state.round) { mutableStateOf<Int?>(null) }
    var showRuleHelp by remember(player.id, state.round) { mutableStateOf(false) }
    var showCluesDialog by remember(player.id, state.round) { mutableStateOf(false) }

    val canDraculaConvert = role.id == DraculaTheme.dracula.id &&
        state.draculaConversionsLeft > 0 &&
        state.currentMoonOmen != MoonOmen.ECLIPSE_DE_SANGUE &&
        state.currentMoonOmen != MoonOmen.LUA_PROTETORA

    val isMimicRestNight = role.id == DraculaTheme.vultoDasMascaras.id && (state.round % 2 != 0)
    val isCarmillaBlocked = player.actionBlockedThisNight
    val isExecutionerRestNight = role.id == DraculaTheme.carrascoSombrio.id && (state.round % 2 == 0)
    val isMediumUnavailable = role.id == DraculaTheme.mediumDoCemiterio.id &&
        (state.round < 3 || state.round % 2 != 1 || state.players.none { !it.isAlive && it.role.id !in DraculaTheme.nonRevivablePostMortemRoleIds })
    val isRobberDone = role.id == DraculaTheme.ladraoDeTumulos.id && (state.round > 1 || (player.remainingUses ?: 0) <= 0)
    val isPostMortemAlive = (role.id == DraculaTheme.morte.id || role.id == DraculaTheme.anjo.id) && player.isAlive
    val oiledCount = state.players.count { it.isAlive && it.isOiled }
    val doorVisitor = remember(player.id, state.round, state.pendingNightActions.size) {
        if (role.id == DraculaTheme.anfitriaoDaCasa.id) {
            val directAttackerId = state.pendingNightActions.firstNotNullOfOrNull { act ->
                when (act) {
                    is NightAction.VampireVote -> if (act.targetId == player.id) act.actorId else null
                    is NightAction.AssassinAttack -> if (act.targetId == player.id) act.actorId else null
                    is NightAction.PlaguePoison -> if (act.targetId == player.id) act.actorId else null
                    else -> null
                }
            }
            if (directAttackerId != null) {
                state.players.find { it.isAlive && it.id == directAttackerId }
            } else {
                state.players.filter { it.isAlive && it.id != player.id }.randomOrNull()
            }
        } else null
    }

    val hasVampireMimic = remember(state.players) {
        state.players.any { it.isAlive && it.mimicDisguiseFaction == Faction.VAMPIROS }
    }
    val targets = remember(state.players, player.id, role.id, hasVampireMimic) {
        when (role.id) {
            DraculaTheme.forjadorDeAlmas.id ->
                state.players.filter { !it.isAlive }
            DraculaTheme.mediumDoCemiterio.id ->
                state.players.filter { !it.isAlive && it.role.id !in DraculaTheme.nonRevivablePostMortemRoleIds }
            DraculaTheme.dracula.id, DraculaTheme.criaDeSangue.id, DraculaTheme.condessaCarmilla.id ->
                if (hasVampireMimic) {
                    // Fogo amigo ativado (estilo Goose Goose Duck): aliados e mímico aparecem nos alvos para não entregar o infiltrado
                    state.players.filter { it.isAlive && it.id != player.id }
                } else {
                    state.players.filter { it.isAlive && it.role.faction != Faction.VAMPIROS }
                }
            DraculaTheme.gargulaDePedra.id ->
                state.players.filter { it.isAlive && it.role.faction == Faction.VAMPIROS && it.id != player.id }
            DraculaTheme.incendiarioDaCripta.id ->
                state.players.filter { it.isAlive && it.id != player.id && !it.isOiled }
            else -> state.players.filter { candidate ->
                candidate.isAlive &&
                    (role.canTargetSelf || candidate.id != player.id) &&
                    (role.canRepeatTargetConsecutively || candidate.id != player.lastTargetId)
            }
        }
    }

    val isPassiveOrUnavailable = role.timing == ActionTiming.PASSIVO ||
        isCarmillaBlocked ||
        isExecutionerRestNight ||
        isMediumUnavailable ||
        isRobberDone ||
        isPostMortemAlive ||
        (role.id == DraculaTheme.forjadorDeAlmas.id && targets.isEmpty()) ||
        (role.id == DraculaTheme.gargulaDePedra.id && targets.isEmpty()) ||
        (role.id == DraculaTheme.incendiarioDaCripta.id && targets.isEmpty() && oiledCount == 0) ||
        isMimicRestNight

    val nightActionBrush = Brush.verticalGradient(listOf(ClipIndigoTop, Color(0xFF3E0B15), Color(0xFF560A13)))
    Scaffold(
        containerColor = Color(0xFF560A13),
        bottomBar = {
            Surface(
                color = Color(0xFF560A13),
                modifier = Modifier.navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isPassiveOrUnavailable) {
                        Button(
                            onClick = { onSubmitAction(NightAction.None(player.id), null) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ClipIndigoTop)
                        ) {
                            Text("OK", fontWeight = FontWeight.Bold)
                        }
                    } else if (role.id == DraculaTheme.bruxaDoGrimorio.id) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (player.witchHasHealPotion) {
                                Button(
                                    onClick = { onSubmitAction(NightAction.WitchHealAllVampires(player.id), null) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32), contentColor = Color.White)
                                ) {
                                    Text("POÇÃO DA VIDA", fontWeight = FontWeight.Bold)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onSubmitAction(NightAction.None(player.id), null) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White.copy(alpha = 0.22f),
                                        contentColor = Color.White
                                    )
                                ) { Text("PULAR", fontWeight = FontWeight.Bold) }
                                if (player.witchHasKillPotion) {
                                    Button(
                                        enabled = selectedTargetId != null,
                                        onClick = {
                                            val tid = selectedTargetId ?: return@Button
                                            onSubmitAction(NightAction.WitchKill(player.id, tid), null)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(52.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF1A237E),
                                            contentColor = Color.White,
                                            disabledContainerColor = Color.White.copy(alpha = 0.24f),
                                            disabledContentColor = Color.White.copy(alpha = 0.8f)
                                        )
                                    ) {
                                        Text(if (selectedTargetId == null) "TOQUE EM ALGUÉM" else "POÇÃO DA MORTE", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else if (role.id == DraculaTheme.anfitriaoDaCasa.id && doorVisitor != null) {
                        Button(
                            onClick = { onSubmitAction(NightAction.HostDoorDecision(player.id, doorVisitor.id, false), null) },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.22f),
                                contentColor = Color.White
                            )
                        ) { Text("RECUSAR", fontWeight = FontWeight.Bold) }
                        Button(
                            onClick = { onSubmitAction(NightAction.HostDoorDecision(player.id, doorVisitor.id, true), null) },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF1A237E),
                                contentColor = Color.White
                            )
                        ) { Text("ACEITAR", fontWeight = FontWeight.Bold) }
                    } else if (role.id == DraculaTheme.dracula.id) {
                        if (canDraculaConvert) {
                            Button(
                                enabled = selectedTargetId != null,
                                onClick = {
                                    val tid = selectedTargetId ?: return@Button
                                    onSubmitAction(NightAction.VampireVote(player.id, tid, true), null)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ClipIndigoTop,
                                    contentColor = Color.White,
                                    disabledContainerColor = Color.White.copy(alpha = 0.24f),
                                    disabledContentColor = Color.White.copy(alpha = 0.8f)
                                )
                            ) {
                                Text("CONVERTER (${state.draculaConversionsLeft})", fontWeight = FontWeight.Bold)
                            }
                        }
                        Button(
                            enabled = selectedTargetId != null,
                            onClick = {
                                val tid = selectedTargetId ?: return@Button
                                onSubmitAction(NightAction.VampireVote(player.id, tid, false), null)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF1A237E),
                                contentColor = Color.White,
                                disabledContainerColor = Color.White.copy(alpha = 0.24f),
                                disabledContentColor = Color.White.copy(alpha = 0.8f)
                            )
                        ) {
                            Text(if (selectedTargetId == null) "TOQUE EM ALGUÉM" else "MATAR", fontWeight = FontWeight.Bold)
                        }
                    } else if (role.id == DraculaTheme.condessaCarmilla.id) {
                        Button(
                            enabled = selectedTargetId != null,
                            onClick = {
                                val tid = selectedTargetId ?: return@Button
                                onSubmitAction(NightAction.CarmillaHypnosis(player.id, tid, blockActionNextNight = true), null)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ClipIndigoTop,
                                contentColor = Color.White,
                                disabledContainerColor = Color.White.copy(alpha = 0.24f),
                                disabledContentColor = Color.White.copy(alpha = 0.8f)
                            )
                        ) { Text("BLOQUEAR NOITE", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) }
                        Button(
                            enabled = selectedTargetId != null,
                            onClick = {
                                val tid = selectedTargetId ?: return@Button
                                onSubmitAction(NightAction.CarmillaHypnosis(player.id, tid, blockActionNextNight = false), null)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF1A237E),
                                contentColor = Color.White,
                                disabledContainerColor = Color.White.copy(alpha = 0.24f),
                                disabledContentColor = Color.White.copy(alpha = 0.8f)
                            )
                        ) { Text("ANULAR VOTO", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) }
                    } else if (role.id == DraculaTheme.ilusionista.id) {
                        Button(
                            enabled = selectedTargetId != null,
                            onClick = {
                                val tid = selectedTargetId ?: return@Button
                                onSubmitAction(NightAction.IllusionProtect(player.id, tid, reflectAttack = false), null)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF1A237E),
                                contentColor = Color.White,
                                disabledContainerColor = Color.White.copy(alpha = 0.24f),
                                disabledContentColor = Color.White.copy(alpha = 0.8f)
                            )
                        ) { Text(if (selectedTargetId == null) "TOQUE EM ALGUÉM" else "ESCUDO ILUSÓRIO", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) }
                        if (player.illusionHasMirror) {
                            Button(
                                enabled = selectedTargetId != null,
                                onClick = {
                                    val tid = selectedTargetId ?: return@Button
                                    onSubmitAction(NightAction.IllusionProtect(player.id, tid, reflectAttack = true), null)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldAccent,
                                    contentColor = Color(0xFF15182B),
                                    disabledContainerColor = Color.White.copy(alpha = 0.24f),
                                    disabledContentColor = Color.White.copy(alpha = 0.8f)
                                )
                            ) { Text("ESPELHO (1x)", fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center) }
                        }
                    } else if (role.id == DraculaTheme.incendiarioDaCripta.id) {
                        if (oiledCount > 0) {
                            Button(
                                onClick = { onSubmitAction(NightAction.ArsonistIgnite(player.id), null) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldAccent,
                                    contentColor = Color(0xFF15182B)
                                )
                            ) { Text("ATEIAR FOGO ($oiledCount)", fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center) }
                        }
                        if (targets.isNotEmpty()) {
                            Button(
                                enabled = selectedTargetId != null,
                                onClick = {
                                    val tid = selectedTargetId ?: return@Button
                                    onSubmitAction(NightAction.ArsonistOil(player.id, tid), null)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF1A237E),
                                    contentColor = Color.White,
                                    disabledContainerColor = Color.White.copy(alpha = 0.24f),
                                    disabledContentColor = Color.White.copy(alpha = 0.8f)
                                )
                            ) { Text(if (selectedTargetId == null) "TOQUE EM ALGUÉM" else "ENCHARCAR", fontWeight = FontWeight.Bold) }
                        }
                    } else {
                        if (role.timing == ActionTiming.NOTURNO_LIMITADO) {
                            Button(
                                onClick = { onSubmitAction(NightAction.None(player.id), null) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White.copy(alpha = 0.22f),
                                    contentColor = Color.White
                                )
                            ) { Text("PULAR", fontWeight = FontWeight.Bold) }
                        }
                        val isDetective = role.id == DraculaTheme.detetiveDaCripta.id
                        val isMorteDouble = role.id == DraculaTheme.morte.id && targets.size >= 2
                        val confirmReady = if (isDetective || isMorteDouble) {
                            selectedTargetId != null && selectedSecondTargetId != null
                        } else {
                            selectedTargetId != null
                        }
                        val confirmLabel = when {
                            (isDetective || isMorteDouble) && !confirmReady -> "ESCOLHA 2 PESSOAS"
                            isDetective -> "COMPARAR TIMES"
                            isMorteDouble -> "SENTENÇA DA MORTE"
                            selectedTargetId == null -> "TOQUE EM ALGUÉM"
                            role.id in setOf(
                                DraculaTheme.criaDeSangue.id,
                                DraculaTheme.ceifador.id,
                                DraculaTheme.licantropo.id,
                                DraculaTheme.carrascoSombrio.id,
                                DraculaTheme.cacadorDeVampiros.id,
                                DraculaTheme.cacadorDeReliquias.id
                            ) -> "MATAR"
                            role.id in setOf(DraculaTheme.alquimista.id, DraculaTheme.ilusionista.id, DraculaTheme.gargulaDePedra.id) -> "PROTEGER"
                            role.id in setOf(
                                DraculaTheme.oraculoDaLua.id,
                                DraculaTheme.forjadorDeAlmas.id,
                                DraculaTheme.vultoDasMascaras.id
                            ) -> "INVESTIGAR"
                            role.id == DraculaTheme.mediumDoCemiterio.id -> "RESSUSCITAR"
                            role.id == DraculaTheme.guardiaoDoRelogio.id -> "PROTEGER TEMPO"
                            role.id in setOf(DraculaTheme.vingador.id, DraculaTheme.ladraoDeTumulos.id) -> "MARCAR ALVO"
                            role.id == DraculaTheme.alquimistaDaPeste.id -> "ENVENENAR"
                            role.id == DraculaTheme.sacerdoteDaCapela.id -> "ABENÇOAR"
                            role.id == DraculaTheme.escudeiroLeal.id -> "ESCOLTAR"
                            role.id == DraculaTheme.morte.id -> "CEIFAR (PÓS-MORTE)"
                            role.id == DraculaTheme.anjo.id -> "PROTEGER (PÓS-MORTE)"
                            else -> "CONFIRMAR"
                        }
                        Button(
                            enabled = confirmReady,
                            onClick = {
                                val tid = selectedTargetId ?: return@Button
                                val targetPlayer = state.players.first { it.id == tid }
                                val isSilentlyJammed = player.isPoisonedPendingDeath ||
                                    state.currentMoonOmen == MoonOmen.LUA_DOS_SUSSURROS
                                when (role.id) {
                                    DraculaTheme.detetiveDaCripta.id -> {
                                        val tid2 = selectedSecondTargetId ?: return@Button
                                        val target2 = state.players.first { it.id == tid2 }
                                        val sameFaction = targetPlayer.role.faction == target2.role.faction
                                        val reportedSame = if (isSilentlyJammed) !sameFaction else sameFaction
                                        onSubmitAction(
                                            NightAction.DetectiveInspect(player.id, tid, tid2),
                                            "${targetPlayer.name} e ${target2.name}:\n${if (reportedSame) "São do MESMO TIME!" else "São de TIMES DIFERENTES!"}"
                                        )
                                    }
                                    DraculaTheme.sineiro.id -> onSubmitAction(NightAction.Silence(player.id, tid), null)
                                    DraculaTheme.alquimista.id -> onSubmitAction(NightAction.AlchemistProtect(player.id, tid), null)
                                    DraculaTheme.escudeiroLeal.id -> onSubmitAction(NightAction.BodyguardProtect(player.id, tid), null)
                                    DraculaTheme.gargulaDePedra.id -> onSubmitAction(NightAction.GargoyleProtect(player.id, tid), null)
                                    DraculaTheme.cacadorDeReliquias.id -> onSubmitAction(NightAction.RelicAttack(player.id, tid), null)
                                    DraculaTheme.cacadorDeVampiros.id -> onSubmitAction(NightAction.VampireHunterStake(player.id, tid), null)
                                    DraculaTheme.sacerdoteDaCapela.id -> onSubmitAction(NightAction.PriestHolyWater(player.id, tid), null)
                                    DraculaTheme.guardiaoDoRelogio.id -> onSubmitAction(NightAction.ClockRewind(player.id, tid), null)
                                    DraculaTheme.morte.id -> onSubmitAction(NightAction.DeathPostMortemKill(player.id, tid, selectedSecondTargetId), null)
                                    DraculaTheme.anjo.id -> onSubmitAction(NightAction.AngelPostMortemProtect(player.id, tid), null)
                                    DraculaTheme.vingador.id -> onSubmitAction(NightAction.AvengerMark(player.id, tid), null)
                                    DraculaTheme.ladraoDeTumulos.id -> onSubmitAction(NightAction.GraveRobberMark(player.id, tid), null)
                                    DraculaTheme.criaDeSangue.id -> onSubmitAction(NightAction.VampireVote(player.id, tid, false), null)
                                    DraculaTheme.ceifador.id, DraculaTheme.licantropo.id -> onSubmitAction(NightAction.AssassinAttack(player.id, tid), null)
                                    DraculaTheme.carrascoSombrio.id -> onSubmitAction(NightAction.ExecutionerAttack(player.id, tid), null)
                                    DraculaTheme.alquimistaDaPeste.id -> onSubmitAction(NightAction.PlaguePoison(player.id, tid), null)
                                    DraculaTheme.oraculoDaLua.id, DraculaTheme.vultoDasMascaras.id -> {
                                        val shownRole = if (isSilentlyJammed) {
                                            DraculaTheme.allRoles.filter { it.id != targetPlayer.role.id }.random()
                                        } else {
                                            targetPlayer.role
                                        }
                                        onSubmitAction(
                                            NightAction.OracleInspect(player.id, tid),
                                            "${targetPlayer.name} é:\n${shownRole.name} (${shownRole.faction.displayName})"
                                        )
                                    }
                                    DraculaTheme.mediumDoCemiterio.id -> onSubmitAction(
                                        NightAction.MediumRevive(player.id, tid),
                                        null
                                    )
                                    DraculaTheme.forjadorDeAlmas.id -> {
                                        val realCause = state.deathCauses[tid] ?: "Votação da Vila"
                                        val shownCause = if (isSilentlyJammed) {
                                            listOf("Ataque de Vampiros", "Golpe dos Assassinos", "Votação da Vila")
                                                .filter { it != realCause }
                                                .random()
                                        } else {
                                            realCause
                                        }
                                        onSubmitAction(
                                            NightAction.SoulForgeInspect(player.id, tid),
                                            "Ecos de ${targetPlayer.name}:\nCondenado(a) por $shownCause"
                                        )
                                    }
                                    else -> onSubmitAction(NightAction.None(player.id), null)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF1A237E),
                                contentColor = Color.White,
                                disabledContainerColor = Color.White.copy(alpha = 0.24f),
                                disabledContentColor = Color.White.copy(alpha = 0.8f)
                            )
                        ) { Text(confirmLabel, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(nightActionBrush)
                .statusBarsPadding()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                if (player.investigationHistory.isNotEmpty()) {
                    Surface(
                        onClick = { showCluesDialog = true },
                        color = ClipIndigoDark.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "📜 ANOTAÇÕES (${player.investigationHistory.size})",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                IconButton(
                    onClick = { showRuleHelp = true },
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = "Ver regras da classe",
                        tint = Color.White
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    com.jogodeducao.app.ui.components.GothicRoleIcon(
                        roleId = role.id,
                        tint = Color.White,
                        size = 64.dp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = role.name.uppercase(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    if (role.id == DraculaTheme.vultoDasMascaras.id) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Infiltrado às cegas nos inimigos",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                    } else if (role.id == DraculaTheme.cacadorDeRecompensas.id && player.bountyTargetId != null) {
                        val bountyName = state.players.find { it.id == player.bountyTargetId }?.name ?: "Desconhecido"
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Alvo do contrato: $bountyName",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                    } else if (role.id == DraculaTheme.ladraoDeTumulos.id && player.graveTargetId != null) {
                        val graveName = state.players.find { it.id == player.graveTargetId }?.name ?: "Desconhecido"
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Alvo marcado: $graveName",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                    } else if (role.id == DraculaTheme.ilusionista.id) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (player.illusionHasMirror) "Espelho Ilusório (1x): disponível" else "Espelho Ilusório: já utilizado",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                    } else if (role.id == DraculaTheme.incendiarioDaCripta.id) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Encharcados com óleo: $oiledCount",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                    } else if (role.id == DraculaTheme.burgomestre.id) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Seu voto de dia vale por 2 votos!",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                    } else if (role.id == DraculaTheme.dracula.id) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (canDraculaConvert) "Conversões restantes: ${state.draculaConversionsLeft}"
                            else if (state.vampireAlliesForCurrentPlayer.isEmpty()) "Sem aliados e sem conversões — jogue solo!"
                            else "Sem conversões restantes",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                    } else if (player.remainingUses != null && role.maxUses != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Cargas restantes: ${player.remainingUses}/${role.maxUses}",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when {
                            isCarmillaBlocked -> "Você foi hipnotizado(a) por Carmilla e perdeu sua ação nesta noite!"
                            isExecutionerRestNight -> "O Carrasco Sombrio descansa nas noites pares. Volte na próxima noite."
                            isMediumUnavailable -> "O Médium só pode consultar um morto após 2 noites passadas (em noites ímpares a partir da 3ª)."
                            isRobberDone -> "Você já escolheu seu alvo na 1ª noite. Aguarde a morte dele para herdar a classe."
                            isMimicRestNight -> "Você mantém o disfarce nesta noite. Na próxima noite (${state.round + 1}ª) poderá investigar alguém."
                            isPostMortemAlive -> "Seu poder só desperta após a sua morte! Volte a dormir."
                            isPassiveOrUnavailable -> "Não há ação nesta noite. Volte a dormir."
                            else -> RoleVisuals.actionPrompt(role.id)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (showRuleHelp) {
                com.jogodeducao.app.ui.components.RoleDetailDialog(
                    role = role,
                    onDismiss = { showRuleHelp = false }
                )
            }

            if (showCluesDialog) {
                AlertDialog(
                    onDismissRequest = { showCluesDialog = false },
                    title = { Text("Minhas Pistas", fontWeight = FontWeight.Bold, color = GoldAccent) },
                    text = {
                        LazyColumn(
                            modifier = Modifier.height(240.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(player.investigationHistory) { clue ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = ClipIndigoTop),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = clue,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp)
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showCluesDialog = false }) { Text("Fechar") }
                    }
                )
            }

            if (state.vampireAlliesForCurrentPlayer.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Aliados: ${state.vampireAlliesForCurrentPlayer.joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldAccent,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }

            if (player.roleTransitionNotice != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ClipIndigoTop),
                    border = BorderStroke(1.dp, GoldAccent)
                ) {
                    Text(
                        text = player.roleTransitionNotice,
                        style = MaterialTheme.typography.bodySmall,
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (role.id == DraculaTheme.anfitriaoDaCasa.id && doorVisitor != null) {
                Spacer(modifier = Modifier.height(24.dp))
                PlayerAvatar(
                    name = doorVisitor.name,
                    index = doorVisitor.id,
                    photoUri = doorVisitor.photoUri,
                    size = 104.dp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "${doorVisitor.name} está batendo à sua porta!",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            } else if (!isPassiveOrUnavailable) {
                Spacer(modifier = Modifier.height(16.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(targets, key = { it.id }) { target ->
                        val isSelected = selectedTargetId == target.id || selectedSecondTargetId == target.id
                        PlayerAvatar(
                            name = target.name,
                            index = target.id,
                            photoUri = target.photoUri,
                            selected = isSelected,
                            onClick = {
                                if (role.id == DraculaTheme.detetiveDaCripta.id || (role.id == DraculaTheme.morte.id && targets.size >= 2)) {
                                    when {
                                        selectedTargetId == target.id -> selectedTargetId = null
                                        selectedSecondTargetId == target.id -> selectedSecondTargetId = null
                                        selectedTargetId == null -> selectedTargetId = target.id
                                        else -> selectedSecondTargetId = target.id
                                    }
                                } else {
                                    selectedTargetId = target.id
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChroniclesScreen(
    state: MatchUiState,
    onDoneClick: () -> Unit
) {
    BackHandler(enabled = true) { }
    val bgBrush = remember { Brush.verticalGradient(listOf(ClipIndigoTop, MidnightBg)) }
    Scaffold(
        containerColor = MidnightBg,
        bottomBar = {
            Surface(
                color = MidnightBg,
                modifier = Modifier.navigationBarsPadding()
            ) {
                Button(
                    onClick = onDoneClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ClipPink)
                ) {
                    Text("FEITO · IR PARA DISCUSSÃO", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(bgBrush)
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = if (state.lastNightKilled.isEmpty()) "Amanheceu sem vítimas" else "Vítimas desta noite:",
                    style = MaterialTheme.typography.headlineSmall,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold
                )
            }

            if (state.lastNightKilled.isNotEmpty()) {
                items(state.lastNightKilled, key = { it.id }) { victim ->
                    val cause = state.deathCauses[victim.id] ?: ""
                    val isFireDeath = cause.contains("Fogo", ignoreCase = true) || cause.contains("Incendiário", ignoreCase = true)
                    val isSilentMoon = state.currentMoonOmen == MoonOmen.LUA_SILENCIOSA
                    val (badgeLabel, badgeColor, badgeIcon) = when {
                        !isSilentMoon && isFireDeath -> Triple("🔥 INCINERADO PELO FOGO", Color(0xFFFF6D00), Icons.Rounded.Whatshot)
                        else -> Triple("💀 ELIMINADO NA NOITE", CrimsonAccent, Icons.Rounded.Dangerous)
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isFireDeath && !isSilentMoon) Color(0xFF2D160C) else ClipIndigoDark
                        ),
                        border = BorderStroke(1.5.dp, badgeColor.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            PlayerAvatar(
                                name = victim.name,
                                index = victim.id,
                                photoUri = victim.photoUri,
                                isDead = true,
                                size = 62.dp,
                                showNameLabel = false
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = victim.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                if (state.config.revealRoleOnDeath && state.currentMoonOmen != MoonOmen.NEVOA_DENSA) {
                                    Text(
                                        text = "${victim.role.name} (${victim.role.faction.displayName})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFFF8A80),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Surface(
                                    color = badgeColor.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.6f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = badgeIcon,
                                            contentDescription = null,
                                            tint = badgeColor,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = badgeLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Crônicas da ${state.round}ª Noite",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            items(state.lastChronicles) { entry ->
                val (tag, borderColor, badgeTextColor) = when (entry.level) {
                    ChronicleLevel.FATO_CONFIRMADO -> Triple("FATO CONFIRMADO", CrimsonAccent, Color(0xFFFF8A80))
                    ChronicleLevel.EVIDENCIA_PARCIAL -> Triple("EVIDÊNCIA PARCIAL", GoldAccent, GoldAccent)
                    ChronicleLevel.INTERPRETACAO_INCERTA -> Triple("INTERPRETAÇÃO INCERTA", TextMuted, Color(0xFFE2E8F0))
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF232B52)),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, borderColor.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Surface(
                            color = borderColor.copy(alpha = 0.24f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeTextColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(entry.message, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiscussionScreen(
    initialSeconds: Int,
    players: List<PlayerState>,
    onEndDiscussionClick: () -> Unit,
    onExitMatchClick: (() -> Unit)? = null
) {
    BackHandler(enabled = true) { }
    var remaining by remember(initialSeconds) { mutableIntStateOf(initialSeconds) }
    var started by remember { mutableStateOf(false) }
    var paused by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(started, paused) {
        while (started && !paused && remaining > 0) {
            delay(1000L)
            remaining--
        }
    }

    val mins = remaining / 60
    val secs = remaining % 60
    val formatted = "%02d:%02d".format(mins, secs)
    val alivePlayers = remember(players) { players.filter { it.isAlive } }
    val deadPlayers = remember(players) { players.filter { !it.isAlive } }

    Scaffold(
        containerColor = MidnightBg,
        bottomBar = {
            Surface(
                color = MidnightBg,
                modifier = Modifier.navigationBarsPadding()
            ) {
                Button(
                    onClick = if (!started) ({ started = true }) else onEndDiscussionClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (!started) "COMEÇAR A DISCUSSÃO" else "TERMINAR A DISCUSSÃO",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(padding)
        ) {
            if (onExitMatchClick != null) {
                IconButton(
                    onClick = { showExitConfirm = true },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Sair da partida", tint = TextMuted)
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.HourglassBottom,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Discussão",
                    style = MaterialTheme.typography.headlineLarge,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Vivos (${alivePlayers.size}) · Eliminados (${deadPlayers.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    players.forEach { p ->
                        PlayerAvatar(
                            name = p.name,
                            index = p.id,
                            photoUri = p.photoUri,
                            size = 48.dp,
                            isDead = !p.isAlive
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                if (!started) {
                    Text(
                        text = "Todos debatem as suspeitas. Quem investigou, protegeu ou guarda um Voto Fantasma decide o que revelar na roda!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ClipIndigoTop),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = formatted,
                            style = MaterialTheme.typography.displayLarge,
                            color = GoldAccent,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 36.dp, vertical = 18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { paused = !paused }) {
                            Icon(
                                imageVector = if (paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (paused) "RETOMAR" else "PAUSAR", color = GoldAccent)
                        }
                        OutlinedButton(onClick = { remaining += 60 }) {
                            Text("+ 1:00", color = GoldAccent)
                        }
                    }
                }
            }
        }
    }
    if (showExitConfirm && onExitMatchClick != null) {
        ExitMatchDialog(
            onConfirm = { showExitConfirm = false; onExitMatchClick() },
            onDismiss = { showExitConfirm = false }
        )
    }
}

@Composable
fun VotingScreen(
    state: MatchUiState,
    onCastVote: (Int?) -> Unit,
    onSniperGuess: (Int, String) -> Unit,
    onConfirmExposedSniper: () -> Unit,
    onConfirmKilledVoter: () -> Unit
) {
    BackHandler(enabled = true) { }
    val haptic = LocalHapticFeedback.current

    // 1. Se o Adivinho Sombrio errou o tiro, entrega o atirador na hora para toda a mesa!
    val exposedId = state.votingSniperExposedDeadId
    if (exposedId != null) {
        val shooter = state.players.find { it.id == exposedId }
        LaunchedEffect(exposedId) {
            SoundEffects.playDeathSting(state.config.soundEnabled)
        }
        Scaffold(containerColor = Color(0xFF3E0B15)) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF560A13), Color(0xFF28060D), MidnightBg)))
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(padding)
                    .padding(28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "TIRO ERRADO NA VOTAÇÃO!",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))
                if (shooter != null) {
                    PlayerAvatar(name = shooter.name, index = shooter.id, photoUri = shooter.photoUri, size = 104.dp, showNameLabel = false)
                    Spacer(modifier = Modifier.height(14.dp))
                }
                Text(
                    text = "${shooter?.name ?: "O atirador"} errou o palpite e revelou ser o Adivinho Sombrio!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "O disparo saiu pela culatra e ele(a) caiu morto(a) diante de toda a vila.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onConfirmExposedSniper()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ClipPink)
                ) {
                    Text("CONTINUAR VOTAÇÃO", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
        return
    }

    val voter = state.currentVotingPlayer ?: return
    var selectedId by remember(voter.id) { mutableStateOf<Int?>(null) }
    var secretReady by remember(voter.id) { mutableStateOf(!state.config.hideVoteCounts) }
    var showSniperDialog by remember(voter.id) { mutableStateOf(false) }
    val candidates = remember(state.players, voter.id) { state.players.filter { it.isAlive && it.id != voter.id } }
    val voteCounts = remember(state.votesCast) { state.votesCast.values.filterNotNull().groupingBy { it }.eachCount() }

    if (!secretReady) {
        Scaffold(containerColor = MidnightBg) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(padding)
                    .padding(28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PlayerAvatar(name = voter.name, index = voter.id, photoUri = voter.photoUri, size = 96.dp, showNameLabel = false)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Voto Secreto · Passe para ${voter.name}",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(28.dp))
                Button(
                    onClick = { secretReady = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("SOU ${voter.name.uppercase()} · VOTAR", fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    // 2. Se o jogador atual foi abatido silenciosamente pelo Adivinho Sombrio antes da sua vez, descobre aqui!
    if (voter.id in state.votingSniperKilledIds) {
        LaunchedEffect(voter.id) {
            SoundEffects.playDeathSting(state.config.soundEnabled)
        }
        Scaffold(containerColor = Color(0xFF28060D)) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(ClipIndigoTop, Color(0xFF4A0A16), Color(0xFF28060D))))
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(padding)
                    .padding(28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "VOCÊ MORREU NA VOTAÇÃO!",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))
                PlayerAvatar(name = voter.name, index = voter.id, photoUri = voter.photoUri, size = 104.dp, showNameLabel = false)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "${voter.name}, o Adivinho Sombrio acertou sua classe e abateu você antes do seu voto!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onConfirmKilledVoter()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ClipPink)
                ) {
                    Text("OK · PASSAR O APARELHO", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
        return
    }

    val canSniperShoot = voter.isAlive && voter.role.id == DraculaTheme.adivinhoSombrio.id && (voter.remainingUses ?: 0) > 0

    val nightActionBrush = Brush.verticalGradient(listOf(ClipIndigoTop, Color(0xFF3E0B15), Color(0xFF560A13)))
    Scaffold(
        containerColor = Color(0xFF560A13),
        bottomBar = {
            Surface(
                color = Color(0xFF560A13),
                modifier = Modifier.navigationBarsPadding()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (voter.voteBlockedTomorrow) {
                        Button(
                            onClick = { onCastVote(null) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ClipPink)
                        ) {
                            Text("OK · PASSAR O APARELHO", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    } else {
                        if (canSniperShoot) {
                            Button(
                                enabled = selectedId != null,
                                onClick = { showSniperDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CrimsonAccent,
                                    disabledContainerColor = CrimsonAccent.copy(alpha = 0.35f),
                                    contentColor = Color.White
                                )
                            ) {
                                Text(
                                    text = if (selectedId == null) {
                                        "SELECIONE UM ALVO PARA DISPARAR (${voter.remainingUses} REST.)"
                                    } else {
                                        "DISPARO DA SOMBRA (${voter.remainingUses} REST.)"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val effectiveAllowSkip = !voter.isAlive || (state.config.allowSkipVote && state.currentMoonOmen != MoonOmen.JUIZO_DA_VILA)
                            if (effectiveAllowSkip) {
                                Button(
                                    onClick = { onCastVote(null) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ClipIndigoTop)
                                ) { Text(if (!voter.isAlive) "GUARDAR VOTO" else "PULAR VOTO", color = Color.White, fontWeight = FontWeight.Bold) }
                            }
                            Button(
                                enabled = selectedId != null,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    SoundEffects.playVoteGavel(state.config.soundEnabled)
                                    onCastVote(selectedId)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF1A237E),
                                    disabledContainerColor = Color(0xFF1A237E).copy(alpha = 0.4f),
                                    contentColor = Color.White,
                                    disabledContentColor = Color.White.copy(alpha = 0.6f)
                                )
                            ) { Text(if (!voter.isAlive) "USAR VOTO FANTASMA" else "VOTAR", fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(ClipIndigoTop, Color(0xFF3E0B15), Color(0xFF560A13))))
                .padding(padding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.Gavel,
                contentDescription = null,
                tint = GoldAccent,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Votação (${state.votingIndex + 1}/${state.votingQueueIds.size})",
                style = MaterialTheme.typography.labelLarge,
                color = GoldAccent
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Voto de ${voter.name}",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            if (!voter.isAlive) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = Color(0xFF6A1B9A).copy(alpha = 0.45f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.8f))
                ) {
                    Text(
                        text = "VOTO FANTASMA (1 uso restante nesta partida)",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            } else if (voter.voteBlockedTomorrow) {
                Spacer(modifier = Modifier.height(24.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ClipIndigoDark),
                    border = BorderStroke(1.5.dp, CrimsonAccent.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "DIREITO DE VOTO ANULADO",
                            style = MaterialTheme.typography.titleSmall,
                            color = CrimsonAccent,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Você foi hipnotizado(a) por Carmilla e perdeu o direito de votar nesta rodada.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else if (voter.role.id == DraculaTheme.burgomestre.id) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Burgomestre: seu voto vale por 2!",
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold
                )
            }
            if (!voter.voteBlockedTomorrow) {
                Spacer(modifier = Modifier.height(16.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val effectiveHideVotes = (state.config.hideVoteCounts || state.currentMoonOmen == MoonOmen.LUA_OCULTA) &&
                        state.currentMoonOmen != MoonOmen.LUA_DA_VERDADE
                    items(candidates, key = { it.id }) { candidate ->
                        val count = if (!effectiveHideVotes) voteCounts[candidate.id] ?: 0 else 0
                        PlayerAvatar(
                            name = candidate.name,
                            index = candidate.id,
                            photoUri = candidate.photoUri,
                            selected = selectedId == candidate.id,
                            badgeCount = count,
                            onClick = { selectedId = candidate.id }
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }

    if (showSniperDialog && selectedId != null) {
        val targetName = state.players.find { it.id == selectedId }?.name ?: "Alvo"
        var sniperSearch by remember(voter.id, showSniperDialog) { mutableStateOf("") }
        var sniperFactionFilter by remember(voter.id, showSniperDialog) { mutableStateOf<Faction?>(null) }
        val guessableRoles = remember(state.config.enabledRoleIds, state.config.randomRolesMode, sniperSearch, sniperFactionFilter) {
            DraculaTheme.allRoles.filter { r ->
                r.id != DraculaTheme.adivinhoSombrio.id &&
                    (r.id in state.config.enabledRoleIds || !state.config.randomRolesMode) &&
                    (sniperFactionFilter == null || r.faction == sniperFactionFilter) &&
                    (sniperSearch.isBlank() || r.name.contains(sniperSearch.trim(), ignoreCase = true))
            }
        }
        AlertDialog(
            onDismissRequest = { showSniperDialog = false },
            title = { Text("Adivinhar classe de $targetName", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sniperSearch,
                        onValueChange = { sniperSearch = it },
                        placeholder = { Text("Buscar classe...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = sniperFactionFilter == null,
                                onClick = { sniperFactionFilter = null },
                                label = { Text("Todas") }
                            )
                        }
                        items(Faction.entries) { f ->
                            FilterChip(
                                selected = sniperFactionFilter == f,
                                onClick = { sniperFactionFilter = if (sniperFactionFilter == f) null else f },
                                label = { Text(f.displayName) }
                            )
                        }
                    }
                    LazyColumn(modifier = Modifier.height(250.dp)) {
                        items(guessableRoles, key = { it.id }) { r ->
                            TextButton(
                                onClick = {
                                    val tid = selectedId ?: return@TextButton
                                    showSniperDialog = false
                                    selectedId = null
                                    onSniperGuess(tid, r.id)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${r.name} (${r.faction.displayName})",
                                    color = Color.White,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSniperDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun DayResultScreen(
    state: MatchUiState,
    onDoneClick: () -> Unit
) {
    BackHandler(enabled = true) { }
    val lynched = state.lastLynchedPlayer
    val bgBrush = remember { Brush.verticalGradient(listOf(ClipIndigoTop, Color(0xFF28060D), MidnightBg)) }
    Scaffold(containerColor = MidnightBg) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bgBrush)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(padding)
                .padding(28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (lynched != null) "A vila eliminou:" else "Resultado da Votação",
                style = MaterialTheme.typography.headlineSmall,
                color = GoldAccent,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(20.dp))
            if (lynched != null) {
                PlayerAvatar(
                    name = lynched.name,
                    index = lynched.id,
                    photoUri = lynched.photoUri,
                    isDead = true,
                    size = 96.dp
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ClipIndigoTop.copy(alpha = 0.85f)),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = state.dayResultMessage,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    if (lynched != null && state.config.revealRoleOnDeath && state.currentMoonOmen != MoonOmen.NEVOA_DENSA) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Função: ${lynched.role.name} (${lynched.role.faction.displayName})",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onDoneClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ClipPink, contentColor = Color.White)
            ) { Text("FEITO", fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
fun GameOverScreen(
    state: MatchUiState,
    onPlayAgainClick: () -> Unit,
    onDoneClick: () -> Unit
) {
    BackHandler(enabled = true) { }
    Scaffold(
        containerColor = MidnightBg,
        bottomBar = {
            Surface(
                color = MidnightBg,
                modifier = Modifier.navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDoneClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) { Text("INÍCIO", fontWeight = FontWeight.Bold) }
                    Button(
                        onClick = onPlayAgainClick,
                        modifier = Modifier
                            .weight(1.4f)
                            .height(52.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ClipPink)
                    ) { Text("JOGAR NOVAMENTE", fontWeight = FontWeight.Bold, color = Color.White) }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = "Vitória: ${state.winner?.displayName ?: "Fim de Jogo"}!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = state.winReason, style = MaterialTheme.typography.bodyLarge, color = Color.White)
                Spacer(modifier = Modifier.height(10.dp))
            }

            items(state.players) { p ->
                val won = p.role.id != DraculaTheme.morto.id && p.role.faction == state.winner
                val deathCause = state.deathCauses[p.id]
                val roleLabel = if (p.initialRole.id != p.role.id) {
                    "${p.initialRole.name} → ${p.role.name} (${p.role.faction.displayName})"
                } else {
                    "${p.role.name} (${p.role.faction.displayName})"
                }
                Card(colors = CardDefaults.cardColors(containerColor = ClipIndigoLight)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlayerAvatar(
                            name = p.name,
                            index = p.id,
                            photoUri = p.photoUri,
                            size = 44.dp,
                            isDead = !p.isAlive,
                            showNameLabel = false
                        )
                        Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                            Text(
                                text = "${if (won) "♛ " else ""}${p.name}",
                                fontWeight = FontWeight.Bold,
                                color = if (won) GoldAccent else Color.White
                            )
                            Text(
                                text = roleLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCBD5E1)
                            )
                            if (!p.isAlive) {
                                Text(
                                    text = if (deathCause != null) "Eliminado(a): $deathCause" else "Eliminado(a) na votação",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldAccent.copy(alpha = 0.85f)
                                )
                            }
                        }
                        com.jogodeducao.app.ui.components.GothicRoleIcon(
                            roleId = p.role.id,
                            tint = RoleVisuals.factionColor(p.role.faction),
                            size = 28.dp
                        )
                    }
                }
            }
        }
    }
}
