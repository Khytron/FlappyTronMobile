package com.khytron.flappytron.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Matrix
import android.graphics.Paint as AndroidPaint
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.lerp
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
import com.khytron.flappytron.R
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

// Cohesive retro arcade palette built around the original FlappyTron sprites
private val FlappySkyColor = Color(0xFF4EC0CA)
private val FlappySandColor = Color(0xFFDED895)
private val FlappyDarkText = Color(0xFF2F241C)
private val FlappyPlaceholderText = Color(0x887A7A7A)
private val PanelParchment = Color(0xFFF5E8C3)
private val PanelInset = Color(0xFFE7D4A3)
private val PanelBevelBottom = Color(0xFFCBB47E)
private val PanelBorder = Color(0xFF3D2A1A)
private val PanelDropShadow = Color(0x551F140A)
private val ButtonWhiteTop = Color(0xFFFFFFFF)
private val ButtonWhiteBottom = Color(0xFFF0EFEA)
private val ButtonBevelTan = Color(0xFFD6BE8F)
private val ArcadeGold = Color(0xFFFFD447)
private val ArcadeSilver = Color(0xFFB8C2CC)
private val ArcadeBronze = Color(0xFFCD8545)
private val ArcadeAmber = Color(0xFFE59226)
private val ArcadeCoral = Color(0xFFE0533C)
private val ArcadeGreen = Color(0xFF1F9D38)
private val ArcadePurple = Color(0xFF7B4AC7)
private val SelfHighlightRow = Color(0xFFFFF4C2)

private data class BiomePalette(
    val skyColor: Color,
    val backgroundTint: Color,
    val pipeTint: Color,
    val groundTint: Color,
    val sandColor: Color,
)

private val BiomePalettes = arrayOf(
    // 0: Sunny Day (0..49)
    BiomePalette(
        skyColor = Color(0xFF4EC0CA),
        backgroundTint = Color(0xFFFFFFFF),
        pipeTint = Color(0xFFFFFFFF),
        groundTint = Color(0xFFFFFFFF),
        sandColor = Color(0xFFDED895),
    ),
    // 1: Golden Sunset (50..99, builds 40..50)
    BiomePalette(
        skyColor = Color(0xFFE67657),
        backgroundTint = Color(0xFFFFD0A6),
        pipeTint = Color(0xFFFFBA7A),
        groundTint = Color(0xFFF2B880),
        sandColor = Color(0xFFC99562),
    ),
    // 2: Cyber Neon Night (100..149, builds 90..100)
    BiomePalette(
        skyColor = Color(0xFF1A2247),
        backgroundTint = Color(0xFF6B84C7),
        pipeTint = Color(0xFF68F5EC),
        groundTint = Color(0xFF7282B0),
        sandColor = Color(0xFF3A4468),
    ),
    // 3: Frozen Winter (150..199, builds 140..150)
    BiomePalette(
        skyColor = Color(0xFFA8DCEB),
        backgroundTint = Color(0xFFEBF9FF),
        pipeTint = Color(0xFFA0E4FF),
        groundTint = Color(0xFFDDF3FF),
        sandColor = Color(0xFFC6E2EE),
    ),
    // 4: Volcanic Ember (200..249, builds 190..200)
    BiomePalette(
        skyColor = Color(0xFF4A1E2D),
        backgroundTint = Color(0xFFD97762),
        pipeTint = Color(0xFFFF785E),
        groundTint = Color(0xFFB86D62),
        sandColor = Color(0xFF6E3A36),
    ),
)

private class PixelSpriteAtlas(
    val background: ImageBitmap,
    val ground: ImageBitmap,
    val pipe: ImageBitmap,
    val pipeTop: ImageBitmap,
    val birdFrames: List<ImageBitmap>,
    val answerBox: ImageBitmap,
    val nightSpotlight: ImageBitmap,
)

private fun createNightSpotlightBitmap(): ImageBitmap {
    val dim = 256
    val bmp = Bitmap.createBitmap(dim, dim, Bitmap.Config.ARGB_8888)
    val c = AndroidCanvas(bmp)
    val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
            dim / 2f,
            dim / 2f,
            dim / 2f,
            intArrayOf(0x1208122B, 0x580A1430, 0xA8070E24.toInt()),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP,
        )
    }
    c.drawRect(0f, 0f, dim.toFloat(), dim.toFloat(), paint)
    return bmp.asImageBitmap()
}

