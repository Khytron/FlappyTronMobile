package com.khytron.flappytron.ui

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.khytron.flappytron.R
import com.khytron.flappytron.data.AppUpdateInfo
import com.khytron.flappytron.data.AppUpdateManager
import com.khytron.flappytron.data.BirdSkinCatalog
import com.khytron.flappytron.data.BirdSkinSpec
import com.khytron.flappytron.data.FlashcardRepository
import com.khytron.flappytron.data.InstallLaunchResult
import com.khytron.flappytron.data.LeaderboardEntry
import com.khytron.flappytron.data.LeaderboardFetchResult
import com.khytron.flappytron.data.LeaderboardRepository
import com.khytron.flappytron.game.FlappyGameEngine
import com.khytron.flappytron.game.GameModifier
import com.khytron.flappytron.game.GamePhase
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

// Cohesive static arcade accent colors (surface/text colors live in UiTheme.kt)
private val FlappySkyColor = Color(0xFF4EC0CA)
private val FlappySandColor = Color(0xFFDED895)
internal val ArcadeGold = Color(0xFFFFD447)
private val ArcadeSilver = Color(0xFFB8C2CC)
private val ArcadeBronze = Color(0xFFCD8545)
internal val ArcadeAmber = Color(0xFFE59226)
internal val ArcadeCoral = Color(0xFFE0533C)
internal val ArcadeGreen = Color(0xFF1F9D38)
internal val ArcadePurple = Color(0xFF7B4AC7)

internal class UiSpriteAtlas(
    val answerBox: ImageBitmap,
)

@Composable
private fun rememberUiSpriteAtlas(): UiSpriteAtlas {
    val context = LocalContext.current
    return remember(context) {
        val opts = BitmapFactory.Options().apply { inScaled = false }
        UiSpriteAtlas(
            answerBox = BitmapFactory.decodeResource(context.resources, R.drawable.answer_box, opts).asImageBitmap(),
        )
    }
}

