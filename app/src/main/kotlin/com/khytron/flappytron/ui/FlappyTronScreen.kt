package com.khytron.flappytron.ui

import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khytron.flappytron.R
import com.khytron.flappytron.game.FlappyGameEngine
import com.khytron.flappytron.game.GamePhase
import java.util.Locale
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
private val ArcadeGold = Color(0xFFFFD447)
private val ArcadeAmber = Color(0xFFE59226)
private val ArcadeCoral = Color(0xFFE0533C)
private val ArcadeGreen = Color(0xFF3E9C35)

private class PixelSpriteAtlas(
    val background: ImageBitmap,
    val ground: ImageBitmap,
    val pipe: ImageBitmap,
    val birdFrames: List<ImageBitmap>,
    val playButton: ImageBitmap,
    val quitButton: ImageBitmap,
    val pauseButton: ImageBitmap,
    val resumeButton: ImageBitmap,
    val submitButton: ImageBitmap,
    val answerBox: ImageBitmap,
    val volumeButtons: List<ImageBitmap>,
)

@Composable
private fun rememberPixelSpriteAtlas(): PixelSpriteAtlas {
    val context = LocalContext.current
    return remember(context) {
        val res = context.resources
        val opts = BitmapFactory.Options().apply { inScaled = false }
        fun load(id: Int): ImageBitmap = BitmapFactory.decodeResource(res, id, opts).asImageBitmap()

        PixelSpriteAtlas(
            background = load(R.drawable.bg_sky),
            ground = load(R.drawable.ground_tile),
            pipe = load(R.drawable.pipe),
            birdFrames = listOf(
                load(R.drawable.bird_01),
                load(R.drawable.bird_02),
                load(R.drawable.bird_03),
            ),
            playButton = load(R.drawable.btn_play),
            quitButton = load(R.drawable.btn_quit),
            pauseButton = load(R.drawable.btn_pause),
            resumeButton = load(R.drawable.btn_resume),
            submitButton = load(R.drawable.btn_submit),
            answerBox = load(R.drawable.answer_box),
            volumeButtons = listOf(
                load(R.drawable.btn_volume_0),
                load(R.drawable.btn_volume_1),
                load(R.drawable.btn_volume_2),
                load(R.drawable.btn_volume_3),
            ),
        )
    }
}