@Composable
private fun rememberPixelSpriteAtlas(): PixelSpriteAtlas {
    val context = LocalContext.current
    return remember(context) {
        val res = context.resources
        val opts = BitmapFactory.Options().apply { inScaled = false }
        fun decode(id: Int): Bitmap = BitmapFactory.decodeResource(res, id, opts)

        val pipeBitmap = decode(R.drawable.pipe)
        val flipMatrix = Matrix().apply { postScale(1f, -1f) }
        val pipeTopBitmap = Bitmap.createBitmap(
            pipeBitmap,
            0,
            0,
            pipeBitmap.width,
            pipeBitmap.height,
            flipMatrix,
            false,
        )

        PixelSpriteAtlas(
            background = decode(R.drawable.bg_sky).asImageBitmap(),
            ground = decode(R.drawable.ground_tile).asImageBitmap(),
            pipe = pipeBitmap.asImageBitmap(),
            pipeTop = pipeTopBitmap.asImageBitmap(),
            birdFrames = listOf(
                decode(R.drawable.bird_01).asImageBitmap(),
                decode(R.drawable.bird_02).asImageBitmap(),
                decode(R.drawable.bird_03).asImageBitmap(),
            ),
            answerBox = decode(R.drawable.answer_box).asImageBitmap(),
            nightSpotlight = createNightSpotlightBitmap(),
        )
    }
}