@Composable
fun FlappyTronScreen(
    engine: FlappyGameEngine,
    musicVolumeStateIndex: Int,
    sfxVolumeStateIndex: Int,
    currentPlayerId: String = "",
    savedPlayerName: String = "",
    hardModeEnabled: Boolean = false,
    lastUploadedNormalLbScore: Int = 0,
    lastUploadedHardLbScore: Int = 0,
    eligibleNormalHighScore: Int = 0,
    eligibleHardHighScore: Int = 0,
    leaderboardRepository: LeaderboardRepository? = null,
    flashcardRepository: FlashcardRepository? = null,
    appUpdateManager: AppUpdateManager? = null,
    selectedBirdSkinId: String = BirdSkinCatalog.DEFAULT_SKIN_ID,
    hatchedSkinIds: Set<String> = setOf(BirdSkinCatalog.DEFAULT_SKIN_ID),
    devUnlockAll: Boolean = false,
    uiTheme: AppUiTheme = AppUiTheme.CLASSIC,
    graphicsQuality: GraphicsQuality = GraphicsQuality.MEDIUM,
    mirrorModeEnabled: Boolean = false,
    onSelectUiTheme: (AppUiTheme) -> Unit = {},
    onSelectGraphicsQuality: (GraphicsQuality) -> Unit = {},
    onToggleMirrorMode: () -> Unit = {},
    onSelectBirdSkin: (String) -> Unit = {},
    onMarkSkinHatched: (String) -> Unit = {},
    onEggCrackSound: (Float) -> Unit = {},
    onEggHatchSound: () -> Unit = {},
    onToggleHardMode: () -> Unit = {},
    onUploadedScoreUpdated: (Boolean, Int) -> Unit = { _, _ -> },
    onActiveDeckChanged: () -> Unit = {},
    onCycleMusicVolume: () -> Unit,
    onCycleSfxVolume: () -> Unit,
    onExitApp: () -> Unit,
    onPhaseChanged: (GamePhase) -> Unit = {},
) {
    val sprites = rememberUiSpriteAtlas()
    val pixelFont = remember { FontFamily(Font(R.font.bit5x3)) }
    val coroutineScope = rememberCoroutineScope()

    var observedPhase by remember { mutableStateOf(engine.phase) }
    var observedScore by remember { mutableIntStateOf(engine.score) }
    var observedHighScore by remember { mutableIntStateOf(engine.highScore) }
    var observedNormalHighScore by remember { mutableIntStateOf(engine.normalHighScore) }
    var observedHardHighScore by remember { mutableIntStateOf(engine.hardHighScore) }
    var observedCountdown by remember { mutableIntStateOf(engine.countdownDigit) }
    var observedSpeedMultiplier by remember { mutableFloatStateOf(engine.speedMultiplier) }
    var observedModifier by remember { mutableStateOf(engine.activeModifier) }
    var observedPendingModifier by remember { mutableStateOf(engine.pendingModifier) }
    var observedWarningActive by remember { mutableStateOf(engine.isWarningActive) }
    var observedBannerText by remember { mutableStateOf(engine.statusBannerText) }
    var observedHintsRemaining by remember { mutableIntStateOf(engine.hintsRemaining) }
    var observedHintUnlocked by remember { mutableStateOf(engine.isCurrentQuestionHintUnlocked) }
    var showHintDialog by remember { mutableStateOf(false) }
    var quizInputText by remember { mutableStateOf("") }

    // Global Leaderboard, Flashcards, Hard Mode lock & PB Upload modal states
    var showLeaderboardDialog by remember { mutableStateOf(false) }
    var showFlashcardsDialog by remember { mutableStateOf(false) }
    var showSkinsDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showDevDebugDialog by remember { mutableStateOf(false) }
    var observedDevSpeedLocked by remember { mutableStateOf(engine.devSpeedLocked) }
    var observedDevModifierLocked by remember { mutableStateOf(engine.devModifierLocked) }
    var observedBiomeIndex by remember { mutableIntStateOf(engine.currentBiomeIndex) }
    var hatchingEggQueue by remember { mutableStateOf<List<BirdSkinSpec>>(emptyList()) }
    var showHardModeLockedDialog by remember { mutableStateOf(false) }
    var availableUpdate by remember { mutableStateOf<AppUpdateInfo?>(null) }
    var updateDismissed by remember { mutableStateOf(false) }
    var updateDialogPhase by remember { mutableStateOf<UpdateDialogPhase>(UpdateDialogPhase.Available) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val isHardModeUnlocked = devUnlockAll || observedNormalHighScore >= FlappyGameEngine.HARD_MODE_UNLOCK_PB
    var activeDeckTitle by remember { mutableStateOf(flashcardRepository?.getActiveDeck()?.title ?: "") }
    var activeDeckIsCustom by remember { mutableStateOf(flashcardRepository?.getActiveDeck()?.isDefault == false) }
    var showUploadDialog by remember { mutableStateOf(false) }
    var uploadTargetScore by remember { mutableIntStateOf(0) }
    var uploadTargetHardMode by remember { mutableStateOf(false) }
    var uploadFromGameOver by remember { mutableStateOf(true) }
    var wasHatchingEgg by remember { mutableStateOf(false) }
    var gameOverNavReady by remember { mutableStateOf(true) }
    var hasUploadedCurrentPb by remember { mutableStateOf(false) }
    var leaderboardTabHard by remember { mutableStateOf(hardModeEnabled) }
    var leaderboardLoading by remember { mutableStateOf(false) }
    var leaderboardData by remember { mutableStateOf<LeaderboardFetchResult?>(null) }
    var uploadPlayerName by remember { mutableStateOf(LeaderboardRepository.sanitizePlayerName(savedPlayerName)) }
    var uploadSubmitting by remember { mutableStateOf(false) }
    var uploadError by remember { mutableStateOf<String?>(null) }

    fun refreshLeaderboard(forHardMode: Boolean = leaderboardTabHard) {
        val repo = leaderboardRepository ?: return
        leaderboardLoading = true
        coroutineScope.launch {
            val fetched = repo.fetchTopScores(isHardMode = forHardMode)
            leaderboardData = fetched
            val myEntry = fetched.entries.firstOrNull { it.playerId == currentPlayerId }
            if (myEntry != null) {
                onUploadedScoreUpdated(forHardMode, myEntry.score)
            } else if (fetched.isGlobalCloud && fetched.entries.size < 50) {
                onUploadedScoreUpdated(forHardMode, 0)
            }
            leaderboardLoading = false
        }
    }

    fun syncObservedState() {
        if (observedPhase != engine.phase) {
            observedPhase = engine.phase
            if (engine.phase == GamePhase.QUIZ) {
                quizInputText = ""
                showHintDialog = false
            } else {
                showHintDialog = false
            }
            if (engine.phase == GamePhase.PLAYING) {
                hasUploadedCurrentPb = false
            }
            if (engine.phase == GamePhase.GAME_OVER && !devUnlockAll) {
                val newEggs = BirdSkinCatalog.pendingEggsToHatch(
                    normalPb = engine.normalHighScore,
                    hardPb = engine.hardHighScore,
                    hatchedSkinIds = hatchedSkinIds,
                )
                if (newEggs.isNotEmpty() && hatchingEggQueue.isEmpty()) {
                    hatchingEggQueue = newEggs
                }
            }
            onPhaseChanged(engine.phase)
        }
        if (observedScore != engine.score) observedScore = engine.score
        if (observedHighScore != engine.highScore) observedHighScore = engine.highScore
        if (observedNormalHighScore != engine.normalHighScore) {
            observedNormalHighScore = engine.normalHighScore
        }
        if (observedHardHighScore != engine.hardHighScore) {
            observedHardHighScore = engine.hardHighScore
        }
        if (observedCountdown != engine.countdownDigit) observedCountdown = engine.countdownDigit
        if (abs(observedSpeedMultiplier - engine.speedMultiplier) > 0.01f) {
            observedSpeedMultiplier = engine.speedMultiplier
        }
        if (observedModifier != engine.activeModifier) observedModifier = engine.activeModifier
        if (observedPendingModifier != engine.pendingModifier) {
            observedPendingModifier = engine.pendingModifier
        }
        if (observedWarningActive != engine.isWarningActive) {
            observedWarningActive = engine.isWarningActive
        }
        if (observedBannerText != engine.statusBannerText) {
            observedBannerText = engine.statusBannerText
        }
        if (observedHintsRemaining != engine.hintsRemaining) {
            observedHintsRemaining = engine.hintsRemaining
        }
        if (observedHintUnlocked != engine.isCurrentQuestionHintUnlocked) {
            observedHintUnlocked = engine.isCurrentQuestionHintUnlocked
        }
        if (observedDevSpeedLocked != engine.devSpeedLocked) {
            observedDevSpeedLocked = engine.devSpeedLocked
        }
        if (observedDevModifierLocked != engine.devModifierLocked) {
            observedDevModifierLocked = engine.devModifierLocked
        }
        if (observedBiomeIndex != engine.currentBiomeIndex) {
            observedBiomeIndex = engine.currentBiomeIndex
        }
        if (engine.phase != GamePhase.PAUSED && engine.phase != GamePhase.PLAYING) {
            showDevDebugDialog = false
        }
    }

    LaunchedEffect(hardModeEnabled) {
        syncObservedState()
    }

    // Silently recover existing cloud scores & reserved username on launch (release builds only)
    LaunchedEffect(leaderboardRepository, devUnlockAll) {
        if (devUnlockAll) return@LaunchedEffect
        val synced = leaderboardRepository?.syncCurrentPlayerFromCloud() ?: return@LaunchedEffect
        onUploadedScoreUpdated(false, synced.normalScore)
        onUploadedScoreUpdated(true, synced.hardScore)
        if (uploadPlayerName.isBlank() && !synced.playerName.isNullOrBlank()) {
            uploadPlayerName = LeaderboardRepository.sanitizePlayerName(synced.playerName)
        }
    }

    // Silently check GitHub Releases for a newer version on app launch
    LaunchedEffect(appUpdateManager) {
        val found = appUpdateManager?.checkForUpdate() ?: return@LaunchedEffect
        availableUpdate = found
        updateDismissed = false
        updateDialogPhase = UpdateDialogPhase.Available
    }

    // Automatically launch the installer when returning from Android's "Install unknown apps" screen
    DisposableEffect(lifecycleOwner, updateDialogPhase, appUpdateManager) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val manager = appUpdateManager
                val phase = updateDialogPhase
                if (manager != null &&
                    phase is UpdateDialogPhase.NeedsPermission &&
                    manager.canInstallPackages()
                ) {
                    updateDialogPhase = UpdateDialogPhase.ReadyToInstall(phase.apkFile)
                    manager.launchApkInstall(phase.apkFile)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val pendingEggsCount = if (devUnlockAll) {
        0
    } else {
        BirdSkinCatalog.pendingEggsToHatch(
            normalPb = observedNormalHighScore,
            hardPb = observedHardHighScore,
            hatchedSkinIds = hatchedSkinIds,
        ).size
    }
    val activeHatchingEgg = hatchingEggQueue.firstOrNull()

    // Guard GameOverOverlay MENU/EXIT taps immediately after closing an Egg Hatch reveal!
    LaunchedEffect(activeHatchingEgg, observedPhase) {
        if (activeHatchingEgg != null) {
            wasHatchingEgg = true
            gameOverNavReady = false
        } else if (wasHatchingEgg) {
            kotlinx.coroutines.delay(650L)
            gameOverNavReady = true
            wasHatchingEgg = false
        } else {
            gameOverNavReady = true
        }
    }
    val safeTopInsets = WindowInsets.statusBars.union(WindowInsets.displayCutout)
    val showUpdateDialog = availableUpdate != null &&
        !updateDismissed &&
        observedPhase == GamePhase.MENU &&
        !showLeaderboardDialog &&
        !showFlashcardsDialog &&
        !showSkinsDialog &&
        !showSettingsDialog &&
        !showDevDebugDialog &&
        activeHatchingEgg == null &&
        !showUploadDialog &&
        !showHardModeLockedDialog
    val anyModalOpen = showLeaderboardDialog ||
        showUploadDialog ||
        showFlashcardsDialog ||
        showSkinsDialog ||
        showSettingsDialog ||
        showDevDebugDialog ||
        activeHatchingEgg != null ||
        showHardModeLockedDialog ||
        showUpdateDialog
    val activeModeUploadedScore = if (hardModeEnabled) lastUploadedHardLbScore else lastUploadedNormalLbScore

    // Cleanly dismiss topmost open modal on Android Back press instead of closing the app
    BackHandler(enabled = anyModalOpen || showHintDialog) {
        when {
            activeHatchingEgg != null -> Unit // Finish hatching the milestone egg first
            showDevDebugDialog -> {
                showDevDebugDialog = false
                engine.resumeGame()
                syncObservedState()
            }
            showHintDialog -> showHintDialog = false
            showUploadDialog && !uploadSubmitting -> showUploadDialog = false
            showHardModeLockedDialog -> showHardModeLockedDialog = false
            showSkinsDialog -> showSkinsDialog = false
            showSettingsDialog -> showSettingsDialog = false
            showFlashcardsDialog -> showFlashcardsDialog = false
            showLeaderboardDialog -> showLeaderboardDialog = false
            showUpdateDialog && updateDialogPhase !is UpdateDialogPhase.Downloading -> updateDismissed = true
        }
    }

    CompositionLocalProvider(LocalUiThemePalette provides uiTheme.palette) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FlappySkyColor),
        ) {
            // Native hardware-accelerated Choreographer game view (ZERO Compose per-frame work!)
            AndroidView(
                factory = { ctx ->
                    FlappyGameView(
                        context = ctx,
                        engine = engine,
                        onHudStateDirty = { syncObservedState() },
                    )
                },
                update = { view ->
                    view.inputBlockedByModal = anyModalOpen
                    view.setBirdSkin(selectedBirdSkinId)
                    view.setGraphicsQuality(graphicsQuality)
                    view.setMirrorMode(mirrorModeEnabled)
                },
                modifier = Modifier.fillMaxSize(),
            )

        // Start Menu visual overlay (below TopHudOverlay so top buttons always win taps)
        if (observedPhase == GamePhase.MENU) {
            StartMenuOverlay(
                pixelFont = pixelFont,
                activeDeckTitle = activeDeckTitle,
                activeDeckIsCustom = activeDeckIsCustom,
                pendingEggCount = pendingEggsCount,
                onLeaderboardClick = {
                    leaderboardTabHard = hardModeEnabled
                    showLeaderboardDialog = true
                    refreshLeaderboard(hardModeEnabled)
                },
                onFlashcardsClick = {
                    if (flashcardRepository != null) {
                        showFlashcardsDialog = true
                    }
                },
                onSkinsClick = {
                    showSkinsDialog = true
                },
                onSettingsClick = {
                    showSettingsDialog = true
                },
            )
        }

        // Only compose flashing warning animation while a warning is actually active (avoids idle 60fps recomposition!)
        if (observedPhase == GamePhase.PLAYING && observedWarningActive) {
            CenterWarningAlert(
                upcomingModifier = observedPendingModifier,
                pixelFont = pixelFont,
            )
        }

        // Quick, non-intrusive center-screen effect/speed pop-up (never blocks touch!)
        CenterEffectPopup(
            visible = observedPhase == GamePhase.PLAYING && !observedWarningActive && observedBannerText != null,
            bannerText = observedBannerText.orEmpty(),
            pixelFont = pixelFont,
        )

        // Top HUD bar
        TopHudOverlay(
            phase = observedPhase,
            score = observedScore,
            highScore = observedHighScore,
            speedMultiplier = observedSpeedMultiplier,
            maxSpeedMultiplier = engine.currentMaxSpeedMultiplier,
            hardModeEnabled = hardModeEnabled && isHardModeUnlocked,
            isHardModeUnlocked = isHardModeUnlocked,
            mirrorModeEnabled = mirrorModeEnabled,
            activeModifier = observedModifier,
            musicVolumeStateIndex = musicVolumeStateIndex,
            sfxVolumeStateIndex = sfxVolumeStateIndex,
            pixelFont = pixelFont,
            onExitClick = onExitApp,
            onSettingsClick = {
                showSettingsDialog = true
            },
            onToggleHardMode = {
                if (isHardModeUnlocked) {
                    onToggleHardMode()
                } else {
                    showHardModeLockedDialog = true
                }
            },
            onLeaderboardClick = {
                leaderboardTabHard = hardModeEnabled
                showLeaderboardDialog = true
                refreshLeaderboard(hardModeEnabled)
            },
            onFlashcardsClick = {
                if (flashcardRepository != null) {
                    showFlashcardsDialog = true
                }
            },
            pendingEggCount = pendingEggsCount,
            onSkinsClick = {
                showSkinsDialog = true
            },
            onPauseClick = {
                engine.pauseGame()
                syncObservedState()
            },
            onResumeClick = {
                engine.resumeGame()
                syncObservedState()
            },
            onMusicVolumeClick = onCycleMusicVolume,
            onSfxVolumeClick = onCycleSfxVolume,
            showDevDebugButton = devUnlockAll,
            onDevDebugClick = {
                if (devUnlockAll) {
                    engine.pauseGame()
                    syncObservedState()
                    showDevDebugDialog = true
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(safeTopInsets)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        )

        // Phase overlays
        when (observedPhase) {
            GamePhase.PAUSED -> {
                if (!showDevDebugDialog) {
                    PausedOverlay(
                        score = observedScore,
                        highScore = observedHighScore,
                        pixelFont = pixelFont,
                        onResumeClick = {
                            engine.resumeGame()
                            syncObservedState()
                        },
                    )
                }
            }

            GamePhase.QUIZ -> {
                val question = engine.currentQuestion
                if (question != null) {
                    QuizOverlay(
                        questionText = question.prompt,
                        answerText = quizInputText,
                        hasHint = question.hint.isNotBlank(),
                        hintsRemaining = observedHintsRemaining,
                        isHintUnlocked = observedHintUnlocked,
                        onAnswerChange = { quizInputText = it },
                        onHintClick = {
                            if (engine.useOrOpenHint()) {
                                syncObservedState()
                                showHintDialog = true
                            }
                        },
                        onSubmit = {
                            showHintDialog = false
                            engine.submitQuizAnswer(quizInputText)
                            syncObservedState()
                        },
                        sprites = sprites,
                        pixelFont = pixelFont,
                    )

                    if (showHintDialog) {
                        HintPopupOverlay(
                            hintText = question.hint,
                            hintsRemaining = observedHintsRemaining,
                            pixelFont = pixelFont,
                            onDismiss = { showHintDialog = false },
                        )
                    }
                }
            }

            GamePhase.COUNTDOWN -> {
                CountdownOverlay(
                    digit = observedCountdown,
                    pixelFont = pixelFont,
                )
            }

            GamePhase.GAME_OVER -> {
                if (activeHatchingEgg == null) {
                    GameOverOverlay(
                        score = observedScore,
                        highScore = observedHighScore,
                        lastUploadedLeaderboardScore = activeModeUploadedScore,
                        isNewHighScore = engine.isNewHighScore,
                        isUsingDefaultDeck = engine.isUsingDefaultDeck,
                        usedCheatThisRun = engine.usedCheatThisRun,
                        hasUploadedPb = hasUploadedCurrentPb,
                        revealedAnswer = engine.lastRevealedAnswer,
                        pixelFont = pixelFont,
                        onUploadPbClick = {
                            uploadError = null
                            uploadTargetScore = observedScore
                            uploadTargetHardMode = hardModeEnabled
                            uploadFromGameOver = true
                            showUploadDialog = true
                        },
                        onLeaderboardClick = {
                            leaderboardTabHard = hardModeEnabled
                            showLeaderboardDialog = true
                            refreshLeaderboard(hardModeEnabled)
                        },
                        onMainMenuClick = {
                            if (gameOverNavReady) {
                                engine.returnToMenu()
                                syncObservedState()
                            }
                        },
                        onExitClick = {
                            if (gameOverNavReady) {
                                onExitApp()
                            }
                        },
                    )
                }
            }

            GamePhase.MENU,
            GamePhase.PLAYING -> Unit
        }

        // Upload Score modal (supports realtime Game Over run OR unsubmitted clean PB from Leaderboard!)
        if (showUploadDialog) {
            UploadScoreOverlay(
                score = uploadTargetScore,
                isHardMode = uploadTargetHardMode,
                playerName = uploadPlayerName,
                isSubmitting = uploadSubmitting,
                errorMessage = uploadError,
                sprites = sprites,
                pixelFont = pixelFont,
                onNameChange = { raw ->
                    uploadPlayerName = LeaderboardRepository.sanitizePlayerName(raw)
                    uploadError = null
                },
                onSubmit = {
                    val repo = leaderboardRepository
                    if (uploadFromGameOver && !engine.isUsingDefaultDeck) {
                        uploadError = "Switch to Default deck to upload score."
                    } else if (uploadFromGameOver && engine.usedCheatThisRun) {
                        uploadError = "Cheated runs cannot be uploaded."
                    } else if (repo == null) {
                        uploadError = "Leaderboard unavailable."
                    } else if (!LeaderboardRepository.isValidPlayerName(uploadPlayerName)) {
                        uploadError = "Use 1–15 letters or numbers only."
                    } else {
                        uploadSubmitting = true
                        uploadError = null
                        val uploadScore = uploadTargetScore
                        val uploadIsHard = uploadTargetHardMode
                        coroutineScope.launch {
                            val result = repo.uploadPersonalBest(
                                rawName = uploadPlayerName,
                                score = uploadScore,
                                isHardMode = uploadIsHard,
                            )
                            uploadSubmitting = false
                            result.onSuccess { fetched ->
                                if (uploadFromGameOver) {
                                    hasUploadedCurrentPb = true
                                }
                                onUploadedScoreUpdated(uploadIsHard, uploadScore)
                                leaderboardTabHard = uploadIsHard
                                leaderboardData = fetched
                                showUploadDialog = false
                                showLeaderboardDialog = true
                            }.onFailure { err ->
                                uploadError = err.message ?: "Upload failed."
                            }
                        }
                    }
                },
                onDismiss = {
                    if (!uploadSubmitting) {
                        showUploadDialog = false
                    }
                },
            )
        }

        // Global Leaderboard modal (separate NORMAL and HARD tabs)
        if (showLeaderboardDialog) {
            val tabEligiblePb = if (leaderboardTabHard) eligibleHardHighScore else eligibleNormalHighScore
            val tabUploadedScore = if (leaderboardTabHard) lastUploadedHardLbScore else lastUploadedNormalLbScore
            val unsubmittedEligiblePb = if (tabEligiblePb > 0 && tabEligiblePb > tabUploadedScore) tabEligiblePb else 0
            LeaderboardOverlay(
                fetchResult = leaderboardData,
                isLoading = leaderboardLoading,
                isHardTab = leaderboardTabHard,
                currentPlayerId = currentPlayerId,
                unsubmittedEligiblePb = unsubmittedEligiblePb,
                pixelFont = pixelFont,
                onUploadEligiblePbClick = {
                    if (unsubmittedEligiblePb > 0) {
                        uploadError = null
                        uploadTargetScore = unsubmittedEligiblePb
                        uploadTargetHardMode = leaderboardTabHard
                        uploadFromGameOver = false
                        showLeaderboardDialog = false
                        showUploadDialog = true
                    }
                },
                onSelectTab = { hard ->
                    if (leaderboardTabHard != hard) {
                        leaderboardTabHard = hard
                        leaderboardData = null
                        refreshLeaderboard(hard)
                    }
                },
                onRefresh = { refreshLeaderboard(leaderboardTabHard) },
                onClose = { showLeaderboardDialog = false },
            )
        }

        // Flashcards modal
        if (showFlashcardsDialog && flashcardRepository != null) {
            FlashcardsOverlay(
                repository = flashcardRepository,
                pixelFont = pixelFont,
                onDeckActivatedOrEdited = {
                    val active = flashcardRepository.getActiveDeck()
                    activeDeckTitle = active.title
                    activeDeckIsCustom = !active.isDefault
                    onActiveDeckChanged()
                },
                onClose = { showFlashcardsDialog = false },
            )
        }

        // Hard Mode locked notice modal
        if (showHardModeLockedDialog) {
            HardModeLockedOverlay(
                currentHighScore = observedNormalHighScore,
                pixelFont = pixelFont,
                onDismiss = { showHardModeLockedDialog = false },
            )
        }

        // Settings modal (UI Theme, Graphics Quality & Mirror Mode)
        if (showSettingsDialog) {
            SettingsOverlay(
                uiTheme = uiTheme,
                graphicsQuality = graphicsQuality,
                mirrorModeEnabled = mirrorModeEnabled,
                pixelFont = pixelFont,
                onSelectTheme = onSelectUiTheme,
                onSelectGraphicsQuality = onSelectGraphicsQuality,
                onToggleMirrorMode = onToggleMirrorMode,
                onClose = { showSettingsDialog = false },
            )
        }

        // Dev-only in-game Debug Menu (strictly gated behind debug builds)
        if (devUnlockAll && showDevDebugDialog) {
            DevDebugOverlay(
                speedMultiplier = observedSpeedMultiplier,
                isSpeedLocked = observedDevSpeedLocked,
                activeModifier = observedModifier,
                isModifierLocked = observedDevModifierLocked,
                currentBiomeIndex = observedBiomeIndex,
                pixelFont = pixelFont,
                onSetSpeed = { speed ->
                    engine.devSetSpeed(speed, lock = true)
                    syncObservedState()
                },
                onToggleSpeedLock = {
                    engine.devSetSpeedLocked(!engine.devSpeedLocked)
                    syncObservedState()
                },
                onSelectModifier = { mod ->
                    engine.devSetModifier(mod, lock = true)
                    syncObservedState()
                },
                onToggleModifierLock = {
                    engine.devSetModifierLocked(!engine.devModifierLocked)
                    syncObservedState()
                },
                onJumpBiome = { delta ->
                    engine.devJumpBiome(delta)
                    syncObservedState()
                },
                onResetNormal = {
                    engine.devSetSpeed(engine.currentStartSpeedMultiplier, lock = false)
                    engine.devSetModifier(GameModifier.NONE, lock = false)
                    syncObservedState()
                },
                onResumeGame = {
                    showDevDebugDialog = false
                    engine.resumeGame()
                    syncObservedState()
                },
            )
        }

        // Bird Skins Wardrobe modal
        if (showSkinsDialog) {
            BirdSkinsOverlay(
                normalPb = observedNormalHighScore,
                hardPb = observedHardHighScore,
                initialHardTab = hardModeEnabled,
                selectedSkinId = selectedBirdSkinId,
                hatchedSkinIds = hatchedSkinIds,
                devUnlockAll = devUnlockAll,
                pixelFont = pixelFont,
                onSelectSkin = { spec ->
                    onSelectBirdSkin(spec.id)
                },
                onHatchEgg = { spec ->
                    showSkinsDialog = false
                    hatchingEggQueue = listOf(spec)
                },
                onClose = { showSkinsDialog = false },
            )
        }

        // Interactive Clash-of-Clans-style Egg Hatch modal (highest z-order!)
        if (activeHatchingEgg != null) {
            EggHatchOverlay(
                skin = activeHatchingEgg,
                remainingCount = hatchingEggQueue.size,
                pixelFont = pixelFont,
                onCrackSound = onEggCrackSound,
                onHatchSound = onEggHatchSound,
                onEquipAndContinue = {
                    onMarkSkinHatched(activeHatchingEgg.id)
                    onSelectBirdSkin(activeHatchingEgg.id)
                    hatchingEggQueue = hatchingEggQueue.drop(1)
                },
                onKeepCurrentAndContinue = {
                    onMarkSkinHatched(activeHatchingEgg.id)
                    hatchingEggQueue = hatchingEggQueue.drop(1)
                },
            )
        }

        // In-app GitHub Releases update popup (only shown on Menu when idle)
        val pendingUpdate = availableUpdate
        val updater = appUpdateManager
        if (showUpdateDialog && pendingUpdate != null && updater != null) {
            UpdateAvailableOverlay(
                currentVersion = updater.currentVersion,
                updateInfo = pendingUpdate,
                dialogPhase = updateDialogPhase,
                pixelFont = pixelFont,
                onUpdateNow = {
                    updateDialogPhase = UpdateDialogPhase.Downloading(0f, 0L, pendingUpdate.apkSizeBytes)
                    coroutineScope.launch {
                        val result = updater.downloadApk(pendingUpdate) { progress, downloaded, total ->
                            coroutineScope.launch {
                                if (updateDialogPhase is UpdateDialogPhase.Downloading) {
                                    updateDialogPhase = UpdateDialogPhase.Downloading(progress, downloaded, total)
                                }
                            }
                        }
                        result.onSuccess { apkFile ->
                            when (updater.launchApkInstall(apkFile)) {
                                InstallLaunchResult.LAUNCHED -> {
                                    updateDialogPhase = UpdateDialogPhase.ReadyToInstall(apkFile)
                                }

                                InstallLaunchResult.NEEDS_UNKNOWN_SOURCES_PERMISSION -> {
                                    updateDialogPhase = UpdateDialogPhase.NeedsPermission(apkFile)
                                }

                                InstallLaunchResult.FAILED -> {
                                    updateDialogPhase = UpdateDialogPhase.Error(
                                        "Could not open Android installer. Try Browser."
                                    )
                                }
                            }
                        }.onFailure { err ->
                            updateDialogPhase = UpdateDialogPhase.Error(
                                err.message ?: "Download failed."
                            )
                        }
                    }
                },
                onOpenSettings = {
                    val opened = updater.openUnknownSourcesSettings()
                    if (!opened) {
                        updateDialogPhase = UpdateDialogPhase.Error(
                            "Open Settings -> Install unknown apps for FlappyTron."
                        )
                    }
                },
                onInstallDownloaded = { apkFile ->
                    when (updater.launchApkInstall(apkFile)) {
                        InstallLaunchResult.LAUNCHED -> Unit
                        InstallLaunchResult.NEEDS_UNKNOWN_SOURCES_PERMISSION -> {
                            updateDialogPhase = UpdateDialogPhase.NeedsPermission(apkFile)
                        }

                        InstallLaunchResult.FAILED -> {
                            updateDialogPhase = UpdateDialogPhase.Error(
                                "Could not open Android installer. Try Browser."
                            )
                        }
                    }
                },
                onOpenBrowser = {
                    updater.openReleasePageInBrowser(pendingUpdate.releasePageUrl)
                },
                onDismiss = {
                    if (updateDialogPhase !is UpdateDialogPhase.Downloading) {
                        updateDismissed = true
                    }
                },
            )
        }
        }
    }
}

@Composable
private fun CenterWarningAlert(
    upcomingModifier: GameModifier,
    pixelFont: FontFamily,
) {
    val flashTransition = rememberInfiniteTransition(label = "warningFlash")
    val flashAlpha by flashTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 140),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "warningFlashAlpha",
    )

    // Non-clickable center warning triangle flashing ~1s before the effect activates
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 140.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.alpha(flashAlpha),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val warnBorder = OnBrightBadgeText
            Canvas(modifier = Modifier.size(64.dp)) {
                val w = size.width
                val h = size.height
                val triangle = Path().apply {
                    moveTo(w * 0.5f, h * 0.08f)
                    lineTo(w * 0.94f, h * 0.88f)
                    lineTo(w * 0.06f, h * 0.88f)
                    close()
                }
                drawPath(path = triangle, color = ArcadeGold)
                drawPath(
                    path = triangle,
                    color = warnBorder,
                    style = Stroke(width = w * 0.08f, join = StrokeJoin.Miter),
                )
                drawRect(
                    color = warnBorder,
                    topLeft = Offset(w * 0.44f, h * 0.34f),
                    size = Size(w * 0.12f, h * 0.28f),
                )
                drawRect(
                    color = warnBorder,
                    topLeft = Offset(w * 0.44f, h * 0.68f),
                    size = Size(w * 0.12f, h * 0.11f),
                )
            }

            Box(
                modifier = Modifier
                    .background(Color(0xCC2F241C), RoundedCornerShape(6.dp))
                    .border(2.dp, ArcadeGold, RoundedCornerShape(6.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Text(
                    text = upcomingModifier.displayName,
                    fontFamily = pixelFont,
                    fontSize = 16.sp,
                    color = ArcadeGold,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun CenterEffectPopup(
    visible: Boolean,
    bannerText: String,
    pixelFont: FontFamily,
) {
    // Retain the last non-empty message so the banner keeps its text & size while fading out
    var lastNonEmptyText by remember { mutableStateOf("") }
    if (bannerText.isNotEmpty()) {
        lastNonEmptyText = bannerText
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 148.dp),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = visible && lastNonEmptyText.isNotEmpty(),
            enter = fadeIn(tween(140)) + scaleIn(
                initialScale = 0.72f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = 550f),
            ),
            exit = fadeOut(tween(240)) + scaleOut(targetScale = 1.08f, animationSpec = tween(240)),
        ) {
            val accentColor = if (lastNonEmptyText.contains("NORMAL")) Color(0xFF4ADE80) else ArcadeGold
            Box(
                modifier = Modifier
                    .alpha(0.94f)
                    .background(Color(0xCC181B24), RoundedCornerShape(8.dp))
                    .border(2.dp, accentColor, RoundedCornerShape(8.dp))
                    .padding(horizontal = 18.dp, vertical = 8.dp),
            ) {
                PixelShadowText(
                    text = lastNonEmptyText,
                    fontFamily = pixelFont,
                    fontSize = 28.sp,
                    color = accentColor,
                    shadowColor = TextShadowInk,
                )
            }
        }
    }
}

@Composable
private fun TopHudOverlay(
    phase: GamePhase,
    score: Int,
    highScore: Int,
    speedMultiplier: Float,
    maxSpeedMultiplier: Float,
    hardModeEnabled: Boolean,
    isHardModeUnlocked: Boolean,
    mirrorModeEnabled: Boolean = false,
    activeModifier: GameModifier,
    musicVolumeStateIndex: Int,
    sfxVolumeStateIndex: Int,
    pixelFont: FontFamily,
    onExitClick: () -> Unit,
    onSettingsClick: () -> Unit = {},
    onToggleHardMode: () -> Unit,
    onLeaderboardClick: () -> Unit,
    onFlashcardsClick: () -> Unit,
    pendingEggCount: Int = 0,
    onSkinsClick: () -> Unit = {},
    onPauseClick: () -> Unit,
    onResumeClick: () -> Unit,
    onMusicVolumeClick: () -> Unit,
    onSfxVolumeClick: () -> Unit,
    showDevDebugButton: Boolean = false,
    onDevDebugClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var scorePopToggle by remember { mutableStateOf(false) }
    LaunchedEffect(score) {
        if (score > 0) {
            scorePopToggle = true
            kotlinx.coroutines.delay(110L)
            scorePopToggle = false
        }
    }
    val scoreScale by animateFloatAsState(
        targetValue = if (scorePopToggle) 1.16f else 1.0f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 700f),
        label = "scorePop",
    )

    Box(modifier = modifier) {
        // Left column: clean minimal audio/pause controls ONLY (modern mobile HUD!)
        Column(
            modifier = Modifier.align(Alignment.TopStart),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when (phase) {
                GamePhase.PLAYING -> {
                    PixelPauseIconButton(
                        size = 44.dp,
                        onClick = onPauseClick,
                    )
                }

                GamePhase.PAUSED -> {
                    PixelResumeIconButton(
                        size = 44.dp,
                        onClick = onResumeClick,
                    )
                }

                else -> Unit
            }

            PixelMusicVolumeIconButton(
                volumeStateIndex = musicVolumeStateIndex,
                size = 44.dp,
                onClick = onMusicVolumeClick,
            )

            PixelVolumeIconButton(
                volumeStateIndex = sfxVolumeStateIndex,
                size = 44.dp,
                onClick = onSfxVolumeClick,
            )

            if (showDevDebugButton && (phase == GamePhase.PLAYING || phase == GamePhase.PAUSED)) {
                PixelDebugIconButton(
                    size = 44.dp,
                    onClick = onDevDebugClick,
                )
            }
        }

        // Center: Retro framed score badge (hidden on MENU so title sky stays clean!)
        Column(
            modifier = Modifier.align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (phase != GamePhase.MENU) {
                RetroHudBadge(
                    modifier = Modifier.scale(scoreScale),
                    horizontalPadding = 16.dp,
                    verticalPadding = 4.dp,
                ) {
                    Text(
                        text = score.toString(),
                        fontFamily = pixelFont,
                        fontSize = 36.sp,
                        color = FlappyDarkText,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            val showSpeedPill = speedMultiplier > 1.05f ||
                (showDevDebugButton && abs(speedMultiplier - 1.0f) > 0.05f)
            if (phase == GamePhase.PLAYING && (showSpeedPill || hardModeEnabled || mirrorModeEnabled)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (hardModeEnabled) {
                        Box(
                            modifier = Modifier
                                .background(ArcadeCoral, RoundedCornerShape(4.dp))
                                .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = "HARD",
                                fontFamily = pixelFont,
                                fontSize = 13.sp,
                                color = Color.White,
                            )
                        }
                    }
                    if (mirrorModeEnabled) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF0EA5B7), RoundedCornerShape(4.dp))
                                .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = "MIRROR",
                                fontFamily = pixelFont,
                                fontSize = 13.sp,
                                color = Color.White,
                            )
                        }
                    }
                    if (showSpeedPill) {
                        val speedLabel = if (!showDevDebugButton && speedMultiplier >= maxSpeedMultiplier - 0.01f) {
                            String.format(Locale.US, "SPD %.1fX MAX", maxSpeedMultiplier)
                        } else if (showDevDebugButton && abs(speedMultiplier - maxSpeedMultiplier) < 0.01f) {
                            String.format(Locale.US, "SPD %.1fX MAX", maxSpeedMultiplier)
                        } else {
                            String.format(Locale.US, "SPD %.1fX", speedMultiplier)
                        }
                        Box(
                            modifier = Modifier
                                .background(ArcadeAmber, RoundedCornerShape(4.dp))
                                .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = speedLabel,
                                fontFamily = pixelFont,
                                fontSize = 13.sp,
                                color = Color.White,
                            )
                        }
                    }
                }
            }

            if (phase == GamePhase.PLAYING && activeModifier != GameModifier.NONE) {
                Box(
                    modifier = Modifier
                        .background(ArcadePurple, RoundedCornerShape(4.dp))
                        .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = activeModifier.displayName,
                        fontFamily = pixelFont,
                        fontSize = 14.sp,
                        color = Color.White,
                    )
                }
            }
        }

        // Right: Framed retro High Score box + optional Hard Mode toggle on Menu
        Column(
            modifier = Modifier.align(Alignment.TopEnd),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RetroHudBadge(
                horizontalPadding = 10.dp,
                verticalPadding = 5.dp,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (hardModeEnabled) "HARD BEST" else "BEST",
                        fontFamily = pixelFont,
                        fontSize = 13.sp,
                        color = if (hardModeEnabled) ArcadeCoral else AccentAmberText,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = highScore.toString(),
                        fontFamily = pixelFont,
                        fontSize = 24.sp,
                        color = FlappyDarkText,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            if (phase == GamePhase.MENU) {
                val bgColor = when {
                    !isHardModeUnlocked -> Color(0xFFC2BDB3)
                    hardModeEnabled -> ArcadeCoral
                    else -> PanelParchment
                }
                val borderColor = if (isHardModeUnlocked) PanelBorder else Color(0xFF706A60)
                val textColor = when {
                    !isHardModeUnlocked -> Color(0xFF5A554E)
                    hardModeEnabled -> Color.White
                    else -> FlappyDarkText
                }
                Box(
                    modifier = Modifier
                        .alpha(if (isHardModeUnlocked) 1f else 0.78f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(bgColor)
                        .border(2.5.dp, borderColor, RoundedCornerShape(6.dp))
                        .clickable(onClick = onToggleHardMode)
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (hardModeEnabled) "HARD: ON" else "HARD: OFF",
                        fontFamily = pixelFont,
                        fontSize = 12.sp,
                        color = textColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun StartMenuOverlay(
    pixelFont: FontFamily,
    activeDeckTitle: String = "",
    activeDeckIsCustom: Boolean = false,
    pendingEggCount: Int = 0,
    onLeaderboardClick: () -> Unit = {},
    onFlashcardsClick: () -> Unit = {},
    onSkinsClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
) {
    val pulseTransition = rememberInfiniteTransition(label = "tapPromptPulse")
    val promptAlpha by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "tapPromptAlpha",
    )

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
    ) {
        val aspect = if (maxHeight > 0.dp) maxWidth / maxHeight else 0.56f
        val worldW = if (aspect < FlappyGameEngine.MIN_WORLD_WIDTH / FlappyGameEngine.PLAYABLE_WORLD_HEIGHT) {
            FlappyGameEngine.MIN_WORLD_WIDTH
        } else {
            FlappyGameEngine.PLAYABLE_WORLD_HEIGHT * aspect
        }
        val ppuDp = maxWidth / worldW
        val bottomPipeTopY = -FlappyGameEngine.INITIAL_GAP_CLEARANCE * 0.5f
        val bottomPipeMidY = (bottomPipeTopY + FlappyGameEngine.GROUND_TOP_Y) * 0.5f
        val bottomPipeMidOffsetY = ppuDp * (-bottomPipeMidY)

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
                .padding(top = 128.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PixelShadowText(
                text = "FLAPPYTRON",
                fontFamily = pixelFont,
                fontSize = 46.sp,
                color = ArcadeGold,
                shadowColor = TextShadowInk,
            )

            if (activeDeckIsCustom && activeDeckTitle.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .background(ArcadePurple, RoundedCornerShape(4.dp))
                        .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = "DECK: ${activeDeckTitle.uppercase(Locale.US)}",
                        fontFamily = pixelFont,
                        fontSize = 13.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Centered right on the middle of the bottom decorative pipe, bigger and bolder
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = bottomPipeMidOffsetY)
                .padding(horizontal = 14.dp)
                .alpha(promptAlpha),
        ) {
            RetroHudBadge(horizontalPadding = 22.dp, verticalPadding = 11.dp) {
                Text(
                    text = "TAP ANYWHERE TO PLAY",
                    fontFamily = pixelFont,
                    fontSize = 26.sp,
                    color = FlappyDarkText,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // Sleek framed Bottom Navigation Dock (Ranks, Decks, Skins, Config)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 14.dp)
                .widthIn(max = 368.dp)
                .fillMaxWidth()
                .background(PanelParchment.copy(alpha = 0.94f), RoundedCornerShape(14.dp))
                .border(3.dp, PanelBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MenuDockItem(label = "RANKS", pixelFont = pixelFont, modifier = Modifier.weight(1f)) {
                PixelTrophyIconButton(size = 46.dp, onClick = onLeaderboardClick)
            }
            MenuDockItem(label = "DECKS", pixelFont = pixelFont, modifier = Modifier.weight(1f)) {
                PixelFlashcardsIconButton(size = 46.dp, onClick = onFlashcardsClick)
            }
            MenuDockItem(label = "SKINS", pixelFont = pixelFont, modifier = Modifier.weight(1f)) {
                PixelSkinsIconButton(
                    size = 46.dp,
                    pendingEggCount = pendingEggCount,
                    onClick = onSkinsClick,
                )
            }
            MenuDockItem(label = "CONFIG", pixelFont = pixelFont, modifier = Modifier.weight(1f)) {
                PixelSettingsIconButton(size = 46.dp, onClick = onSettingsClick)
            }
        }
    }
}

@Composable
private fun MenuDockItem(
    label: String,
    pixelFont: FontFamily,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        icon()
        Text(
            text = label,
            fontFamily = pixelFont,
            fontSize = 11.sp,
            color = FlappyDarkText,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

@Composable
private fun PausedOverlay(
    score: Int,
    highScore: Int,
    pixelFont: FontFamily,
    onResumeClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x66000000)),
        contentAlignment = Alignment.Center,
    ) {
        RetroPixelPanel(
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .widthIn(max = 320.dp)
                .fillMaxWidth(),
        ) {
            Text(
                text = "PAUSED",
                fontFamily = pixelFont,
                fontSize = 40.sp,
                color = FlappyDarkText,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PanelInset, RoundedCornerShape(4.dp))
                    .border(2.dp, PanelBevelBottom, RoundedCornerShape(4.dp))
                    .padding(vertical = 10.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                StatColumn(label = "SCORE", value = score.toString(), pixelFont = pixelFont)
                StatColumn(label = "BEST", value = highScore.toString(), pixelFont = pixelFont)
            }

            Spacer(modifier = Modifier.height(18.dp))

            PixelResumeIconButton(
                size = 68.dp,
                onClick = onResumeClick,
            )
        }
    }
}

@Composable
private fun QuizOverlay(
    questionText: String,
    answerText: String,
    hasHint: Boolean,
    hintsRemaining: Int,
    isHintUnlocked: Boolean,
    onAnswerChange: (String) -> Unit,
    onHintClick: () -> Unit,
    onSubmit: () -> Unit,
    sprites: UiSpriteAtlas,
    pixelFont: FontFamily,
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(questionText) {
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x77162E32))
            .imePadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            RetroPixelPanel(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .background(ArcadeAmber, RoundedCornerShape(4.dp))
                        .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
                        .padding(horizontal = 16.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = "QUIZ TIME",
                        fontFamily = pixelFont,
                        fontSize = 28.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "ANSWER CORRECTLY TO REVIVE!",
                    fontFamily = pixelFont,
                    fontSize = 14.sp,
                    color = AccentGreenText,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PanelInset, RoundedCornerShape(6.dp))
                        .border(2.dp, PanelBevelBottom, RoundedCornerShape(6.dp))
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = questionText,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        lineHeight = 24.sp,
                        color = FlappyDarkText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (UseDarkInputBox) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(PanelInset, RoundedCornerShape(8.dp))
                                .border(2.5.dp, PanelBorder, RoundedCornerShape(8.dp)),
                        )
                    } else {
                        Image(
                            bitmap = sprites.answerBox,
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds,
                            filterQuality = FilterQuality.None,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    BasicTextField(
                        value = answerText,
                        onValueChange = onAnswerChange,
                        singleLine = true,
                        cursorBrush = SolidColor(FlappyDarkText),
                        textStyle = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = FlappyDarkText,
                        ),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                keyboardController?.hide()
                                onSubmit()
                            },
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .focusRequester(focusRequester),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (answerText.isEmpty()) {
                                    Text(
                                        text = "Type your answer...",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 16.sp,
                                        fontStyle = FontStyle.Italic,
                                        color = FlappyPlaceholderText,
                                        maxLines = 1,
                                    )
                                }
                                innerTextField()
                            }
                        },
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Unified Hint + Submit buttons
                val canOpenHint = hasHint && (isHintUnlocked || hintsRemaining > 0)
                val hintLabel = when {
                    !hasHint -> "NO HINT"
                    isHintUnlocked -> "VIEW HINT"
                    hintsRemaining > 0 -> "HINT ($hintsRemaining)"
                    else -> "NO HINTS"
                }
                val hintBg = when {
                    !hasHint -> PanelBevelBottom
                    isHintUnlocked -> ArcadePurple
                    hintsRemaining > 0 -> ArcadeAmber
                    else -> PanelBevelBottom
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RetroAccentButton(
                        label = hintLabel,
                        pixelFont = pixelFont,
                        backgroundColor = hintBg,
                        textColor = if (canOpenHint) Color.White else FlappyDarkText,
                        onClick = {
                            if (canOpenHint) {
                                keyboardController?.hide()
                                onHintClick()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                    )
                    RetroTextButton(
                        label = "SUBMIT",
                        pixelFont = pixelFont,
                        width = 148.dp,
                        height = 56.dp,
                        fontSize = 24.sp,
                        onClick = {
                            keyboardController?.hide()
                            onSubmit()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun HintPopupOverlay(
    hintText: String,
    hintsRemaining: Int,
    pixelFont: FontFamily,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xA6162E32))
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        RetroPixelPanel(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 380.dp)
                .fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .background(ArcadePurple, RoundedCornerShape(4.dp))
                    .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
                    .padding(horizontal = 16.dp, vertical = 5.dp),
            ) {
                Text(
                    text = "CLUE / HINT",
                    fontFamily = pixelFont,
                    fontSize = 24.sp,
                    color = Color.White,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PanelInset, RoundedCornerShape(6.dp))
                    .border(2.dp, PanelBevelBottom, RoundedCornerShape(6.dp))
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = hintText,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    color = FlappyDarkText,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Re-open anytime on this question • $hintsRemaining hint${if (hintsRemaining == 1) "" else "s"} left this run",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = FlappyDarkText,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(14.dp))

            RetroAccentButton(
                label = "GOT IT",
                pixelFont = pixelFont,
                backgroundColor = ArcadeGreen,
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun CountdownOverlay(
    digit: Int,
    pixelFont: FontFamily,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x33000000)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = digit.toString(),
            fontFamily = pixelFont,
            fontSize = 140.sp,
            color = ArcadeGold,
            textAlign = TextAlign.Center,
            style = TextStyle(
                platformStyle = PlatformTextStyle(includeFontPadding = false),
                shadow = Shadow(
                    color = TextShadowInk,
                    offset = Offset(6f, 8f),
                    blurRadius = 0f,
                ),
            ),
        )
    }
}

@Composable
private fun GameOverOverlay(
    score: Int,
    highScore: Int,
    lastUploadedLeaderboardScore: Int,
    isNewHighScore: Boolean,
    isUsingDefaultDeck: Boolean,
    usedCheatThisRun: Boolean,
    hasUploadedPb: Boolean,
    revealedAnswer: String,
    pixelFont: FontFamily,
    onUploadPbClick: () -> Unit,
    onLeaderboardClick: () -> Unit,
    onMainMenuClick: () -> Unit,
    onExitClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x66162E32))
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PixelShadowText(
                text = "GAME OVER",
                fontFamily = pixelFont,
                fontSize = 50.sp,
                color = ArcadeCoral,
                shadowColor = TextShadowInk,
            )

            RetroPixelPanel(
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatColumn(label = "SCORE", value = score.toString(), pixelFont = pixelFont)

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "BEST",
                                fontFamily = pixelFont,
                                fontSize = 16.sp,
                                color = AccentAmberText,
                            )
                            if (isNewHighScore) {
                                Box(
                                    modifier = Modifier
                                        .background(ArcadeCoral, RoundedCornerShape(3.dp))
                                        .padding(horizontal = 5.dp, vertical = 1.dp),
                                ) {
                                    Text(
                                        text = "NEW!",
                                        fontFamily = pixelFont,
                                        fontSize = 11.sp,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                        Text(
                            text = highScore.toString(),
                            fontFamily = pixelFont,
                            fontSize = 32.sp,
                            color = FlappyDarkText,
                        )
                    }
                }

                if (revealedAnswer.isNotBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PanelInset, RoundedCornerShape(6.dp))
                            .border(2.dp, PanelBevelBottom, RoundedCornerShape(6.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "CORRECT ANSWER",
                            fontFamily = pixelFont,
                            fontSize = 13.sp,
                            color = AccentAmberText,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = revealedAnswer,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            lineHeight = 24.sp,
                            color = FlappyDarkText,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                // Upload to Leaderboard button whenever player's PB beats what's currently on the Leaderboard!
                if (!isUsingDefaultDeck) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PanelInset, RoundedCornerShape(6.dp))
                            .border(2.dp, ArcadePurple, RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Custom Deck active — switch to Default deck to set a PB & upload to Leaderboard.",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = FlappyDarkText,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else if (usedCheatThisRun) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PanelInset, RoundedCornerShape(6.dp))
                            .border(2.dp, ArcadeCoral, RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Cheat code used this run — PB & Leaderboard disabled.",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = ArcadeCoral,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else if (score > 0 && score > lastUploadedLeaderboardScore) {
                    Spacer(modifier = Modifier.height(14.dp))
                    RetroAccentButton(
                        label = "UPLOAD TO LB ($score)",
                        pixelFont = pixelFont,
                        backgroundColor = ArcadeAmber,
                        onClick = onUploadPbClick,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else if (hasUploadedPb) {
                    Spacer(modifier = Modifier.height(14.dp))
                    RetroAccentButton(
                        label = "ON LEADERBOARD!",
                        pixelFont = pixelFont,
                        backgroundColor = ArcadeGreen,
                        onClick = onLeaderboardClick,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // Main Menu + Leaderboard Trophy (no Exit button — system Back exits!)
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RetroTextButton(
                    label = "MENU",
                    pixelFont = pixelFont,
                    width = 168.dp,
                    height = 68.dp,
                    onClick = onMainMenuClick,
                )
                PixelTrophyIconButton(
                    size = 68.dp,
                    onClick = onLeaderboardClick,
                )
            }
        }
    }
}

@Composable
private fun UploadScoreOverlay(
    score: Int,
    isHardMode: Boolean,
    playerName: String,
    isSubmitting: Boolean,
    errorMessage: String?,
    sprites: UiSpriteAtlas,
    pixelFont: FontFamily,
    onNameChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x99162E32))
            .imePadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        RetroPixelPanel(
            modifier = Modifier
                .padding(horizontal = 22.dp)
                .widthIn(max = 380.dp)
                .fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .background(if (isHardMode) ArcadeCoral else ArcadeAmber, RoundedCornerShape(4.dp))
                    .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
                    .padding(horizontal = 14.dp, vertical = 5.dp),
            ) {
                Text(
                    text = if (isHardMode) "HARD MODE UPLOAD" else "LEADERBOARD UPLOAD",
                    fontFamily = pixelFont,
                    fontSize = 22.sp,
                    color = Color.White,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "SCORE: $score",
                fontFamily = pixelFont,
                fontSize = 28.sp,
                color = FlappyDarkText,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Unique name, 1–15 letters or numbers. Updates your entry.",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = FlappyDarkText,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (UseDarkInputBox) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(PanelInset, RoundedCornerShape(8.dp))
                            .border(2.5.dp, PanelBorder, RoundedCornerShape(8.dp)),
                    )
                } else {
                    Image(
                        bitmap = sprites.answerBox,
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        filterQuality = FilterQuality.None,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                BasicTextField(
                    value = playerName,
                    onValueChange = onNameChange,
                    singleLine = true,
                    enabled = !isSubmitting,
                    cursorBrush = SolidColor(FlappyDarkText),
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = FlappyDarkText,
                    ),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            keyboardController?.hide()
                            onSubmit()
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .focusRequester(focusRequester),
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (playerName.isEmpty()) {
                                Text(
                                    text = "Enter player name...",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 16.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = FlappyPlaceholderText,
                                    maxLines = 1,
                                )
                            }
                            innerTextField()
                        }
                    },
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = errorMessage.orEmpty(),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = ArcadeCoral,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${playerName.length}/${LeaderboardRepository.MAX_NAME_LENGTH}",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = FlappyDarkText,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                RetroAccentButton(
                    label = "CANCEL",
                    pixelFont = pixelFont,
                    backgroundColor = PanelBevelBottom,
                    textColor = FlappyDarkText,
                    onClick = {
                        keyboardController?.hide()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                )
                RetroAccentButton(
                    label = if (isSubmitting) "SAVING..." else "UPLOAD",
                    pixelFont = pixelFont,
                    backgroundColor = ArcadeGreen,
                    onClick = {
                        if (!isSubmitting) {
                            keyboardController?.hide()
                            onSubmit()
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun LeaderboardOverlay(
    fetchResult: LeaderboardFetchResult?,
    isLoading: Boolean,
    isHardTab: Boolean,
    currentPlayerId: String,
    unsubmittedEligiblePb: Int = 0,
    pixelFont: FontFamily,
    onUploadEligiblePbClick: () -> Unit = {},
    onSelectTab: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onClose: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x99162E32))
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        RetroPixelPanel(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 28.dp)
                .widthIn(max = 400.dp)
                .fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .background(if (isHardTab) ArcadeCoral else ArcadeAmber, RoundedCornerShape(4.dp))
                    .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
                    .padding(horizontal = 16.dp, vertical = 5.dp),
            ) {
                Text(
                    text = if (isHardTab) "HARD LEADERBOARD" else "NORMAL LEADERBOARD",
                    fontFamily = pixelFont,
                    fontSize = 20.sp,
                    color = Color.White,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RetroAccentButton(
                    label = "NORMAL",
                    pixelFont = pixelFont,
                    backgroundColor = if (!isHardTab) ArcadeAmber else PanelBevelBottom,
                    textColor = if (!isHardTab) Color.White else FlappyDarkText,
                    onClick = { onSelectTab(false) },
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp),
                )
                RetroAccentButton(
                    label = "HARD",
                    pixelFont = pixelFont,
                    backgroundColor = if (isHardTab) ArcadeCoral else PanelBevelBottom,
                    textColor = if (isHardTab) Color.White else FlappyDarkText,
                    onClick = { onSelectTab(true) },
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp),
                )
            }

            val subtitle = when {
                isLoading -> "Loading scores..."
                fetchResult == null -> ""
                fetchResult.errorMessage != null -> fetchResult.errorMessage
                !fetchResult.isGlobalCloud -> "Local preview (connect Firebase URL for global sync)"
                else -> "Top players worldwide"
            }
            if (subtitle.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = FlappyDarkText,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            val entries = fetchResult?.entries.orEmpty()
            val myRankIndex = if (currentPlayerId.isNotBlank()) {
                entries.indexOfFirst { it.playerId == currentPlayerId }
            } else {
                -1
            }
            if (myRankIndex >= 0) {
                val myEntry = entries[myRankIndex]
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SelfHighlightRow, RoundedCornerShape(4.dp))
                        .border(1.5.dp, ArcadeAmber, RoundedCornerShape(4.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "YOUR RANK: #${myRankIndex + 1}  •  BEST ${myEntry.score}",
                        fontFamily = pixelFont,
                        fontSize = 14.sp,
                        color = FlappyDarkText,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 160.dp, max = 320.dp)
                    .background(PanelInset, RoundedCornerShape(6.dp))
                    .border(2.dp, PanelBevelBottom, RoundedCornerShape(6.dp))
                    .padding(8.dp),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    isLoading && entries.isEmpty() -> {
                        Text(
                            text = "LOADING...",
                            fontFamily = pixelFont,
                            fontSize = 22.sp,
                            color = FlappyDarkText,
                        )
                    }

                    entries.isEmpty() -> {
                        Text(
                            text = "No scores uploaded yet.\nSet a Personal Best to claim #1!",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = FlappyDarkText,
                            textAlign = TextAlign.Center,
                        )
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            itemsIndexed(entries, key = { _, item -> item.playerId }) { index, entry ->
                                LeaderboardRow(
                                    rank = index + 1,
                                    entry = entry,
                                    isCurrentPlayer = entry.playerId == currentPlayerId,
                                    pixelFont = pixelFont,
                                )
                            }
                        }
                    }
                }
            }

            if (!isLoading && unsubmittedEligiblePb > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                RetroAccentButton(
                    label = "UPLOAD MY PB ($unsubmittedEligiblePb)",
                    pixelFont = pixelFont,
                    backgroundColor = ArcadeAmber,
                    onClick = onUploadEligiblePbClick,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                RetroAccentButton(
                    label = "REFRESH",
                    pixelFont = pixelFont,
                    backgroundColor = ArcadeAmber,
                    onClick = onRefresh,
                    modifier = Modifier.weight(1f),
                )
                RetroAccentButton(
                    label = "CLOSE",
                    pixelFont = pixelFont,
                    backgroundColor = ArcadeGreen,
                    onClick = onClose,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun LeaderboardRow(
    rank: Int,
    entry: LeaderboardEntry,
    isCurrentPlayer: Boolean,
    pixelFont: FontFamily,
) {
    val rankColor = when (rank) {
        1 -> ArcadeGold
        2 -> ArcadeSilver
        3 -> ArcadeBronze
        else -> PanelBevelBottom
    }
    val rowBg = if (isCurrentPlayer) SelfHighlightRow else PanelParchment
    val rowBorder = if (isCurrentPlayer) ArcadeAmber else PanelBevelBottom

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg, RoundedCornerShape(4.dp))
            .border(1.5.dp, rowBorder, RoundedCornerShape(4.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(34.dp)
                .background(rankColor, RoundedCornerShape(4.dp))
                .border(1.dp, PanelBorder, RoundedCornerShape(4.dp))
                .padding(vertical = 2.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "#$rank",
                fontFamily = pixelFont,
                fontSize = 14.sp,
                color = if (rank in 1..3) OnBrightBadgeText else FlappyDarkText,
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = entry.name,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = FlappyDarkText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = entry.score.toString(),
            fontFamily = pixelFont,
            fontSize = 22.sp,
            color = AccentGreenText,
        )
    }
}

@Composable
internal fun RetroAccentButton(
    label: String,
    pixelFont: FontFamily,
    backgroundColor: Color,
    textColor: Color = Color.White,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val buttonScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1.0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 800f),
        label = "accentBtnPress",
    )
    val shape = RoundedCornerShape(8.dp)

    Box(
        modifier = modifier
            .height(46.dp)
            .scale(buttonScale)
            .offset(y = if (isPressed) 2.dp else 0.dp)
            .clip(shape)
            .background(backgroundColor, shape)
            .border(2.5.dp, PanelBorder, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontFamily = pixelFont,
            fontSize = 20.sp,
            color = textColor,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun RetroSquareIconButton(
    size: Dp,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconDraw: DrawScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val buttonScale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1.0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 800f),
        label = "squareIconBtnPress",
    )
    val corner = if (size >= 60.dp) 10.dp else 8.dp
    val borderWidth = if (size >= 60.dp) 3.dp else 2.5.dp
    val bevelHeight = if (size >= 60.dp) 5.dp else 4.dp
    val iconPad = if (size >= 60.dp) 16.dp else 9.dp
    val shape = RoundedCornerShape(corner)

    Box(
        modifier = modifier
            .size(size)
            .scale(buttonScale)
            .offset(y = if (isPressed) 2.dp else 0.dp)
            .semantics { this.contentDescription = contentDescription }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(ButtonWhiteBottom, shape)
                .border(borderWidth, PanelBorder, shape),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(size * 0.48f)
                    .background(ButtonWhiteTop),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bevelHeight)
                    .align(Alignment.BottomCenter)
                    .background(ButtonBevelTan),
            )

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(iconPad),
                onDraw = iconDraw,
            )
        }
    }
}

@Composable
private fun PixelMusicVolumeIconButton(
    volumeStateIndex: Int,
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val level = volumeStateIndex.coerceIn(0, 3)
    RetroSquareIconButton(
        size = size,
        contentDescription = "Music Volume",
        onClick = onClick,
        modifier = modifier,
    ) {
        val u = this.size.minDimension / 10f
        val noteColor = if (level == 0) ArcadeCoral else ArcadePurple
        // Crisp pixel eighth note (stem + flag + notehead)
        drawRect(noteColor, topLeft = Offset(3.1f * u, 1.4f * u), size = Size(1.3f * u, 5.8f * u))
        drawRect(noteColor, topLeft = Offset(3.1f * u, 1.4f * u), size = Size(3.0f * u, 1.3f * u))
        drawRect(noteColor, topLeft = Offset(4.8f * u, 2.5f * u), size = Size(1.3f * u, 1.4f * u))
        drawRect(noteColor, topLeft = Offset(1.0f * u, 6.0f * u), size = Size(3.4f * u, 2.6f * u))

        if (level == 0) {
            // Mute pixel X
            drawRect(ArcadeCoral, topLeft = Offset(6.5f * u, 3.2f * u), size = Size(1.2f * u, 1.2f * u))
            drawRect(ArcadeCoral, topLeft = Offset(8.5f * u, 3.2f * u), size = Size(1.2f * u, 1.2f * u))
            drawRect(ArcadeCoral, topLeft = Offset(7.5f * u, 4.4f * u), size = Size(1.2f * u, 1.2f * u))
            drawRect(ArcadeCoral, topLeft = Offset(6.5f * u, 5.6f * u), size = Size(1.2f * u, 1.2f * u))
            drawRect(ArcadeCoral, topLeft = Offset(8.5f * u, 5.6f * u), size = Size(1.2f * u, 1.2f * u))
        } else {
            // Stepped music level bars for Low (1), Medium (2), High (3)
            if (level >= 1) {
                drawRect(ArcadeGreen, topLeft = Offset(6.6f * u, 5.8f * u), size = Size(1.0f * u, 2.2f * u))
            }
            if (level >= 2) {
                drawRect(ArcadeGreen, topLeft = Offset(7.9f * u, 4.2f * u), size = Size(1.0f * u, 3.8f * u))
            }
            if (level >= 3) {
                drawRect(ArcadeGreen, topLeft = Offset(9.2f * u, 2.6f * u), size = Size(1.0f * u, 5.4f * u))
            }
        }
    }
}

@Composable
private fun PixelVolumeIconButton(
    volumeStateIndex: Int,
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val level = volumeStateIndex.coerceIn(0, 3)
    RetroSquareIconButton(
        size = size,
        contentDescription = "Sound Effects Volume",
        onClick = onClick,
        modifier = modifier,
    ) {
        val u = this.size.minDimension / 10f
        val speakerColor = if (level == 0) ArcadeCoral else ArcadeGreen
        // Speaker cone
        drawRect(speakerColor, topLeft = Offset(0.8f * u, 3.6f * u), size = Size(2.0f * u, 2.8f * u))
        drawRect(speakerColor, topLeft = Offset(2.8f * u, 2.5f * u), size = Size(1.3f * u, 5.0f * u))
        drawRect(speakerColor, topLeft = Offset(4.1f * u, 1.4f * u), size = Size(1.3f * u, 7.2f * u))

        if (level == 0) {
            // Mute pixel X
            drawRect(ArcadeCoral, topLeft = Offset(6.4f * u, 3.2f * u), size = Size(1.2f * u, 1.2f * u))
            drawRect(ArcadeCoral, topLeft = Offset(8.4f * u, 3.2f * u), size = Size(1.2f * u, 1.2f * u))
            drawRect(ArcadeCoral, topLeft = Offset(7.4f * u, 4.4f * u), size = Size(1.2f * u, 1.2f * u))
            drawRect(ArcadeCoral, topLeft = Offset(6.4f * u, 5.6f * u), size = Size(1.2f * u, 1.2f * u))
            drawRect(ArcadeCoral, topLeft = Offset(8.4f * u, 5.6f * u), size = Size(1.2f * u, 1.2f * u))
        } else {
            // Sound wave bars for Low (1), Medium (2), High (3)
            if (level >= 1) {
                drawRect(ArcadeGreen, topLeft = Offset(6.3f * u, 3.8f * u), size = Size(1.0f * u, 2.4f * u))
            }
            if (level >= 2) {
                drawRect(ArcadeGreen, topLeft = Offset(7.7f * u, 2.7f * u), size = Size(1.0f * u, 4.6f * u))
            }
            if (level >= 3) {
                drawRect(ArcadeGreen, topLeft = Offset(9.1f * u, 1.6f * u), size = Size(1.0f * u, 6.8f * u))
            }
        }
    }
}

@Composable
private fun PixelPauseIconButton(
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RetroSquareIconButton(
        size = size,
        contentDescription = "Pause",
        onClick = onClick,
        modifier = modifier,
    ) {
        val u = this.size.minDimension / 10f
        drawRect(ArcadeGreen, topLeft = Offset(2.0f * u, 1.4f * u), size = Size(2.2f * u, 7.2f * u))
        drawRect(ArcadeGreen, topLeft = Offset(5.8f * u, 1.4f * u), size = Size(2.2f * u, 7.2f * u))
    }
}

@Composable
private fun PixelResumeIconButton(
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RetroSquareIconButton(
        size = size,
        contentDescription = "Resume",
        onClick = onClick,
        modifier = modifier,
    ) {
        val u = this.size.minDimension / 10f
        // Crisp stepped pixel play triangle
        drawRect(ArcadeGreen, topLeft = Offset(2.0f * u, 1.2f * u), size = Size(1.6f * u, 7.6f * u))
        drawRect(ArcadeGreen, topLeft = Offset(3.6f * u, 2.2f * u), size = Size(1.6f * u, 5.6f * u))
        drawRect(ArcadeGreen, topLeft = Offset(5.2f * u, 3.2f * u), size = Size(1.6f * u, 3.6f * u))
        drawRect(ArcadeGreen, topLeft = Offset(6.8f * u, 4.2f * u), size = Size(1.6f * u, 1.6f * u))
    }
}

@Composable
private fun PixelSkinsIconButton(
    size: Dp,
    pendingEggCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        val skinBorderCol = PanelBorder
        RetroSquareIconButton(
            size = size,
            contentDescription = "Bird Skins",
            onClick = onClick,
        ) {
            val u = this.size.minDimension / 10f
            // Crisp pixel-art bird/egg wardrobe icon
            drawRect(ArcadeGold, topLeft = Offset(2.0f * u, 2.2f * u), size = Size(6.0f * u, 5.4f * u))
            drawRect(skinBorderCol, topLeft = Offset(1.2f * u, 2.8f * u), size = Size(0.8f * u, 4.2f * u))
            drawRect(skinBorderCol, topLeft = Offset(8.0f * u, 2.8f * u), size = Size(0.8f * u, 4.2f * u))
            drawRect(skinBorderCol, topLeft = Offset(2.2f * u, 1.4f * u), size = Size(5.6f * u, 0.8f * u))
            drawRect(skinBorderCol, topLeft = Offset(2.2f * u, 7.6f * u), size = Size(5.6f * u, 0.8f * u))
            // Eye + wing + orange beak
            drawRect(Color.White, topLeft = Offset(5.4f * u, 3.0f * u), size = Size(1.8f * u, 1.8f * u))
            drawRect(skinBorderCol, topLeft = Offset(6.2f * u, 3.6f * u), size = Size(0.8f * u, 1.0f * u))
            drawRect(Color.White, topLeft = Offset(2.6f * u, 4.6f * u), size = Size(2.2f * u, 1.6f * u))
            drawRect(ArcadeCoral, topLeft = Offset(6.6f * u, 5.2f * u), size = Size(2.4f * u, 1.6f * u))
        }
        if (pendingEggCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-4).dp)
                    .background(ArcadeGold, RoundedCornerShape(8.dp))
                    .border(1.5.dp, PanelBorder, RoundedCornerShape(8.dp))
                    .padding(horizontal = 5.dp, vertical = 1.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = pendingEggCount.toString(),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = OnBrightBadgeText,
                )
            }
        }
    }
}

