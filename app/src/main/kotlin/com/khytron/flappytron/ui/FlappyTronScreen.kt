package com.khytron.flappytron.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.khytron.flappytron.R
import com.khytron.flappytron.game.FlappyGameEngine
import com.khytron.flappytron.game.GamePhase
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

private val FlappySkyColor = Color(0xFF4EC0CA)
private val FlappySandColor = Color(0xFFDED895)
private val FlappyDarkText = Color(0xFF323232)
private val FlappyPlaceholderText = Color(0x88858585)
private val FlappyScoreBadgeFill = Color(0xFFC47E45)
private val FlappyScoreBadgeBorder = Color(0xFF8B5428)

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

    // Drives 60+ FPS Compose Canvas redraws smoothly via Choreographer
    var frameTick by remember { mutableLongStateOf(0L) }
    var observedPhase by remember { mutableStateOf(engine.phase) }
    var observedScore by remember { mutableIntStateOf(engine.score) }
    var observedHighScore by remember { mutableIntStateOf(engine.highScore) }
    var observedCountdown by remember { mutableIntStateOf(engine.countdownDigit) }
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
            // Read frameTick so Compose invalidates this Canvas every frame
            val tick = frameTick
            val aspect = if (size.height > 0f) size.width / size.height else 0.5625f
            engine.updateViewport(aspect)
            drawFlappyWorld(
                engine = engine,
                sprites = sprites,
                frameNanos = tick,
            )
        }

        // Top HUD bar (Pause/Resume + Volume on left, Score badge centered, High Score on right)
        TopHudOverlay(
            phase = observedPhase,
            score = observedScore,
            highScore = observedHighScore,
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
                    onPlayClick = {
                        engine.startGame()
                        observedPhase = engine.phase
                        observedScore = engine.score
                        onPhaseChanged(engine.phase)
                    },
                    onExitClick = onExitApp,
                )
            }

            GamePhase.PAUSED -> {
                PausedOverlay(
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
                    revealedAnswer = engine.lastRevealedAnswer,
                    sprites = sprites,
                    pixelFont = pixelFont,
                    onPlayClick = {
                        engine.startGame()
                        observedPhase = engine.phase
                        observedScore = engine.score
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
    val worldHeight = engine.worldHeight
    val ppu = size.width / worldWidth

    // Anchor world y = 0 at vertical center of screen, matching Unity's camera centered at (0, 0).
    // On tall portrait screens, sky extends cleanly above +5 and sand extends cleanly below -5.
    val centerX = size.width / 2f
    val centerY = size.height / 2f

    fun worldToScreenX(wx: Float): Float = centerX + wx * ppu
    fun worldToScreenY(wy: Float): Float = centerY - wy * ppu

    // 1. Solid cyan sky fill
    drawRect(color = FlappySkyColor, size = size)

    // 2. Seamless horizontally-tiled parallax background (clouds + city skyline + bushes)
    val bgWorldHeight = 10.6667f // matches Unity Background scale Y = 10.6667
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

    // 3. Pipes (clipped strictly above the ground top surface so they sit cleanly behind the ground)
    val groundTopScreenY = worldToScreenY(FlappyGameEngine.GROUND_TOP_Y)
    val pipePixelW = (FlappyGameEngine.PIPE_WIDTH * ppu).roundToInt().coerceAtLeast(1)
    val pipePixelH = (FlappyGameEngine.PIPE_SPRITE_HEIGHT * ppu).roundToInt().coerceAtLeast(1)
    val pipeSrcW = sprites.pipe.width
    val pipeSrcH = sprites.pipe.height
    // Pipe cap is the top ~16px of Pipe.png (26x160); shaft below y=20 is uniform vertical shading
    val shaftSrcOffset = IntOffset(0, 24)
    val shaftSrcSize = IntSize(pipeSrcW, pipeSrcH - 32)

    clipRect(left = 0f, top = 0f, right = size.width, bottom = groundTopScreenY) {
        for (pipe in engine.pipes) {
            val leftPx = (worldToScreenX(pipe.x) - pipePixelW / 2f).roundToInt()

            // Bottom pipe: lip at bottomPipeTopY, extending downward
            val bottomTopPx = worldToScreenY(pipe.bottomPipeTopY).roundToInt()
            drawImage(
                image = sprites.pipe,
                dstOffset = IntOffset(leftPx, bottomTopPx),
                dstSize = IntSize(pipePixelW, pipePixelH),
                filterQuality = FilterQuality.None,
            )
            // Extend shaft downward if bottom pipe stretches beyond one sprite height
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

            // Top pipe: flipped vertically so lip faces down at topPipeBottomY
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
            // Extend shaft upward to top of screen if top pipe moves low or screen is extra tall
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

    // 4. Ground strip (tiled horizontally) + sand extension to bottom of screen
    val groundWorldH = 2.0f // matches Unity Ground scale Y = 2
    val groundWorldW = groundWorldH * (sprites.ground.width.toFloat() / sprites.ground.height.toFloat())
    val groundPixelW = (groundWorldW * ppu).roundToInt().coerceAtLeast(1)
    val groundPixelH = (groundWorldH * ppu).roundToInt().coerceAtLeast(1)
    val groundTopInt = floor(groundTopScreenY).toInt()

    // Solid sand fill below ground tile for tall aspect ratios & gesture nav bar area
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
    volumeStateIndex: Int,
    sprites: PixelSpriteAtlas,
    pixelFont: FontFamily,
    onPauseClick: () -> Unit,
    onResumeClick: () -> Unit,
    onVolumeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        // Left column: Volume button + Pause/Resume button (never clipped on mobile!)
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

        // Center: Signature FlappyTron score badge
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 4.dp)
                .background(FlappyScoreBadgeFill, RoundedCornerShape(3.dp))
                .border(2.dp, FlappyScoreBadgeBorder, RoundedCornerShape(3.dp))
                .padding(horizontal = 12.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = score.toString(),
                fontFamily = pixelFont,
                fontSize = 36.sp,
                color = FlappyDarkText,
                textAlign = TextAlign.Center,
            )
        }

        // Top-right: High score
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 4.dp),
            horizontalAlignment = Alignment.End,
        ) {
            Text(
                text = "HIGH SCORE",
                fontFamily = pixelFont,
                fontSize = 16.sp,
                color = FlappyDarkText,
                textAlign = TextAlign.End,
            )
            Text(
                text = highScore.toString(),
                fontFamily = pixelFont,
                fontSize = 24.sp,
                color = FlappyDarkText,
                textAlign = TextAlign.End,
            )
        }
    }
}

