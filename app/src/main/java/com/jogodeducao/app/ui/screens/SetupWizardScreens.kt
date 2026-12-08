package com.jogodeducao.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jogodeducao.app.R
import com.jogodeducao.app.data.local.SavedPlayerEntity
import com.jogodeducao.app.game.engine.setup.MatchSetupGenerator
import com.jogodeducao.app.game.shared.configuration.MatchConfig
import com.jogodeducao.app.game.shared.models.Faction
import com.jogodeducao.app.game.shared.models.RoleDefinition
import com.jogodeducao.app.game.themes.dracula.DraculaTheme
import com.jogodeducao.app.ui.components.GothicRoleIcon
import com.jogodeducao.app.ui.components.PlayerAvatar
import com.jogodeducao.app.ui.components.RoleVisuals
import com.jogodeducao.app.ui.theme.CardLight
import com.jogodeducao.app.ui.theme.CardTextDark
import com.jogodeducao.app.ui.theme.ClipIndigoLight
import com.jogodeducao.app.ui.theme.ClipIndigoTop
import com.jogodeducao.app.ui.theme.ClipPink
import com.jogodeducao.app.ui.theme.CrimsonAccent
import com.jogodeducao.app.ui.theme.GoldAccent
import com.jogodeducao.app.ui.theme.MidnightTopBar
import com.jogodeducao.app.ui.theme.TextMuted