@Composable
private fun PixelTrophyIconButton(
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val trophyBorderCol = PanelBorder
    RetroSquareIconButton(
        size = size,
        contentDescription = "Global Leaderboard",
        onClick = onClick,
        modifier = modifier,
    ) {
        val u = this.size.minDimension / 10f
        val cup = ArcadeAmber
        val shine = ArcadeGold
        drawRect(cup, topLeft = Offset(2.2f * u, 1.0f * u), size = Size(5.6f * u, 4.2f * u))
        drawRect(shine, topLeft = Offset(3.0f * u, 1.6f * u), size = Size(1.4f * u, 2.6f * u))
        drawRect(cup, topLeft = Offset(0.8f * u, 1.8f * u), size = Size(1.4f * u, 2.4f * u))
        drawRect(cup, topLeft = Offset(7.8f * u, 1.8f * u), size = Size(1.4f * u, 2.4f * u))
        drawRect(cup, topLeft = Offset(3.4f * u, 5.2f * u), size = Size(3.2f * u, 1.2f * u))
        drawRect(cup, topLeft = Offset(4.3f * u, 6.4f * u), size = Size(1.4f * u, 1.4f * u))
        drawRect(trophyBorderCol, topLeft = Offset(2.4f * u, 7.8f * u), size = Size(5.2f * u, 1.4f * u))
    }
}