@Composable
fun FlappyTronScreen(
    engine: FlappyGameEngine,
    volumeStateIndex: Int,
    onCycleVolume: () -> Unit,
    onExitApp: () -> Unit,
    onPhaseChanged: (GamePhase) -> Unit = {},
) {
    val sprites = rememberPixelSpriteAtlas()
    val pixelFont = remember { FontFamily(Font(R.font.bit5x3)) }

    var frameTick by remember { mutableLongStateOf(0L) }
    var observedPhase by remember { mutableStateOf(engine.phase) }
    var observedScore by remember { mutableIntStateOf(engine.score) }
    var observedHighScore by remember { mutableIntStateOf(engine.highScore) }
    var observedCountdown by remember { mutableIntStateOf(engine.countdownDigit) }
    var observedSpeedMultiplier by remember { mutableFloatStateOf(engine.speedMultiplier) }
    var observedBannerText by remember { mutableStateOf(engine.statusBannerText) }
    var quizInputText by remember { mutableStateOf("") }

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

                if (observedPhase != engine.phase) {
                    observedPhase = engine.phase
                    if (engine.phase == GamePhase.QUIZ) {
                        quizInputText = ""
                    }
                    onPhaseChanged(engine.phase)
                }
                if (observedScore != engine.score) {
                    observedScore = engine.score
                }
                if (observedHighScore != engine.highScore) {
                    observedHighScore = engine.highScore
                }
                if (observedCountdown != engine.countdownDigit) {
                    observedCountdown = engine.countdownDigit
                }
                val newMult = engine.speedMultiplier
                if (kotlin.math.abs(observedSpeedMultiplier - newMult) > 0.01f) {
                    observedSpeedMultiplier = newMult
                }
                if (observedBannerText != engine.statusBannerText) {
                    observedBannerText = engine.statusBannerText
                }
            }
        }
    }

    val safeTopInsets = WindowInsets.statusBars.union(WindowInsets.displayCutout)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FlappySkyColor),
    ) {
        // Full-screen game canvas with immediate finger-down flap input
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(engine) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            if (engine.phase == GamePhase.PLAYING) {
                                val anyDown = event.changes.any { it.changedToDown() && !it.isConsumed }
                                if (anyDown) {
                                    engine.flap()
                                }
                            }
                        }
                    }
                },
        ) {
            val tick = frameTick
            val aspect = if (size.height > 0f) size.width / size.height else 0.5625f
            engine.updateViewport(aspect)
            drawFlappyWorld(
                engine = engine,
                sprites = sprites,
                frameNanos = tick,
            )
        }

        // Top HUD bar (Controls left, Score + Speed center, High Score box right)
        TopHudOverlay(
            phase = observedPhase,
            score = observedScore,
            highScore = observedHighScore,
            speedMultiplier = observedSpeedMultiplier,
            statusBannerText = observedBannerText,
            volumeStateIndex = volumeStateIndex,
            sprites = sprites,
            pixelFont = pixelFont,
            onPauseClick = {
                engine.pauseGame()
                observedPhase = engine.phase
                onPhaseChanged(engine.phase)
            },
            onResumeClick = {
                engine.resumeGame()
                observedPhase = engine.phase
                onPhaseChanged(engine.phase)
            },
            onVolumeClick = onCycleVolume,
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(safeTopInsets)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        )

        // Phase-specific overlays
        when (observedPhase) {
            GamePhase.MENU -> {
                StartMenuOverlay(
                    sprites = sprites,
                    pixelFont = pixelFont,
                    onPlayClick = {
                        engine.startGame()
                        observedPhase = engine.phase
                        observedScore = engine.score
                        observedSpeedMultiplier = engine.speedMultiplier
                        observedBannerText = engine.statusBannerText
                        onPhaseChanged(engine.phase)
                    },
                    onExitClick = onExitApp,
                )
            }

            GamePhase.PAUSED -> {
                PausedOverlay(
                    score = observedScore,
                    highScore = observedHighScore,
                    sprites = sprites,
                    pixelFont = pixelFont,
                    onResumeClick = {
                        engine.resumeGame()
                        observedPhase = engine.phase
                        onPhaseChanged(engine.phase)
                    },
                )
            }

            GamePhase.QUIZ -> {
                val question = engine.currentQuestion
                if (question != null) {
                    QuizOverlay(
                        questionText = question.prompt,
                        answerText = quizInputText,
                        onAnswerChange = { quizInputText = it },
                        onSubmit = {
                            engine.submitQuizAnswer(quizInputText)
                            observedPhase = engine.phase
                            observedHighScore = engine.highScore
                            observedCountdown = engine.countdownDigit
                            onPhaseChanged(engine.phase)
                        },
                        sprites = sprites,
                        pixelFont = pixelFont,
                    )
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
                    revealedAnswer = engine.lastRevealedAnswer,
                    sprites = sprites,
                    pixelFont = pixelFont,
                    onPlayClick = {
                        engine.startGame()
                        observedPhase = engine.phase
                        observedScore = engine.score
                        observedSpeedMultiplier = engine.speedMultiplier
                        observedBannerText = engine.statusBannerText
                        onPhaseChanged(engine.phase)
                    },
                    onExitClick = onExitApp,
                )
            }

            GamePhase.PLAYING -> Unit
        }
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

    // 1. Solid cyan sky fill
    drawRect(color = FlappySkyColor, size = size)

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

    clipRect(left = 0f, top = 0f, right = size.width, bottom = groundTopScreenY) {
        for (pipe in engine.pipes) {
            val leftPx = (worldToScreenX(pipe.x) - pipePixelW / 2f).roundToInt()

            val bottomTopPx = worldToScreenY(pipe.bottomPipeTopY).roundToInt()
            drawImage(
                image = sprites.pipe,
                dstOffset = IntOffset(leftPx, bottomTopPx),
                dstSize = IntSize(pipePixelW, pipePixelH),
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
                    filterQuality = FilterQuality.None,
                )
            }

            val topBottomPx = worldToScreenY(pipe.topPipeBottomY).roundToInt()
            val topSpriteTopPx = topBottomPx - pipePixelH
            val flipPivotY = topSpriteTopPx + pipePixelH / 2f
            scale(scaleX = 1f, scaleY = -1f, pivot = Offset(leftPx + pipePixelW / 2f, flipPivotY)) {
                drawImage(
                    image = sprites.pipe,
                    dstOffset = IntOffset(leftPx, topSpriteTopPx),
                    dstSize = IntSize(pipePixelW, pipePixelH),
                    filterQuality = FilterQuality.None,
                )
            }
            if (topSpriteTopPx > 0) {
                drawImage(
                    image = sprites.pipe,
                    srcOffset = shaftSrcOffset,
                    srcSize = shaftSrcSize,
                    dstOffset = IntOffset(leftPx, 0),
                    dstSize = IntSize(pipePixelW, topSpriteTopPx + 2),
                    filterQuality = FilterQuality.None,
                )
            }
        }
    }

    // 4. Ground strip + sand extension
    val groundWorldH = 2.0f
    val groundWorldW = groundWorldH * (sprites.ground.width.toFloat() / sprites.ground.height.toFloat())
    val groundPixelW = (groundWorldW * ppu).roundToInt().coerceAtLeast(1)
    val groundPixelH = (groundWorldH * ppu).roundToInt().coerceAtLeast(1)
    val groundTopInt = floor(groundTopScreenY).toInt()

    drawRect(
        color = FlappySandColor,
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
            filterQuality = FilterQuality.None,
        )
        gx += groundPixelW
    }

    // 5. Bird sprite
    val birdW = (FlappyGameEngine.BIRD_WIDTH * ppu).roundToInt().coerceAtLeast(1)
    val birdH = (FlappyGameEngine.BIRD_HEIGHT * ppu).roundToInt().coerceAtLeast(1)
    val birdLeft = (worldToScreenX(engine.birdX) - birdW / 2f).roundToInt()
    val birdTop = (worldToScreenY(engine.birdY) - birdH / 2f).roundToInt()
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
private fun TopHudOverlay(
    phase: GamePhase,
    score: Int,
    highScore: Int,
    speedMultiplier: Float,
    statusBannerText: String?,
    volumeStateIndex: Int,
    sprites: PixelSpriteAtlas,
    pixelFont: FontFamily,
    onPauseClick: () -> Unit,
    onResumeClick: () -> Unit,
    onVolumeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Subtle pop bounce whenever the score increments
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
        // Left: Handmade Pause/Resume + Volume buttons
        Column(
            modifier = Modifier.align(Alignment.TopStart),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (phase == GamePhase.PLAYING) {
                PixelImageButton(
                    bitmap = sprites.pauseButton,
                    contentDescription = "Pause",
                    width = 44.dp,
                    height = 44.dp,
                    onClick = onPauseClick,
                )
            } else if (phase == GamePhase.PAUSED) {
                PixelImageButton(
                    bitmap = sprites.resumeButton,
                    contentDescription = "Resume",
                    width = 44.dp,
                    height = 44.dp,
                    onClick = onResumeClick,
                )
            }

            PixelImageButton(
                bitmap = sprites.volumeButtons[volumeStateIndex.coerceIn(0, 3)],
                contentDescription = "Volume",
                width = 44.dp,
                height = 44.dp,
                onClick = onVolumeClick,
            )
        }

        // Center: Retro framed score badge + live speed pill + milestone toast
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
                val speedLabel = String.format(Locale.US, "SPD %.1fX", speedMultiplier)
                Box(
                    modifier = Modifier
                        .background(ArcadeAmber, RoundedCornerShape(4.dp))
                        .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = speedLabel,
                        fontFamily = pixelFont,
                        fontSize = 14.sp,
                        color = Color.White,
                    )
                }
            }

            AnimatedVisibility(
                visible = phase == GamePhase.PLAYING && statusBannerText != null,
                enter = fadeIn() + scaleIn(initialScale = 0.8f),
                exit = fadeOut() + scaleOut(targetScale = 0.9f),
            ) {
                val text = statusBannerText.orEmpty()
                val bannerBg = if (text.contains("MOVING")) ArcadeCoral else ArcadeGreen
                Box(
                    modifier = Modifier
                        .background(bannerBg, RoundedCornerShape(4.dp))
                        .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = text,
                        fontFamily = pixelFont,
                        fontSize = 18.sp,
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
    sprites: PixelSpriteAtlas,
    pixelFont: FontFamily,
    onPlayClick: () -> Unit,
    onExitClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        // Retro arcade title header above the centered bird
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
                .padding(top = 104.dp),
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
            Box(
                modifier = Modifier
                    .background(PanelParchment, RoundedCornerShape(4.dp))
                    .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "TAP TO FLAP",
                    fontFamily = pixelFont,
                    fontSize = 16.sp,
                    color = FlappyDarkText,
                )
            }
        }

        // Original handmade Play & Exit buttons anchored cleanly below the bird
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 78.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PixelImageButton(
                bitmap = sprites.playButton,
                contentDescription = "Play",
                width = 148.dp,
                height = 77.dp,
                onClick = onPlayClick,
            )
            PixelImageButton(
                bitmap = sprites.quitButton,
                contentDescription = "Exit",
                width = 148.dp,
                height = 77.dp,
                onClick = onExitClick,
            )
        }
    }
}