@Composable
fun SetupWizardHost(
    viewModel: SetupViewModel,
    onStartMatchClick: (MatchConfig) -> String?
) {
    val state by viewModel.uiState.collectAsState()
    BackHandler(enabled = state.step != SetupStep.HOME) {
        when (state.step) {
            SetupStep.LIBRARY, SetupStep.SCOREBOARD, SetupStep.THEME -> viewModel.goToStep(SetupStep.HOME)
            SetupStep.PLAYERS -> viewModel.goToStep(SetupStep.THEME)
            SetupStep.ROLES -> viewModel.goToStep(SetupStep.PLAYERS)
            SetupStep.SETTINGS -> viewModel.goToStep(SetupStep.ROLES)
            SetupStep.HOME -> Unit
        }
    }

    AnimatedContent(
        targetState = state.step,
        transitionSpec = {
            val forward = targetState.ordinal >= initialState.ordinal
            (slideInHorizontally(tween(260)) { if (forward) it / 4 else -it / 4 } + fadeIn(tween(260))) togetherWith
                (slideOutHorizontally(tween(200)) { if (forward) -it / 5 else it / 5 } + fadeOut(tween(180)))
        },
        label = "setupStep"
    ) { step ->
    when (step) {
        SetupStep.HOME -> HomeScreen(
            libraryCount = state.libraryPlayers.size,
            matchCount = state.matchHistory.size,
            onNewGameClick = { viewModel.goToStep(SetupStep.THEME) },
            onLibraryClick = { viewModel.goToStep(SetupStep.LIBRARY) },
            onScoreboardClick = { viewModel.goToStep(SetupStep.SCOREBOARD) }
        )
        SetupStep.SCOREBOARD -> ScoreboardScreen(
            history = state.matchHistory,
            onClearHistory = viewModel::clearMatchHistory,
            onBackClick = { viewModel.goToStep(SetupStep.HOME) }
        )
        SetupStep.THEME -> ThemeSelectionScreen(
            onSelectDraculaAndNext = { viewModel.goToStep(SetupStep.PLAYERS) },
            onBackClick = { viewModel.goToStep(SetupStep.HOME) }
        )
        SetupStep.LIBRARY -> PlayerLibraryScreen(
            libraryPlayers = state.libraryPlayers,
            inputError = state.inputError,
            onAddToLibrary = viewModel::addToLibraryOnly,
            onUpdatePhoto = viewModel::updatePlayerPhoto,
            onDeleteFromLibrary = viewModel::removeFromLibrary,
            onBackClick = { viewModel.goToStep(SetupStep.HOME) }
        )
        SetupStep.PLAYERS -> PlayersSetupScreen(
            players = state.config.playerNames,
            playerPhotos = state.config.playerPhotos,
            libraryPlayers = state.libraryPlayers,
            inputError = state.inputError,
            onAddPlayer = viewModel::addPlayer,
            onAddFromLibrary = viewModel::addPlayerFromLibrary,
            onAddAllFromLibrary = viewModel::addAllFromLibrary,
            onShufflePlayers = viewModel::shufflePlayers,
            onClearPlayers = viewModel::clearSelectedPlayers,
            onUpdatePhoto = viewModel::updatePlayerPhoto,
            onMovePlayer = viewModel::movePlayer,
            onRemovePlayer = viewModel::removePlayer,
            onBackClick = { viewModel.goToStep(SetupStep.THEME) },
            onNextClick = { viewModel.goToStep(SetupStep.ROLES) }
        )
        SetupStep.ROLES -> RolesSetupScreen(
            config = state.config,
            onRandomModeChanged = viewModel::setRandomRolesMode,
            onEnableAll = viewModel::enableAllRoles,
            onEnableEssentials = viewModel::enableEssentialRolesOnly,
            onToggleRole = viewModel::toggleRole,
            onAdjustManual = viewModel::adjustManualCount,
            onBackClick = { viewModel.goToStep(SetupStep.PLAYERS) },
            onNextClick = { viewModel.goToStep(SetupStep.SETTINGS) }
        )
        SetupStep.SETTINGS -> MatchSettingsScreen(
            config = state.config,
            onRevealOnDeathChanged = viewModel::setRevealRoleOnDeath,
            onNoFirstNightDeathsChanged = viewModel::setNoFirstNightDeaths,
            onSoundEnabledChanged = viewModel::setSoundEnabled,
            onGhostVoteChanged = viewModel::setGhostVoteEnabled,
            onAllowSkipVoteChanged = viewModel::setAllowSkipVote,
            onHideVotesChanged = viewModel::setHideVoteCounts,
            onDiscussionSecondsChanged = viewModel::setDiscussionSeconds,
            onBackClick = { viewModel.goToStep(SetupStep.ROLES) },
            onStartMatchClick = { onStartMatchClick(state.config) }
        )
    }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSelectionScreen(
    onSelectDraculaAndNext: () -> Unit,
    onBackClick: () -> Unit
) {
    val upcomingThemes = listOf(
        Triple("Mansão Blackwood", "Mistério vitoriano, detetives e conspiradores.", Icons.Rounded.AutoAwesome),
        Triple("Estação Orbital Zero", "Sabotadores e parasitas em colônia espacial.", Icons.Rounded.Public),
        Triple("Noite do Folclore", "Lendas sombrias e mistérios da mata.", Icons.Rounded.Bedtime)
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Escolher Universo", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ClipIndigoTop)
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.navigationBarsPadding()
            ) {
                Column {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                    Button(
                        onClick = onSelectDraculaAndNext,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(54.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonAccent)
                    ) {
                        Text("JOGAR COM TEMA DRÁCULA", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "DISPONÍVEL AGORA",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onSelectDraculaAndNext),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(2.dp, GoldAccent),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF2B193D), Color(0xFF1F2442))
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.home_castle_emblem),
                                contentDescription = "Tema Drácula",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, GoldAccent, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    color = GoldAccent.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = GoldAccent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            "SELECIONADO · ${DraculaTheme.allRoles.size} CLASSES",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = DraculaTheme.displayName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Vampiros do Castelo Carmesim, Caçadores de Estacas, Alquimista, Ilusionista, Bruxa do Grimório e Crônicas da Noite.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFDCE3F0)
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "PRÓXIMOS UNIVERSOS (EM BREVE)",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold
                )
            }

            items(upcomingThemes) { (title, desc, icon) ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = ClipIndigoTop),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(ClipIndigoLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = TextMuted)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(desc, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.Rounded.Lock, contentDescription = "Em breve", tint = TextMuted, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    libraryCount: Int,
    matchCount: Int,
    onNewGameClick: () -> Unit,
    onLibraryClick: () -> Unit,
    onScoreboardClick: () -> Unit
) {
    var showHowToPlay by remember { mutableStateOf(false) }
    val bgBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF090B12), Color(0xFF1A101E), Color(0xFF3E0B14))
    )
    Scaffold(containerColor = Color.Transparent) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bgBrush)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val homePulse = rememberInfiniteTransition(label = "homePulse")
            val auraScale by homePulse.animateFloat(
                initialValue = 0.96f,
                targetValue = 1.06f,
                animationSpec = infiniteRepeatable(tween(2200), RepeatMode.Reverse),
                label = "auraScale"
            )
            Box(
                modifier = Modifier.size(164.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size((154 * auraScale).dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(CrimsonAccent.copy(alpha = 0.34f), Color.Transparent)
                            )
                        )
                )
                Image(
                    painter = painterResource(id = R.drawable.home_circle_emblem),
                    contentDescription = "Emblema Círculo das Sombras",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(136.dp)
                        .clip(CircleShape)
                        .border(2.5.dp, GoldAccent.copy(alpha = 0.85f), CircleShape)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Círculo das Sombras",
                style = MaterialTheme.typography.headlineMedium,
                color = GoldAccent,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Jogo presencial · Um único celular",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.82f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(22.dp))
            Button(
                onClick = onNewGameClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ClipPink)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "NOVO JOGO",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onLibraryClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.55f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = ClipIndigoTop.copy(alpha = 0.75f),
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Rounded.Group, contentDescription = null, tint = GoldAccent)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "BIBLIOTECA DE JOGADORES ($libraryCount)",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    fontSize = 12.5.sp
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onScoreboardClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = ClipIndigoTop.copy(alpha = 0.55f),
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Rounded.Star, contentDescription = null, tint = GoldAccent)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (matchCount > 0) "PLACAR DO GRUPO ($matchCount)" else "PLACAR DO GRUPO",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            TextButton(onClick = { showHowToPlay = true }) {
                Text(
                    text = "COMO JOGAR",
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
    if (showHowToPlay) {
        AlertDialog(
            onDismissRequest = { showHowToPlay = false },
            title = { Text("Como Jogar", fontWeight = FontWeight.Bold, color = GoldAccent) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("1. Um único celular passa de mão em mão durante a Noite para cada jogador usar seu poder em segredo.")
                    Text("2. De manhã, as Crônicas revelam quem caiu na madrugada. Todos debatem no cronômetro e votam para eliminar um suspeito.")
                    Text("3. Times: Vila (elimina todos os inimigos), Vampiros (igualam em número), Assassinos e Incendiário (último vivo) e Especiais.")
                    Text("4. A partir da 2ª Noite, um Presságio da Lua altera as regras da rodada!")
                }
            },
            confirmButton = {
                TextButton(onClick = { showHowToPlay = false }) { Text("ENTENDI", color = GoldAccent) }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerLibraryScreen(
    libraryPlayers: List<SavedPlayerEntity>,
    inputError: String?,
    onAddToLibrary: (String, String?) -> Boolean,
    onUpdatePhoto: (String, String?) -> Unit,
    onDeleteFromLibrary: (Long) -> Unit,
    onBackClick: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var draftName by remember { mutableStateOf("") }
    var draftPhotoUri by remember { mutableStateOf<String?>(null) }
    var photoTargetName by remember { mutableStateOf<String?>(null) }

    val newPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) draftPhotoUri = uri.toString()
    }
    val editPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val target = photoTargetName
        if (uri != null && target != null) {
            onUpdatePhoto(target, uri.toString())
        }
        photoTargetName = null
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Biblioteca (${libraryPlayers.size})", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ClipIndigoTop)
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.navigationBarsPadding()
            ) {
                Button(
                    onClick = {
                        draftName = ""
                        draftPhotoUri = null
                        showAddDialog = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("CADASTRAR NA BIBLIOTECA", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(libraryPlayers, key = { _, item -> item.id }) { index, saved ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlayerAvatar(
                            name = saved.name,
                            index = index,
                            photoUri = saved.photoUri,
                            size = 52.dp,
                            showNameLabel = false,
                            onClick = {
                                photoTargetName = saved.name
                                editPhotoPicker.launch("image/*")
                            }
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 12.dp)
                        ) {
                            Text(saved.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Toque na foto para alterar", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                        IconButton(onClick = { onDeleteFromLibrary(saved.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Remover", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Novo na Biblioteca") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    PlayerAvatar(
                        name = draftName.ifBlank { "?" },
                        index = libraryPlayers.size,
                        photoUri = draftPhotoUri,
                        size = 76.dp,
                        showNameLabel = false,
                        onClick = { newPhotoPicker.launch("image/*") }
                    )
                    TextButton(onClick = { newPhotoPicker.launch("image/*") }) {
                        Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (draftPhotoUri == null) "Escolher foto" else "Trocar foto")
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = draftName,
                        onValueChange = { draftName = it },
                        label = { Text("Nome do jogador") },
                        singleLine = true
                    )
                    if (inputError != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(inputError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (onAddToLibrary(draftName, draftPhotoUri)) showAddDialog = false
                }) { Text("SALVAR") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("CANCELAR") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PlayersSetupScreen(
    players: List<String>,
    playerPhotos: Map<String, String>,
    libraryPlayers: List<SavedPlayerEntity>,
    inputError: String?,
    onAddPlayer: (String, String?, Boolean) -> Boolean,
    onAddFromLibrary: (SavedPlayerEntity) -> Unit,
    onAddAllFromLibrary: () -> Unit,
    onShufflePlayers: () -> Unit,
    onClearPlayers: () -> Unit,
    onUpdatePhoto: (String, String?) -> Unit,
    onMovePlayer: (Int, Int) -> Unit,
    onRemovePlayer: (String) -> Unit,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var draftName by remember { mutableStateOf("") }
    var draftPhotoUri by remember { mutableStateOf<String?>(null) }
    var saveToLibrary by remember { mutableStateOf(true) }
    var photoTargetPlayer by remember { mutableStateOf<String?>(null) }

    val availableFromLibrary = remember(libraryPlayers, players) {
        libraryPlayers.filter { saved -> players.none { it.equals(saved.name, ignoreCase = true) } }
    }

    val newPlayerPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) draftPhotoUri = uri.toString()
    }

    val existingPlayerPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        val target = photoTargetPlayer
        if (uri != null && target != null) {
            onUpdatePhoto(target, uri.toString())
        }
        photoTargetPlayer = null
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Jogadores (${players.size})", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                    }
                },
                actions = {
                    TextButton(onClick = {
                        draftName = ""
                        draftPhotoUri = null
                        saveToLibrary = true
                        showAddDialog = true
                    }) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Novo", color = GoldAccent, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ClipIndigoTop)
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.navigationBarsPadding()
            ) {
                Button(
                    enabled = players.size >= MatchSetupGenerator.MIN_PLAYERS,
                    onClick = onNextClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (players.size >= MatchSetupGenerator.MIN_PLAYERS) "PRÓXIMO"
                        else "ADICIONE PELO MENOS ${MatchSetupGenerator.MIN_PLAYERS} JOGADORES",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (availableFromLibrary.isNotEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ClipIndigoTop.copy(alpha = 0.75f)),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "DA BIBLIOTECA (${availableFromLibrary.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                TextButton(
                                    onClick = onAddAllFromLibrary,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "Adicionar todos (${availableFromLibrary.size})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = GoldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                availableFromLibrary.forEach { saved ->
                                    FilterChip(
                                        selected = false,
                                        onClick = { onAddFromLibrary(saved) },
                                        label = { Text("+ ${saved.name}", color = Color.White) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "NA RODA (${players.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold
                    )
                    if (players.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(
                                onClick = onShufflePlayers,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Sortear", style = MaterialTheme.typography.labelMedium, color = GoldAccent)
                            }
                            TextButton(
                                onClick = onClearPlayers,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("Limpar", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                            }
                        }
                    }
                }
                if (players.isNotEmpty()) {
                    Text(
                        text = "O 1º é o Mestre. Toque na foto para alterar ou nas setas para reordenar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            if (players.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ClipIndigoTop.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                    ) {
                        Text(
                            text = "Toque nos nomes da biblioteca acima ou em '+ Novo' no topo para montar a roda (mínimo 5).",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        )
                    }
                }
            } else {
                itemsIndexed(players, key = { _, name -> name }) { index, name ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ClipIndigoTop),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (index == 0) GoldAccent.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.08f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${index + 1}º",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (index == 0) GoldAccent else TextMuted,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(26.dp)
                            )
                            PlayerAvatar(
                                name = name,
                                index = index,
                                photoUri = playerPhotos[name],
                                size = 36.dp,
                                showNameLabel = false,
                                onClick = {
                                    photoTargetPlayer = name
                                    existingPlayerPhotoPicker.launch("image/*")
                                }
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp)
                            ) {
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (index == 0) {
                                    Text(
                                        text = "♛ Mestre da partida",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldAccent,
                                        maxLines = 1
                                    )
                                }
                            }
                            IconButton(
                                enabled = index > 0,
                                onClick = { onMovePlayer(index, -1) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Subir", tint = if (index > 0) Color.White else TextMuted.copy(alpha = 0.25f), modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                enabled = index < players.lastIndex,
                                onClick = { onMovePlayer(index, 1) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Descer", tint = if (index < players.lastIndex) Color.White else TextMuted.copy(alpha = 0.25f), modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = { onRemovePlayer(name) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Remover", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(17.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Novo Jogador") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    PlayerAvatar(
                        name = draftName.ifBlank { "?" },
                        index = players.size,
                        photoUri = draftPhotoUri,
                        size = 76.dp,
                        showNameLabel = false,
                        onClick = { newPlayerPhotoPicker.launch("image/*") }
                    )
                    TextButton(onClick = { newPlayerPhotoPicker.launch("image/*") }) {
                        Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (draftPhotoUri == null) "Escolher foto (opcional)" else "Trocar foto")
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = draftName,
                        onValueChange = { draftName = it },
                        label = { Text("Nome do jogador") },
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(checked = saveToLibrary, onCheckedChange = { saveToLibrary = it })
                        Text("Salvar na biblioteca", style = MaterialTheme.typography.bodySmall)
                    }
                    if (inputError != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(inputError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (onAddPlayer(draftName, draftPhotoUri, saveToLibrary)) showAddDialog = false
                }) {
                    Text("SALVAR")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("CANCELAR") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RolesSetupScreen(
    config: MatchConfig,
    onRandomModeChanged: (Boolean) -> Unit,
    onEnableAll: () -> Unit,
    onEnableEssentials: () -> Unit,
    onToggleRole: (String) -> Unit,
    onAdjustManual: (String, Int, Int?) -> Unit,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit
) {
    var inspectedRole by remember { mutableStateOf<RoleDefinition?>(null) }
    val manualTotal = config.manualRoleCounts.values.sum()
    val playerCount = config.playerNames.size

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Funções (${DraculaTheme.allRoles.size})", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ClipIndigoTop)
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.navigationBarsPadding()
            ) {
                Button(
                    enabled = config.randomRolesMode || manualTotal == playerCount,
                    onClick = onNextClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (config.randomRolesMode) "PRÓXIMO"
                        else "PRÓXIMO ($manualTotal/$playerCount)",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Modo com funções aleatórias", fontWeight = FontWeight.SemiBold)
                            Text(
                                text = if (config.randomRolesMode) "Ative as classes que podem entrar no sorteio"
                                else "Escolha a quantidade exata ($manualTotal/$playerCount)",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        Switch(checked = config.randomRolesMode, onCheckedChange = onRandomModeChanged)
                    }
                    if (config.randomRolesMode) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onEnableAll,
                                modifier = Modifier.weight(1f),
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f))
                            ) {
                                Text("Ativar Todas", style = MaterialTheme.typography.labelMedium, color = GoldAccent, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onEnableEssentials,
                                modifier = Modifier.weight(1f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                            ) {
                                Text("Só Essenciais", style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            Faction.entries.forEach { faction ->
                val roles = DraculaTheme.allRoles.filter { it.faction == faction }
                item {
                    Text(
                        text = faction.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    // Grade 3 colunas idêntica ao jogo base do clip
                    roles.chunked(3).forEach { rowRoles ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowRoles.forEach { role ->
                                ClipRoleGridCard(
                                    role = role,
                                    randomMode = config.randomRolesMode,
                                    enabled = role.id in config.enabledRoleIds,
                                    manualCount = config.manualRoleCounts[role.id] ?: 0,
                                    onCardClick = { inspectedRole = role },
                                    onToggle = { onToggleRole(role.id) },
                                    onMinus = { onAdjustManual(role.id, -1, role.maxPerMatch) },
                                    onPlus = { onAdjustManual(role.id, 1, role.maxPerMatch) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(3 - rowRoles.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
            item {
                Text(
                    text = "Classes Pós-Morte (Sorteio no Além)",
                    style = MaterialTheme.typography.titleSmall,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Sorteadas à noite para mortos quando há quem possa reviver na partida.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                DraculaTheme.postMortemRoles.chunked(3).forEach { rowRoles ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowRoles.forEach { role ->
                            ClipRoleGridCard(
                                role = role,
                                randomMode = true,
                                enabled = true,
                                manualCount = 0,
                                onCardClick = { inspectedRole = role },
                                onToggle = { inspectedRole = role },
                                onMinus = {},
                                onPlus = {},
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(3 - rowRoles.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    if (inspectedRole != null) {
        com.jogodeducao.app.ui.components.RoleDetailDialog(
            role = inspectedRole!!,
            onDismiss = { inspectedRole = null }
        )
    }
}

@Composable
private fun ClipRoleGridCard(
    role: RoleDefinition,
    randomMode: Boolean,
    enabled: Boolean,
    manualCount: Int,
    onCardClick: () -> Unit,
    onToggle: () -> Unit,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val active = if (randomMode) enabled else manualCount > 0
    Card(
        modifier = modifier.clickable(onClick = onCardClick),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = if (active) ClipIndigoLight else ClipIndigoTop),
        border = BorderStroke(1.dp, if (active) GoldAccent.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            com.jogodeducao.app.ui.components.GothicRoleIcon(
                roleId = role.id,
                tint = if (active) RoleVisuals.factionColor(role.faction) else TextMuted.copy(alpha = 0.45f),
                size = 38.dp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = role.name,
                style = MaterialTheme.typography.labelMedium,
                color = if (active) Color.White else TextMuted.copy(alpha = 0.65f),
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )
            Spacer(modifier = Modifier.height(4.dp))
            if (randomMode) {
                Switch(checked = enabled, onCheckedChange = { onToggle() })
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    TextButton(
                        onClick = onMinus,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.size(26.dp)
                    ) { Text("-", fontWeight = FontWeight.Bold, color = GoldAccent) }
                    Text(
                        text = manualCount.toString(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    TextButton(
                        onClick = onPlus,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.size(26.dp)
                    ) { Text("+", fontWeight = FontWeight.Bold, color = GoldAccent) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchSettingsScreen(
    config: MatchConfig,
    onRevealOnDeathChanged: (Boolean) -> Unit,
    onNoFirstNightDeathsChanged: (Boolean) -> Unit,
    onSoundEnabledChanged: (Boolean) -> Unit,
    onGhostVoteChanged: (Boolean) -> Unit,
    onAllowSkipVoteChanged: (Boolean) -> Unit,
    onHideVotesChanged: (Boolean) -> Unit,
    onDiscussionSecondsChanged: (Int) -> Unit,
    onBackClick: () -> Unit,
    onStartMatchClick: () -> String?
) {
    var startError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Configurações", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ClipIndigoTop)
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.navigationBarsPadding()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (startError != null) {
                        Text(
                            text = startError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    Button(
                        onClick = { startError = onStartMatchClick() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("INICIAR O JOGO", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("GERAL", style = MaterialTheme.typography.labelLarge, color = GoldAccent, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = ClipIndigoTop),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        SettingToggleRow("Revelar a função dos jogadores ao morrer", config.revealRoleOnDeath, onRevealOnDeathChanged)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color.White.copy(alpha = 0.10f))
                        SettingToggleRow("Sem mortes na primeira noite (todos jogam o 1º dia)", config.noFirstNightDeaths, onNoFirstNightDeathsChanged)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color.White.copy(alpha = 0.10f))
                        SettingToggleRow("Efeitos sonoros góticos", config.soundEnabled, onSoundEnabledChanged)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color.White.copy(alpha = 0.10f))
                        SettingToggleRow("Voto Fantasma (mortos guardam 1 voto final)", config.ghostVoteEnabled, onGhostVoteChanged)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color.White.copy(alpha = 0.10f))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Tempo de discussão", style = MaterialTheme.typography.bodyMedium, color = Color.White, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(60, 90, 120).forEach { sec ->
                                FilterChip(
                                    selected = config.discussionSeconds == sec,
                                    onClick = { onDiscussionSecondsChanged(sec) },
                                    label = { Text("${sec}s") }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text("VOTAÇÃO", style = MaterialTheme.typography.labelLarge, color = GoldAccent, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = ClipIndigoTop),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        SettingToggleRow("Jogadores podem pular seus votos", config.allowSkipVote, onAllowSkipVoteChanged)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color.White.copy(alpha = 0.10f))
                        SettingToggleRow("Esconder número de votos", config.hideVoteCounts, onHideVotesChanged)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = CardTextDark, modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoreboardScreen(
    history: List<com.jogodeducao.app.data.local.MatchHistoryEntity>,
    onClearHistory: () -> Unit,
    onBackClick: () -> Unit
) {
    var showClearConfirm by remember { mutableStateOf(false) }
    val factionCounts = remember(history) {
        history.groupingBy { it.winnerFaction }.eachCount()
    }
    val playerWinRanking = remember(history) {
        history.flatMap { entry ->
            entry.winnerNamesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        }.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }
    }
    val dateFormatter = remember {
        java.text.SimpleDateFormat("dd/MM HH:mm", java.util.Locale.getDefault())
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MidnightTopBar),
                title = { Text("Placar do Grupo", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    if (history.isNotEmpty()) {
                        IconButton(onClick = { showClearConfirm = true }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Limpar histórico", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Nenhuma partida registrada ainda",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Ao terminar uma partida, o vencedor e os participantes entram automaticamente aqui no placar local.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("VITÓRIAS POR FACÇÃO", style = MaterialTheme.typography.labelLarge, color = GoldAccent, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Vila", "Vampiros", "Assassinos", "Especiais").forEach { factionName ->
                            val count = factionCounts[factionName] ?: 0
                            Card(
                                modifier = Modifier.weight(1f),
                                colors = CardDefaults.cardColors(containerColor = ClipIndigoTop),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "$count",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = GoldAccent,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = factionName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                if (playerWinRanking.isNotEmpty()) {
                    item {
                        Text("RANKING DE VITÓRIAS", style = MaterialTheme.typography.labelLarge, color = GoldAccent, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Card(
                            colors = CardDefaults.cardColors(containerColor = ClipIndigoTop),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                playerWinRanking.take(10).forEachIndexed { idx, (name, wins) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${idx + 1}. $name",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (idx == 0) GoldAccent else Color.White,
                                            fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.Medium
                                        )
                                        Text(
                                            text = if (wins == 1) "1 vitória" else "$wins vitórias",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = GoldAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Text("ÚLTIMAS PARTIDAS (${history.size})", style = MaterialTheme.typography.labelLarge, color = GoldAccent, fontWeight = FontWeight.Bold)
                }

                items(history, key = { it.id }) { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ClipIndigoLight),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Vitória: ${item.winnerFaction}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = GoldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${dateFormatter.format(java.util.Date(item.playedAtMillis))} · ${item.rounds}R · ${item.playerCount}J",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                            if (item.winReason.isNotBlank()) {
                                Text(
                                    text = item.winReason,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White
                                )
                            }
                            if (item.winnerNamesCsv.isNotBlank()) {
                                Text(
                                    text = "Vencedores: ${item.winnerNamesCsv.split(",").joinToString(", ")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFCBD5E1)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Limpar Placar?", fontWeight = FontWeight.Bold) },
            text = { Text("Isso apagará o histórico local de partidas. Os jogadores da Biblioteca serão mantidos.") },
            confirmButton = {
                Button(onClick = {
                    showClearConfirm = false
                    onClearHistory()
                }) { Text("LIMPAR") }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("Cancelar") }
            }
        )
    }
}