@Composable
private fun PixelExitIconButton(
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RetroSquareIconButton(
        size = size,
        contentDescription = "Exit",
        onClick = onClick,
        modifier = modifier,
    ) {
        val u = this.size.minDimension / 10f
        val iconColor = ArcadeCoral
        drawRect(iconColor, topLeft = Offset(1f * u, 1f * u), size = Size(4.5f * u, 1.4f * u))
        drawRect(iconColor, topLeft = Offset(1f * u, 1f * u), size = Size(1.4f * u, 8f * u))
        drawRect(iconColor, topLeft = Offset(1f * u, 7.6f * u), size = Size(4.5f * u, 1.4f * u))
        drawRect(iconColor, topLeft = Offset(4.2f * u, 4.3f * u), size = Size(4.0f * u, 1.4f * u))
        drawRect(iconColor, topLeft = Offset(6.4f * u, 2.5f * u), size = Size(1.3f * u, 1.8f * u))
        drawRect(iconColor, topLeft = Offset(7.7f * u, 3.6f * u), size = Size(1.3f * u, 2.8f * u))
        drawRect(iconColor, topLeft = Offset(6.4f * u, 5.7f * u), size = Size(1.3f * u, 1.8f * u))
    }
}

@Composable
private fun RetroTextButton(
    label: String,
    pixelFont: FontFamily,
    width: Dp,
    height: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 30.sp,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val buttonScale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1.0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 800f),
        label = "retroTextBtnPress",
    )
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier = modifier
            .size(width = width, height = height)
            .scale(buttonScale)
            .offset(y = if (isPressed) 2.dp else 0.dp)
            .semantics { contentDescription = label }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(ButtonWhiteBottom, shape)
                .border(3.dp, PanelBorder, shape),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height * 0.48f)
                    .align(Alignment.TopCenter)
                    .background(ButtonWhiteTop),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .align(Alignment.BottomCenter)
                    .background(ButtonBevelTan),
            )
            Text(
                text = label,
                fontFamily = pixelFont,
                fontSize = fontSize,
                color = AccentGreenText,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun StatColumn(
    label: String,
    value: String,
    pixelFont: FontFamily,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            fontFamily = pixelFont,
            fontSize = 16.sp,
            color = AccentAmberText,
        )
        Text(
            text = value,
            fontFamily = pixelFont,
            fontSize = 32.sp,
            color = FlappyDarkText,
        )
    }
}