@Composable
fun FlappyTronScreen(
    engine: FlappyGameEngine,
    volumeStateIndex: Int,
    currentPlayerId: String = "",
    savedPlayerName: String = "",
    leaderboardRepository: LeaderboardRepository? = null,
    onCycleVolume: () -> Unit,
    onExitApp: () -> Unit,
    onPhaseChanged: (GamePhase) -> Unit = {},
) {
    val sprites = rememberPixelSpriteAtlas()
    val pixelFont = remember { FontFamily(Font(R.font.bit5x3)) }
    val coroutineScope = rememberCoroutineScope()

    var frameTick by remember { mutableLongStateOf(0L) }
    var observedPhase by remember { mutableStateOf(engine.phase) }
    var observedScore by remember { mutableIntStateOf(engine.score) }
    var observedHighScore by remember { mutableIntStateOf(engine.highScore) }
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

    // Global Leaderboard & PB Upload modal states
    var showLeaderboardDialog by remember { mutableStateOf(false) }
    var showUploadDialog by remember { mutableStateOf(false) }
    var hasUploadedCurrentPb by remember { mutableStateOf(false) }
    var leaderboardLoading by remember { mutableStateOf(false) }
    var leaderboardData by remember { mutableStateOf<LeaderboardFetchResult?>(null) }
    var uploadPlayerName by remember { mutableStateOf(LeaderboardRepository.sanitizePlayerName(savedPlayerName)) }
    var uploadSubmitting by remember { mutableStateOf(false) }
    var uploadError by remember { mutableStateOf<String?>(null) }

    fun refreshLeaderboard() {
        val repo = leaderboardRepository ?: return
        leaderboardLoading = true
        coroutineScope.launch {
            leaderboardData = repo.fetchTopScores()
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
            onPhaseChanged(engine.phase)
        }
        if (observedScore != engine.score) observedScore = engine.score
        if (observedHighScore != engine.highScore) observedHighScore = engine.highScore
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
    }

    LaunchedEffect(engine) {
        var lastFrameNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos != 0L) {
                    val deltaSec = (frameNanos - lastFrameNanos) / 1_000_000_000f
                    engine.update(deltaSec)
                }
                lastFrameNanos = frameNanos
                frameTick = frameNanos
                syncObservedState()
            }
        }
    }

    val safeTopInsets = WindowInsets.statusBars.union(WindowInsets.displayCutout)
    val anyModalOpen = showLeaderboardDialog || showUploadDialog

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FlappySkyColor),
    ) {
        // Isolated game canvas composable so HUD/score changes NEVER recompose Canvas or pointerInput
        FlappyWorldCanvas(
            engine = engine,
            sprites = sprites,
            frameTickProvider = { frameTick },
            anyModalOpen = anyModalOpen,
            onGameStartedFromMenu = { syncObservedState() },
        )

        // Start Menu visual overlay (below TopHudOverlay so top-left buttons always win taps)
        if (observedPhase == GamePhase.MENU) {
            StartMenuOverlay(pixelFont = pixelFont)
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
            activeModifier = observedModifier,
            volumeStateIndex = volumeStateIndex,
            pixelFont = pixelFont,
            onExitClick = onExitApp,
            onLeaderboardClick = {
                showLeaderboardDialog = true
                refreshLeaderboard()
            },
            onPauseClick = {
                engine.pauseGame()
                syncObservedState()
            },
            onResumeClick = {
                engine.resumeGame()
                syncObservedState()
            },
            onVolumeClick = onCycleVolume,
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(safeTopInsets)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        )

        // Phase overlays
        when (observedPhase) {
            GamePhase.PAUSED -> {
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

            GamePhase.QUIZ -> {
                val question = engine.currentQuestion
                if (question != null) {
                    QuizOverlay(
                        questionText = question.prompt,
                        answerText = quizInputText,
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
                GameOverOverlay(
                    score = observedScore,
                    highScore = observedHighScore,
                    isNewHighScore = engine.isNewHighScore,
                    hasUploadedPb = hasUploadedCurrentPb,
                    revealedAnswer = engine.lastRevealedAnswer,
                    pixelFont = pixelFont,
                    onUploadPbClick = {
                        uploadError = null
                        showUploadDialog = true
                    },
                    onLeaderboardClick = {
                        showLeaderboardDialog = true
                        refreshLeaderboard()
                    },
                    onMainMenuClick = {
                        engine.returnToMenu()
                        syncObservedState()
                    },
                    onExitClick = onExitApp,
                )
            }

            GamePhase.MENU,
            GamePhase.PLAYING -> Unit
        }

        // Upload Personal Best modal
        if (showUploadDialog) {
            UploadScoreOverlay(
                score = observedHighScore,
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
                    if (repo == null) {
                        uploadError = "Leaderboard unavailable."
                    } else if (!LeaderboardRepository.isValidPlayerName(uploadPlayerName)) {
                        uploadError = "Use 1–15 letters or numbers only."
                    } else {
                        uploadSubmitting = true
                        uploadError = null
                        coroutineScope.launch {
                            val result = repo.uploadPersonalBest(uploadPlayerName, observedHighScore)
                            uploadSubmitting = false
                            result.onSuccess { fetched ->
                                hasUploadedCurrentPb = true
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

        // Global Leaderboard modal
        if (showLeaderboardDialog) {
            LeaderboardOverlay(
                fetchResult = leaderboardData,
                isLoading = leaderboardLoading,
                currentPlayerId = currentPlayerId,
                pixelFont = pixelFont,
                onRefresh = { refreshLeaderboard() },
                onClose = { showLeaderboardDialog = false },
            )
        }
    }
}

@Composable
private fun FlappyWorldCanvas(
    engine: FlappyGameEngine,
    sprites: PixelSpriteAtlas,
    frameTickProvider: () -> Long,
    anyModalOpen: Boolean,
    onGameStartedFromMenu: () -> Unit,
) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(engine, anyModalOpen) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        if (anyModalOpen) continue
                        val anyDown = event.changes.any { it.changedToDown() && !it.isConsumed }
                        if (anyDown) {
                            when (engine.phase) {
                                GamePhase.MENU -> {
                                    engine.startGame(withInitialFlap = true)
                                    onGameStartedFromMenu()
                                }

                                GamePhase.PLAYING -> {
                                    engine.flap()
                                }

                                else -> Unit
                            }
                        }
                    }
                }
            },
    ) {
        val tick = frameTickProvider()
        val aspect = if (size.height > 0f) size.width / size.height else 0.5625f
        engine.updateViewport(aspect)
        drawFlappyWorld(
            engine = engine,
            sprites = sprites,
            frameNanos = tick,
        )
    }
}

private fun DrawScope.drawFlappyWorld(
    engine: FlappyGameEngine,
    sprites: PixelSpriteAtlas,
    frameNanos: Long,
) {
    val worldWidth = engine.worldWidth
    val ppu = size.width / worldWidth

    val centerX = size.width / 2f
    val centerY = size.height / 2f

    fun worldToScreenX(wx: Float): Float = centerX + wx * ppu
    fun worldToScreenY(wy: Float): Float = centerY - wy * ppu

    // Smoothly interpolate biome palette across pipes 40..50, 90..100, 140..150, etc.
    val curBiomeIdx = engine.currentBiomeIndex
    val nextBiomeIdx = engine.nextBiomeIndex
    val blend = engine.biomeBlendFraction
    val curPal = BiomePalettes[curBiomeIdx]
    val nextPal = BiomePalettes[nextBiomeIdx]

    val skyColor = if (blend > 0f) lerp(curPal.skyColor, nextPal.skyColor, blend) else curPal.skyColor
    val bgTintColor = if (blend > 0f) lerp(curPal.backgroundTint, nextPal.backgroundTint, blend) else curPal.backgroundTint
    val pipeTintColor = if (blend > 0f) lerp(curPal.pipeTint, nextPal.pipeTint, blend) else curPal.pipeTint
    val groundTintColor = if (blend > 0f) lerp(curPal.groundTint, nextPal.groundTint, blend) else curPal.groundTint
    val sandColor = if (blend > 0f) lerp(curPal.sandColor, nextPal.sandColor, blend) else curPal.sandColor

    val bgFilter = if (bgTintColor == Color.White) null else ColorFilter.tint(bgTintColor, BlendMode.Modulate)
    val pipeFilter = if (pipeTintColor == Color.White) null else ColorFilter.tint(pipeTintColor, BlendMode.Modulate)
    val groundFilter = if (groundTintColor == Color.White) null else ColorFilter.tint(groundTintColor, BlendMode.Modulate)

    val clock = engine.modeClockSeconds

    // 1. Sky fill
    drawRect(color = skyColor, size = size)

    // 1b. Subtle biome atmosphere in the sky (zero allocations!)
    fun biomeWeight(targetIdx: Int): Float = when {
        curBiomeIdx == targetIdx -> 1f - blend
        nextBiomeIdx == targetIdx -> blend
        else -> 0f
    }

    // Sunset glowing sun disc
    val sunsetW = biomeWeight(1)
    if (sunsetW > 0.02f) {
        drawCircle(
            color = Color(0xFFFFE082).copy(alpha = 0.72f * sunsetW),
            radius = size.minDimension * 0.14f,
            center = Offset(size.width * 0.74f, size.height * 0.34f),
        )
    }

    // Cyber Night twinkling pixel stars
    val nightW = biomeWeight(2)
    if (nightW > 0.02f) {
        for (s in 0 until 14) {
            val sx = ((s * 97 + 23) % 100) / 100f * size.width
            val sy = ((s * 53 + 11) % 45) / 100f * size.height
            val twinkle = 0.45f + 0.55f * (0.5f + 0.5f * kotlin.math.sin(clock * 2.4f + s * 1.3f))
            drawRect(
                color = Color.White.copy(alpha = twinkle * nightW),
                topLeft = Offset(sx, sy),
                size = Size(5f, 5f),
            )
        }
    }

    // Frozen Winter drifting pixel snowflakes
    val winterW = biomeWeight(3)
    if (winterW > 0.02f) {
        val snowColor = Color.White.copy(alpha = 0.8f * winterW)
        for (f in 0 until 14) {
            val fx = (size.width - ((clock * (55f + f * 7f) + f * 131f) % (size.width + 20f)))
            val fy = ((clock * (38f + f * 5f) + f * 89f) % (size.height * 0.72f))
            drawRect(color = snowColor, topLeft = Offset(fx, fy), size = Size(6f, 6f))
        }
    }

    // Volcanic Ember rising glowing sparks
    val emberW = biomeWeight(4)
    if (emberW > 0.02f) {
        val emberColor = Color(0xFFFFAB40).copy(alpha = 0.85f * emberW)
        for (e in 0 until 12) {
            val ex = ((e * 83 + 19) % 100) / 100f * size.width + kotlin.math.sin(clock * 2f + e) * 18f
            val ey = size.height * 0.75f - ((clock * (65f + e * 9f) + e * 97f) % (size.height * 0.70f))
            drawRect(color = emberColor, topLeft = Offset(ex, ey), size = Size(6f, 6f))
        }
    }

    // 2. Seamless horizontally-tiled parallax background
    val bgWorldHeight = 10.6667f
    val bgWorldWidth = bgWorldHeight * (sprites.background.width.toFloat() / sprites.background.height.toFloat())
    val bgPixelW = (bgWorldWidth * ppu).roundToInt().coerceAtLeast(1)
    val bgPixelH = (bgWorldHeight * ppu).roundToInt().coerceAtLeast(1)
    val bgTopY = worldToScreenY(bgWorldHeight / 2f).roundToInt()
    val bgScrollPx = ((engine.backgroundScrollOffset * bgPixelW) % bgPixelW).roundToInt()

    var bx = -bgScrollPx
    while (bx < size.width) {
        drawImage(
            image = sprites.background,
            dstOffset = IntOffset(bx, bgTopY),
            dstSize = IntSize(bgPixelW + 1, bgPixelH),
            colorFilter = bgFilter,
            filterQuality = FilterQuality.None,
        )
        bx += bgPixelW
    }

    // 3. Pipes clipped strictly above the ground surface
    val groundTopScreenY = worldToScreenY(FlappyGameEngine.GROUND_TOP_Y)
    val pipePixelW = (FlappyGameEngine.PIPE_WIDTH * ppu).roundToInt().coerceAtLeast(1)
    val pipePixelH = (FlappyGameEngine.PIPE_SPRITE_HEIGHT * ppu).roundToInt().coerceAtLeast(1)
    val pipeSrcW = sprites.pipe.width
    val pipeSrcH = sprites.pipe.height
    val shaftSrcOffset = IntOffset(0, 24)
    val shaftSrcSize = IntSize(pipeSrcW, pipeSrcH - 32)

    val pipes = engine.pipes
    val isGhostMode = engine.activeModifier == GameModifier.GHOST_PIPES

    clipRect(left = 0f, top = 0f, right = size.width, bottom = groundTopScreenY) {
        for (i in 0 until pipes.size) {
            val pipe = pipes[i]
            val pipeAlpha = if (isGhostMode) {
                0.24f + 0.76f * (0.5f + 0.5f * kotlin.math.sin(clock * 3.4f + pipe.ghostPhase))
            } else {
                1.0f
            }
            val leftPx = (worldToScreenX(pipe.x) - pipePixelW / 2f).roundToInt()

            val bottomTopPx = worldToScreenY(pipe.bottomPipeTopY).roundToInt()
            drawImage(
                image = sprites.pipe,
                dstOffset = IntOffset(leftPx, bottomTopPx),
                dstSize = IntSize(pipePixelW, pipePixelH),
                alpha = pipeAlpha,
                colorFilter = pipeFilter,
                filterQuality = FilterQuality.None,
            )
            val bottomSpriteEnd = bottomTopPx + pipePixelH
            if (bottomSpriteEnd < groundTopScreenY) {
                val extraH = ceil(groundTopScreenY - bottomSpriteEnd).toInt() + 2
                drawImage(
                    image = sprites.pipe,
                    srcOffset = shaftSrcOffset,
                    srcSize = shaftSrcSize,
                    dstOffset = IntOffset(leftPx, bottomSpriteEnd - 2),
                    dstSize = IntSize(pipePixelW, extraH),
                    alpha = pipeAlpha,
                    colorFilter = pipeFilter,
                    filterQuality = FilterQuality.None,
                )
            }

            val topBottomPx = worldToScreenY(pipe.topPipeBottomY).roundToInt()
            val topSpriteTopPx = topBottomPx - pipePixelH
            drawImage(
                image = sprites.pipeTop,
                dstOffset = IntOffset(leftPx, topSpriteTopPx),
                dstSize = IntSize(pipePixelW, pipePixelH),
                alpha = pipeAlpha,
                colorFilter = pipeFilter,
                filterQuality = FilterQuality.None,
            )
            if (topSpriteTopPx > 0) {
                drawImage(
                    image = sprites.pipe,
                    srcOffset = shaftSrcOffset,
                    srcSize = shaftSrcSize,
                    dstOffset = IntOffset(leftPx, 0),
                    dstSize = IntSize(pipePixelW, topSpriteTopPx + 2),
                    alpha = pipeAlpha,
                    colorFilter = pipeFilter,
                    filterQuality = FilterQuality.None,
                )
            }
        }
    }

    // Animated wind streaks during WIND_GUST
    if (engine.activeModifier == GameModifier.WIND_GUST) {
        val windForce = engine.currentWindForce
        val streakTiltY = -windForce * 5.5f
        val windColor = Color(0x66FFFFFF)
        val streakLen = size.width * 0.16f
        for (i in 0 until 7) {
            val speedOffset = (clock * (340f + i * 35f) + i * 197f) % (size.width + streakLen)
            val sx = size.width - speedOffset
            val sy = size.height * (0.14f + i * 0.10f)
            drawLine(
                color = windColor,
                start = Offset(sx, sy),
                end = Offset(sx + streakLen, sy + streakTiltY),
                strokeWidth = 3f,
            )
        }
    }

    // 4. Ground strip + sand extension
    val groundWorldH = 2.0f
    val groundWorldW = groundWorldH * (sprites.ground.width.toFloat() / sprites.ground.height.toFloat())
    val groundPixelW = (groundWorldW * ppu).roundToInt().coerceAtLeast(1)
    val groundPixelH = (groundWorldH * ppu).roundToInt().coerceAtLeast(1)
    val groundTopInt = floor(groundTopScreenY).toInt()

    drawRect(
        color = sandColor,
        topLeft = Offset(0f, groundTopScreenY + groundPixelH * 0.5f),
        size = Size(size.width, (size.height - groundTopScreenY).coerceAtLeast(0f)),
    )

    val groundScrollPx = ((engine.groundScrollOffset * groundPixelW) % groundPixelW).roundToInt()
    var gx = -groundScrollPx
    while (gx < size.width) {
        drawImage(
            image = sprites.ground,
            dstOffset = IntOffset(gx, groundTopInt),
            dstSize = IntSize(groundPixelW + 1, groundPixelH),
            colorFilter = groundFilter,
            filterQuality = FilterQuality.None,
        )
        gx += groundPixelW
    }

    // Trampoline highlight rim on top of ground during BOUNCY_FLOOR
    if (engine.activeModifier == GameModifier.BOUNCY_FLOOR) {
        val pulse = 0.65f + 0.35f * (0.5f + 0.5f * kotlin.math.sin(clock * 8f))
        drawRect(
            color = ArcadeGold.copy(alpha = pulse),
            topLeft = Offset(0f, groundTopScreenY - 4f),
            size = Size(size.width, 10f),
        )
    }

    // 5. Night Flight spotlight using pre-baked bitmap (ZERO per-frame shader allocations!)
    val birdCenterScreen = Offset(worldToScreenX(engine.birdX), worldToScreenY(engine.birdY))
    if (engine.activeModifier == GameModifier.NIGHT_MODE) {
        val spotDiameter = (size.minDimension * 1.16f).roundToInt().coerceAtLeast(1)
        val spotLeft = (birdCenterScreen.x - spotDiameter / 2f).roundToInt()
        val spotTop = (birdCenterScreen.y - spotDiameter / 2f).roundToInt()
        val outerDark = Color(0xA8070E24)
        // Fill outer areas outside spotlight square
        if (spotTop > 0) {
            drawRect(outerDark, Offset.Zero, Size(size.width, spotTop.toFloat()))
        }
        val spotBottom = spotTop + spotDiameter
        if (spotBottom < size.height) {
            drawRect(outerDark, Offset(0f, spotBottom.toFloat()), Size(size.width, size.height - spotBottom))
        }
        if (spotLeft > 0) {
            drawRect(outerDark, Offset(0f, spotTop.toFloat()), Size(spotLeft.toFloat(), spotDiameter.toFloat()))
        }
        val spotRight = spotLeft + spotDiameter
        if (spotRight < size.width) {
            drawRect(outerDark, Offset(spotRight.toFloat(), spotTop.toFloat()), Size(size.width - spotRight, spotDiameter.toFloat()))
        }
        drawImage(
            image = sprites.nightSpotlight,
            dstOffset = IntOffset(spotLeft, spotTop),
            dstSize = IntSize(spotDiameter, spotDiameter),
        )
    }

    // 6. Bird sprite (supports Tiny Bird, Giant Bird, and 2X Score golden aura)
    val birdScale = engine.effectiveBirdScale
    val birdW = (FlappyGameEngine.BIRD_WIDTH * birdScale * ppu).roundToInt().coerceAtLeast(1)
    val birdH = (FlappyGameEngine.BIRD_HEIGHT * birdScale * ppu).roundToInt().coerceAtLeast(1)
    val birdLeft = (birdCenterScreen.x - birdW / 2f).roundToInt()
    val birdTop = (birdCenterScreen.y - birdH / 2f).roundToInt()

    if (engine.activeModifier == GameModifier.DOUBLE_POINTS) {
        val auraPulse = 1.0f + 0.14f * kotlin.math.sin(clock * 7f)
        drawCircle(
            color = ArcadeGold.copy(alpha = 0.35f),
            radius = birdW * 0.72f * auraPulse,
            center = birdCenterScreen,
        )
    }

    val birdAlpha = if (engine.immune) {
        val blinkPhase = ((frameNanos / 80_000_000L) % 2L) == 0L
        if (blinkPhase) 0.45f else 1.0f
    } else {
        1.0f
    }

    drawImage(
        image = sprites.birdFrames[engine.wingFrameIndex.coerceIn(0, sprites.birdFrames.lastIndex)],
        dstOffset = IntOffset(birdLeft, birdTop),
        dstSize = IntSize(birdW, birdH),
        alpha = birdAlpha,
        filterQuality = FilterQuality.None,
    )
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
                    color = PanelBorder,
                    style = Stroke(width = w * 0.08f, join = StrokeJoin.Miter),
                )
                drawRect(
                    color = PanelBorder,
                    topLeft = Offset(w * 0.44f, h * 0.34f),
                    size = Size(w * 0.12f, h * 0.28f),
                )
                drawRect(
                    color = PanelBorder,
                    topLeft = Offset(w * 0.44f, h * 0.68f),
                    size = Size(w * 0.12f, h * 0.11f),
                )
            }

            Box(
                modifier = Modifier
                    .background(Color(0xBB2F241C), RoundedCornerShape(6.dp))
                    .border(2.dp, ArcadeGold, RoundedCornerShape(6.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Text(
                    text = upcomingModifier.displayName,
                    fontFamily = pixelFont,
                    fontSize = 16.sp,
                    color = ArcadeGold,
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
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 148.dp),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(140)) + scaleIn(
                initialScale = 0.72f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = 550f),
            ),
            exit = fadeOut(tween(240)) + scaleOut(targetScale = 1.08f, animationSpec = tween(240)),
        ) {
            val accentColor = if (bannerText.contains("NORMAL")) ArcadeGreen else ArcadeGold
            Box(
                modifier = Modifier
                    .alpha(0.88f)
                    .background(Color(0x992F241C), RoundedCornerShape(8.dp))
                    .border(2.dp, accentColor, RoundedCornerShape(8.dp))
                    .padding(horizontal = 18.dp, vertical = 8.dp),
            ) {
                PixelShadowText(
                    text = bannerText,
                    fontFamily = pixelFont,
                    fontSize = 28.sp,
                    color = accentColor,
                    shadowColor = PanelBorder,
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
    activeModifier: GameModifier,
    volumeStateIndex: Int,
    pixelFont: FontFamily,
    onExitClick: () -> Unit,
    onLeaderboardClick: () -> Unit,
    onPauseClick: () -> Unit,
    onResumeClick: () -> Unit,
    onVolumeClick: () -> Unit,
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
        // Left column: unified retro square buttons (Exit/Pause/Resume -> Volume -> Trophy)
        Column(
            modifier = Modifier.align(Alignment.TopStart),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when (phase) {
                GamePhase.MENU -> {
                    PixelExitIconButton(
                        size = 44.dp,
                        onClick = onExitClick,
                    )
                }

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

            PixelVolumeIconButton(
                volumeStateIndex = volumeStateIndex,
                size = 44.dp,
                onClick = onVolumeClick,
            )

            if (phase == GamePhase.MENU) {
                PixelTrophyIconButton(
                    size = 44.dp,
                    onClick = onLeaderboardClick,
                )
            }
        }

        // Center: Retro framed score badge + speed pill + active game mode pill (no counter)
        Column(
            modifier = Modifier.align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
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

            if (phase == GamePhase.PLAYING && speedMultiplier > 1.05f) {
                val speedLabel = if (speedMultiplier >= FlappyGameEngine.MAX_SPEED_MULTIPLIER - 0.01f) {
                    "SPD 1.6X MAX"
                } else {
                    String.format(Locale.US, "SPD %.2fX", speedMultiplier)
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

        // Right: Framed retro High Score box
        RetroHudBadge(
            modifier = Modifier.align(Alignment.TopEnd),
            horizontalPadding = 10.dp,
            verticalPadding = 5.dp,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "BEST",
                    fontFamily = pixelFont,
                    fontSize = 13.sp,
                    color = ArcadeAmber,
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
    }
}

@Composable
private fun StartMenuOverlay(
    pixelFont: FontFamily,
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
                .padding(top = 108.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PixelShadowText(
                text = "FLAPPYTRON",
                fontFamily = pixelFont,
                fontSize = 46.sp,
                color = ArcadeGold,
                shadowColor = PanelBorder,
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 112.dp)
                .alpha(promptAlpha),
        ) {
            RetroHudBadge(horizontalPadding = 18.dp, verticalPadding = 8.dp) {
                Text(
                    text = "TAP ANYWHERE TO PLAY",
                    fontFamily = pixelFont,
                    fontSize = 20.sp,
                    color = FlappyDarkText,
                    textAlign = TextAlign.Center,
                )
            }
        }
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
    hintsRemaining: Int,
    isHintUnlocked: Boolean,
    onAnswerChange: (String) -> Unit,
    onHintClick: () -> Unit,
    onSubmit: () -> Unit,
    sprites: PixelSpriteAtlas,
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
                    color = ArcadeGreen,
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
                    Image(
                        bitmap = sprites.answerBox,
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        filterQuality = FilterQuality.None,
                        modifier = Modifier.fillMaxSize(),
                    )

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
                val canOpenHint = isHintUnlocked || hintsRemaining > 0
                val hintLabel = when {
                    isHintUnlocked -> "VIEW HINT"
                    hintsRemaining > 0 -> "HINT ($hintsRemaining)"
                    else -> "NO HINTS"
                }
                val hintBg = when {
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
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .background(PanelParchment, RoundedCornerShape(4.dp))
                    .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
                    .padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "GET READY!",
                    fontFamily = pixelFont,
                    fontSize = 22.sp,
                    color = ArcadeGreen,
                )
            }

            PixelShadowText(
                text = digit.toString(),
                fontFamily = pixelFont,
                fontSize = 132.sp,
                color = ArcadeGold,
                shadowColor = PanelBorder,
            )
        }
    }
}

@Composable
private fun GameOverOverlay(
    score: Int,
    highScore: Int,
    isNewHighScore: Boolean,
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
                shadowColor = PanelBorder,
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
                                color = ArcadeAmber,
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
                            color = ArcadeAmber,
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

                // Upload PB button whenever the player beats their personal best
                if (isNewHighScore && highScore > 0) {
                    Spacer(modifier = Modifier.height(14.dp))
                    RetroAccentButton(
                        label = if (hasUploadedPb) "PB UPLOADED!" else "UPLOAD PB",
                        pixelFont = pixelFont,
                        backgroundColor = if (hasUploadedPb) ArcadeGreen else ArcadeAmber,
                        onClick = if (hasUploadedPb) onLeaderboardClick else onUploadPbClick,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // Main Menu + Leaderboard Trophy + Matching Exit icon
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RetroTextButton(
                    label = "MENU",
                    pixelFont = pixelFont,
                    width = 148.dp,
                    height = 68.dp,
                    onClick = onMainMenuClick,
                )
                PixelTrophyIconButton(
                    size = 68.dp,
                    onClick = onLeaderboardClick,
                )
                PixelExitIconButton(
                    size = 68.dp,
                    onClick = onExitClick,
                )
            }
        }
    }
}

@Composable
private fun UploadScoreOverlay(
    score: Int,
    playerName: String,
    isSubmitting: Boolean,
    errorMessage: String?,
    sprites: PixelSpriteAtlas,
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
                    .background(ArcadeAmber, RoundedCornerShape(4.dp))
                    .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
                    .padding(horizontal = 14.dp, vertical = 5.dp),
            ) {
                Text(
                    text = "NEW PERSONAL BEST!",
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
                text = "Letters & numbers only (max 15). Replaces your old PB.",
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
                Image(
                    bitmap = sprites.answerBox,
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    filterQuality = FilterQuality.None,
                    modifier = Modifier.fillMaxSize(),
                )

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
    currentPlayerId: String,
    pixelFont: FontFamily,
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
                    .background(ArcadeAmber, RoundedCornerShape(4.dp))
                    .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
                    .padding(horizontal = 16.dp, vertical = 5.dp),
            ) {
                Text(
                    text = "GLOBAL LEADERBOARD",
                    fontFamily = pixelFont,
                    fontSize = 22.sp,
                    color = Color.White,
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

            Spacer(modifier = Modifier.height(12.dp))

            val entries = fetchResult?.entries.orEmpty()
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

            Spacer(modifier = Modifier.height(14.dp))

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
                color = FlappyDarkText,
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
            color = ArcadeGreen,
        )
    }
}

@Composable
private fun RetroAccentButton(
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
private fun RetroSquareIconButton(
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
private fun PixelVolumeIconButton(
    volumeStateIndex: Int,
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val level = volumeStateIndex.coerceIn(0, 3)
    RetroSquareIconButton(
        size = size,
        contentDescription = "Volume",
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
private fun PixelTrophyIconButton(
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
        drawRect(PanelBorder, topLeft = Offset(2.4f * u, 7.8f * u), size = Size(5.2f * u, 1.4f * u))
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
                color = ArcadeGreen,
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
            color = ArcadeAmber,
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
private fun RetroPixelPanel(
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
        volumeStateIndex = 3,
        onCycleVolume = {},
        onExitApp = {},
    )
}