@Composable
private fun StartMenuOverlay(
    sprites: PixelSpriteAtlas,
    onPlayClick: () -> Unit,
    onExitClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 84.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            PixelImageButton(
                bitmap = sprites.playButton,
                contentDescription = "Play",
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

@Composable
private fun PausedOverlay(
    sprites: PixelSpriteAtlas,
    pixelFont: FontFamily,
    onResumeClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x55000000)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                text = "PAUSED",
                fontFamily = pixelFont,
                fontSize = 52.sp,
                color = Color.White,
            )
            PixelImageButton(
                bitmap = sprites.resumeButton,
                contentDescription = "Resume game",
                width = 72.dp,
                height = 72.dp,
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
            .background(Color(0xCC4EC0CA))
            .imePadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text(
                text = "QUIZ TIME",
                fontFamily = pixelFont,
                fontSize = 42.sp,
                color = FlappyDarkText,
                textAlign = TextAlign.Center,
            )

            Text(
                text = questionText.uppercase(),
                fontFamily = pixelFont,
                fontSize = 24.sp,
                lineHeight = 30.sp,
                color = FlappyDarkText,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Pixel-art rounded white input box matching AnswerPlaceholder 1.png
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
                        fontFamily = pixelFont,
                        fontSize = 22.sp,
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
                                    fontSize = 20.sp,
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

            PixelImageButton(
                bitmap = sprites.submitButton,
                contentDescription = "Submit answer",
                width = 132.dp,
                height = 70.dp,
                onClick = {
                    keyboardController?.hide()
                    onSubmit()
                },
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
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = digit.toString(),
            fontFamily = pixelFont,
            fontSize = 136.sp,
            color = FlappyDarkText,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun GameOverOverlay(
    revealedAnswer: String,
    sprites: PixelSpriteAtlas,
    pixelFont: FontFamily,
    onPlayClick: () -> Unit,
    onExitClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x664EC0CA))
            .navigationBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                text = "GAME OVER",
                fontFamily = pixelFont,
                fontSize = 54.sp,
                color = FlappyDarkText,
                textAlign = TextAlign.Center,
            )

            if (revealedAnswer.isNotBlank()) {
                Text(
                    text = "ANSWER: ${revealedAnswer.uppercase()}",
                    fontFamily = pixelFont,
                    fontSize = 28.sp,
                    lineHeight = 34.sp,
                    color = FlappyDarkText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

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
    Box(
        modifier = modifier
            .size(width = width, height = height)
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