@Composable
private fun PausedOverlay(
    score: Int,
    highScore: Int,
    sprites: PixelSpriteAtlas,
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

            PixelImageButton(
                bitmap = sprites.resumeButton,
                contentDescription = "Resume game",
                width = 68.dp,
                height = 68.dp,
                onClick = onResumeClick,
            )
        }
    }
}

@Composable
private fun QuizOverlay(
    questionText: String,
    answerText: String,
    onAnswerChange: (String) -> Unit,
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
                // Header ribbon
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

                // Question box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PanelInset, RoundedCornerShape(4.dp))
                        .border(2.dp, PanelBevelBottom, RoundedCornerShape(4.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = questionText.uppercase(),
                        fontFamily = pixelFont,
                        fontSize = 20.sp,
                        lineHeight = 26.sp,
                        color = FlappyDarkText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Original handmade pixel-art answer input box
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
                        value = answerText,
                        onValueChange = onAnswerChange,
                        singleLine = true,
                        cursorBrush = SolidColor(FlappyDarkText),
                        textStyle = TextStyle(
                            fontFamily = pixelFont,
                            fontSize = 20.sp,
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
                                        text = "ENTER YOUR ANSWER HERE",
                                        fontFamily = pixelFont,
                                        fontSize = 18.sp,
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

                // Original handmade SUBMIT button
                PixelImageButton(
                    bitmap = sprites.submitButton,
                    contentDescription = "Submit answer",
                    width = 136.dp,
                    height = 72.dp,
                    onClick = {
                        keyboardController?.hide()
                        onSubmit()
                    },
                )
            }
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
    revealedAnswer: String,
    sprites: PixelSpriteAtlas,
    pixelFont: FontFamily,
    onPlayClick: () -> Unit,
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
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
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
                            .background(PanelInset, RoundedCornerShape(4.dp))
                            .border(2.dp, PanelBevelBottom, RoundedCornerShape(4.dp))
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
                            text = revealedAnswer.uppercase(),
                            fontFamily = pixelFont,
                            fontSize = 22.sp,
                            lineHeight = 26.sp,
                            color = FlappyDarkText,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Original handmade Play & Exit buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PixelImageButton(
                    bitmap = sprites.playButton,
                    contentDescription = "Play again",
                    width = 144.dp,
                    height = 75.dp,
                    onClick = onPlayClick,
                )
                PixelImageButton(
                    bitmap = sprites.quitButton,
                    contentDescription = "Exit",
                    width = 144.dp,
                    height = 75.dp,
                    onClick = onExitClick,
                )
            }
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
        // Crisp pixel drop shadow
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
        // Pixel drop shadow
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
