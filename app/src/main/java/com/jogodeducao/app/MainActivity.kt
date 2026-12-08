package com.jogodeducao.app

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.jogodeducao.app.game.shared.models.MatchPhase
import com.jogodeducao.app.game.shared.models.MoonOmen
import com.jogodeducao.app.ui.components.SoundEffects
import com.jogodeducao.app.ui.screens.ChroniclesScreen
import com.jogodeducao.app.ui.screens.DayResultScreen
import com.jogodeducao.app.ui.screens.DiscussionScreen
import com.jogodeducao.app.ui.screens.GameOverScreen
import com.jogodeducao.app.ui.screens.MasterIntroScreen
import com.jogodeducao.app.ui.screens.MatchViewModel
import com.jogodeducao.app.ui.screens.NightTurnScreen
import com.jogodeducao.app.ui.screens.PhaseTransitionScreen
import com.jogodeducao.app.ui.screens.RoleRevealScreen
import com.jogodeducao.app.ui.screens.SetupViewModel
import com.jogodeducao.app.ui.screens.SetupWizardHost
import com.jogodeducao.app.ui.screens.VotingScreen
import com.jogodeducao.app.ui.theme.JogoDeducaoTheme

/**
 * Activity principal do aplicativo offline em aparelho único.
 * Orquestra o fluxo completo do jogo base (Setup -> Mestre -> Noite -> Crônicas -> Discussão -> Votação -> Resultado).
 */
class MainActivity : ComponentActivity() {
    private val setupViewModel: SetupViewModel by viewModels()
    private val matchViewModel: MatchViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JogoDeducaoTheme {
                val matchState by matchViewModel.uiState.collectAsState()

                // Mantém a tela acesa durante toda a partida para evitar bloqueio ao passar o aparelho
                DisposableEffect(matchState.phase != MatchPhase.SETUP) {
                    if (matchState.phase != MatchPhase.SETUP) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    }
                    onDispose {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    }
                }

                LaunchedEffect(matchState.phase, matchState.round) {
                    val soundEnabled = matchState.config.soundEnabled
                    when (matchState.phase) {
                        MatchPhase.NIGHT_INTRO -> SoundEffects.playNightBell(soundEnabled)
                        MatchPhase.DAY_INTRO -> if (matchState.nightInterruptedByDiva) {
                            SoundEffects.playDeathSting(soundEnabled)
                        } else {
                            SoundEffects.playDawnChime(soundEnabled)
                        }
                        MatchPhase.CHRONICLES -> if (matchState.lastNightKilled.isNotEmpty()) {
                            SoundEffects.playDeathSting(soundEnabled)
                        } else {
                            SoundEffects.playDawnChime(soundEnabled)
                        }
                        MatchPhase.DAY_RESULT -> if (matchState.lastLynchedPlayer != null) {
                            SoundEffects.playDeathSting(soundEnabled)
                        }
                        MatchPhase.GAME_OVER -> {
                            SoundEffects.playVictoryFanfare(soundEnabled)
                            setupViewModel.recordMatchResult(matchState)
                        }
                        else -> Unit
                    }
                }

                AnimatedContent(
                    targetState = matchState.phase,
                    transitionSpec = {
                        (fadeIn(tween(320)) + scaleIn(initialScale = 0.96f, animationSpec = tween(320))) togetherWith
                            (fadeOut(tween(200)) + scaleOut(targetScale = 1.02f, animationSpec = tween(200)))
                    },
                    label = "phase"
                ) { phase ->
                when (phase) {
                    MatchPhase.SETUP -> SetupWizardHost(
                        viewModel = setupViewModel,
                        onStartMatchClick = { config -> matchViewModel.startMatch(config) }
                    )
                    MatchPhase.MASTER_INTRO -> MasterIntroScreen(
                        masterPlayer = matchState.players.firstOrNull(),
                        onReadyClick = matchViewModel::proceedFromMasterIntro,
                        onCancelClick = matchViewModel::returnToSetup
                    )
                    MatchPhase.ROLE_REVEAL -> RoleRevealScreen(
                        state = matchState,
                        onRevealClick = matchViewModel::revealNightPlayer,
                        onConfirmClick = matchViewModel::confirmRoleRevealAndAdvance
                    )
                    MatchPhase.NIGHT_INTRO -> PhaseTransitionScreen(
                        title = "${matchState.round}. Noite",
                        subtitle = "Anoiteceu. Todos os jogadores fecham os olhos e vão dormir.\nO mestre entrega o aparelho para cada jogador em ordem.",
                        omenBanner = if (matchState.round >= 2) {
                            "${matchState.currentMoonOmen.title}: ${matchState.currentMoonOmen.description}"
                        } else null,
                        onReadyClick = matchViewModel::startNightPhase,
                        onExitMatchClick = matchViewModel::returnToSetup
                    )
                    MatchPhase.NIGHT_TURN -> NightTurnScreen(
                        state = matchState,
                        onRevealClick = matchViewModel::revealNightPlayer,
                        onSubmitAction = matchViewModel::submitNightAction,
                        onConfirmPrivateResult = matchViewModel::confirmPrivateResultAndAdvance
                    )
                    MatchPhase.DAY_INTRO -> PhaseTransitionScreen(
                        title = if (matchState.nightInterruptedByDiva) "Noite Interrompida!" else "${matchState.round}. Dia",
                        subtitle = if (matchState.nightInterruptedByDiva) {
                            "O último eco da Diva da Ópera cortou a madrugada!\nOs demais jogadores não agiram nesta noite. Entregue o aparelho ao mestre para anunciar o ocorrido e abrir a votação."
                        } else {
                            "Amanheceu, a vila acorda.\nEntregue o aparelho ao mestre do jogo para anunciar o resultado."
                        },
                        onReadyClick = matchViewModel::proceedFromDayIntro,
                        onExitMatchClick = matchViewModel::returnToSetup
                    )
                    MatchPhase.CHRONICLES -> ChroniclesScreen(
                        state = matchState,
                        onDoneClick = matchViewModel::proceedFromChronicles
                    )
                    MatchPhase.DISCUSSION -> DiscussionScreen(
                        initialSeconds = when (matchState.currentMoonOmen) {
                            MoonOmen.VENTOS_DA_CRIPTA -> matchState.config.discussionSeconds + 60
                            MoonOmen.PRESSA_DA_MEIA_NOITE -> (matchState.config.discussionSeconds / 2).coerceAtLeast(30)
                            else -> matchState.config.discussionSeconds
                        },
                        players = matchState.players,
                        onEndDiscussionClick = matchViewModel::startVoting,
                        onExitMatchClick = matchViewModel::returnToSetup
                    )
                    MatchPhase.VOTING -> VotingScreen(
                        state = matchState,
                        onCastVote = matchViewModel::castVote,
                        onSniperGuess = matchViewModel::castShadowVoteShot,
                        onConfirmExposedSniper = matchViewModel::confirmSniperDeathAndAdvance,
                        onConfirmKilledVoter = matchViewModel::confirmKilledVoterAdvance
                    )
                    MatchPhase.DAY_RESULT -> DayResultScreen(
                        state = matchState,
                        onDoneClick = matchViewModel::proceedFromDayResult
                    )
                    MatchPhase.GAME_OVER -> GameOverScreen(
                        state = matchState,
                        onPlayAgainClick = { matchViewModel.startMatch(matchState.config) },
                        onDoneClick = matchViewModel::returnToSetup
                    )
                }
                }
            }
        }
    }
}