@Composable
private fun RetroHudBadge(
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 12.dp,
    verticalPadding: Dp = 4.dp,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(6.dp)
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 2.dp, y = 3.dp)
                .background(PanelDropShadow, shape),
        )
        Box(
            modifier = Modifier
                .clip(shape)
                .background(PanelParchment, shape)
                .border(2.5.dp, PanelBorder, shape)
                .padding(horizontal = horizontalPadding, vertical = verticalPadding),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

@Composable
internal fun RetroPixelPanel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(8.dp)
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 4.dp, y = 5.dp)
                .background(PanelDropShadow, shape),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(PanelParchment, shape)
                .border(3.dp, PanelBorder, shape)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content,
        )
    }
}

@Composable
private fun PixelShadowText(
    text: String,
    fontFamily: FontFamily,
    fontSize: TextUnit,
    color: Color,
    shadowColor: Color,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        fontFamily = fontFamily,
        fontSize = fontSize,
        color = color,
        textAlign = TextAlign.Center,
        style = TextStyle(
            shadow = Shadow(
                color = shadowColor,
                offset = Offset(6f, 8f),
                blurRadius = 0f,
            ),
        ),
        modifier = modifier,
    )
}

@Composable
private fun PixelImageButton(
    bitmap: ImageBitmap,
    contentDescription: String,
    width: Dp,
    height: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val buttonScale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1.0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 800f),
        label = "buttonPress",
    )

    Box(
        modifier = modifier
            .size(width = width, height = height)
            .scale(buttonScale)
            .offset(y = if (isPressed) 2.dp else 0.dp)
            .semantics { this.contentDescription = contentDescription }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            filterQuality = FilterQuality.None,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Preview(showSystemUi = true, device = "id:pixel_7")
@Composable
private fun FlappyTronMenuPreview() {
    val previewEngine = remember { FlappyGameEngine(initialHighScore = 12) }
    FlappyTronScreen(
        engine = previewEngine,
        musicVolumeStateIndex = 3,
        sfxVolumeStateIndex = 3,
        onCycleMusicVolume = {},
        onCycleSfxVolume = {},
        onExitApp = {},
    )
}

@Composable
private fun HardModeLockedOverlay(
    currentHighScore: Int,
    pixelFont: FontFamily,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x99162E32))
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        RetroPixelPanel(
            modifier = Modifier
                .padding(horizontal = 28.dp)
                .widthIn(max = 360.dp)
                .fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .background(Color(0xFF706A60), RoundedCornerShape(4.dp))
                    .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
                    .padding(horizontal = 14.dp, vertical = 5.dp),
            ) {
                Text(
                    text = "HARD MODE LOCKED",
                    fontFamily = pixelFont,
                    fontSize = 20.sp,
                    color = Color.White,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Get a PB of ${FlappyGameEngine.HARD_MODE_UNLOCK_PB} or more to unlock Hard Mode!",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = FlappyDarkText,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .background(PanelInset, RoundedCornerShape(4.dp))
                    .border(2.dp, PanelBevelBottom, RoundedCornerShape(4.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(
                    text = "CURRENT PB: $currentHighScore / ${FlappyGameEngine.HARD_MODE_UNLOCK_PB}",
                    fontFamily = pixelFont,
                    fontSize = 16.sp,
                    color = AccentAmberText,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            RetroAccentButton(
                label = "GOT IT",
                pixelFont = pixelFont,
                backgroundColor = ArcadeGreen,
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview(name = "Main Menu + Skins Button", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun MainMenuSkinsButtonPreview() {
    val pixelFont = remember { FontFamily(Font(R.font.bit5x3)) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FlappySkyColor),
    ) {
        // Simple ground strip at bottom matching menu layout framing
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(132.dp)
                .background(FlappySandColor),
        )
        StartMenuOverlay(
            pixelFont = pixelFont,
            activeDeckTitle = "",
            activeDeckIsCustom = false,
            pendingEggCount = 2,
        )
        TopHudOverlay(
            phase = GamePhase.MENU,
            score = 0,
            highScore = 200,
            speedMultiplier = 1f,
            maxSpeedMultiplier = 1.7f,
            hardModeEnabled = false,
            isHardModeUnlocked = true,
            activeModifier = GameModifier.NONE,
            musicVolumeStateIndex = 3,
            sfxVolumeStateIndex = 3,
            pixelFont = pixelFont,
            onExitClick = {},
            onToggleHardMode = {},
            onLeaderboardClick = {},
            onFlashcardsClick = {},
            pendingEggCount = 2,
            onSkinsClick = {},
            onPauseClick = {},
            onResumeClick = {},
            onMusicVolumeClick = {},
            onSfxVolumeClick = {},
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 16.dp, start = 16.dp, end = 16.dp),
        )
    }
}
