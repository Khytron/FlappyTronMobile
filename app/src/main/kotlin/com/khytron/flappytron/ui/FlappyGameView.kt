package com.khytron.flappytron.ui

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.view.Choreographer
import android.view.MotionEvent
import android.view.View
import com.khytron.flappytron.R
import com.khytron.flappytron.game.FlappyGameEngine
import com.khytron.flappytron.game.GameModifier
import com.khytron.flappytron.game.GamePhase
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Hardware-accelerated native Android View game renderer driven directly by Choreographer.
 *
 * Eliminates Jetpack Compose per-frame snapshot/recomposition overhead and allocates ZERO
 * objects inside onDraw() so gameplay stays locked at silky-smooth 60/120 FPS even on
 * mid-range devices and Debug builds.
 */
@SuppressLint("ViewConstructor")
class FlappyGameView(
    context: Context,
    private val engine: FlappyGameEngine,
    private val onHudStateDirty: () -> Unit,
) : View(context), Choreographer.FrameCallback {

    var inputBlockedByModal: Boolean = false

    private class BiomeBitmaps(
        val skyColor: Int,
        val sandColor: Int,
        val bg: Bitmap,
        val pipe: Bitmap,
        val pipeTop: Bitmap,
        val ground: Bitmap,
    )

    private val biomes: Array<BiomeBitmaps>
    private val birdFrames: Array<Bitmap>

    // Pre-allocated paints & rects (ZERO per-frame heap allocations!)
    private val spritePaint = Paint().apply {
        isFilterBitmap = false
        isDither = false
        isAntiAlias = false
    }
    private val blendPaint = Paint().apply {
        isFilterBitmap = false
        isDither = false
        isAntiAlias = false
    }
    private val solidPaint = Paint().apply {
        isAntiAlias = false
        style = Paint.Style.FILL
    }
    private val windPaint = Paint().apply {
        color = 0x66FFFFFF
        strokeWidth = 3f
        isAntiAlias = false
    }
    private val srcRect = Rect()
    private val dstRect = Rect()

    // Cached discrete HUD state so Compose is ONLY notified when something on the HUD actually changes!
    private var lastPhase = engine.phase
    private var lastScore = engine.score
    private var lastHighScore = engine.highScore
    private var lastCountdown = engine.countdownDigit
    private var lastSpeedMult = engine.speedMultiplier
    private var lastModifier = engine.activeModifier
    private var lastPendingModifier = engine.pendingModifier
    private var lastWarningActive = engine.isWarningActive
    private var lastBannerId = engine.statusBannerId
    private var lastBannerText = engine.statusBannerText
    private var lastHintsRemaining = engine.hintsRemaining
    private var lastHintUnlocked = engine.isCurrentQuestionHintUnlocked

    private var frameCallbackPosted = false
    private var lastFrameNanos = 0L
    private var currentFrameNanos = 0L

    init {
        val res = context.resources
        val opts = BitmapFactory.Options().apply { inScaled = false }
        val flipMatrix = Matrix().apply { postScale(1f, -1f) }

        fun loadBmp(id: Int): Bitmap = BitmapFactory.decodeResource(res, id, opts)
        fun loadBiome(skyHex: Int, sandHex: Int, bgId: Int, pipeId: Int, groundId: Int): BiomeBitmaps {
            val p = loadBmp(pipeId)
            val pTop = Bitmap.createBitmap(p, 0, 0, p.width, p.height, flipMatrix, false)
            return BiomeBitmaps(
                skyColor = skyHex,
                sandColor = sandHex,
                bg = loadBmp(bgId),
                pipe = p,
                pipeTop = pTop,
                ground = loadBmp(groundId),
            )
        }

        biomes = arrayOf(
            // 0: Sunny Meadow (0..39)
            loadBiome(0xFF4EC0CA.toInt(), 0xFFDED895.toInt(), R.drawable.bg_sky, R.drawable.pipe, R.drawable.ground_tile),
            // 1: Amber Autumn (40..79)
            loadBiome(0xFFD66843.toInt(), 0xFFB57B4C.toInt(), R.drawable.bg_biome_1, R.drawable.pipe_biome_1, R.drawable.ground_biome_1),
            // 2: Abyssal Magma / Underworld (80..119)
            loadBiome(0xFF1A0810.toInt(), 0xFF2C151B.toInt(), R.drawable.bg_biome_2, R.drawable.pipe_biome_2, R.drawable.ground_biome_2),
            // 3: Astral Void / Crystal Rift (120..159)
            loadBiome(0xFF090616.toInt(), 0xFFD4C9A1.toInt(), R.drawable.bg_biome_3, R.drawable.pipe_biome_3, R.drawable.ground_biome_3),
            // 4: Celestial Aurora Sanctuary (160+ World-Record Endgame)
            loadBiome(0xFF061326.toInt(), 0xFF1B4157.toInt(), R.drawable.bg_biome_4, R.drawable.pipe_biome_4, R.drawable.ground_biome_4),
        )

        birdFrames = arrayOf(
            loadBmp(R.drawable.bird_01),
            loadBmp(R.drawable.bird_02),
            loadBmp(R.drawable.bird_03),
        )
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        startLoop()
    }

    override fun onDetachedFromWindow() {
        stopLoop()
        super.onDetachedFromWindow()
    }

    private fun startLoop() {
        if (!frameCallbackPosted) {
            frameCallbackPosted = true
            lastFrameNanos = 0L
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    private fun stopLoop() {
        if (frameCallbackPosted) {
            frameCallbackPosted = false
            Choreographer.getInstance().removeFrameCallback(this)
        }
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (!frameCallbackPosted) return
        if (lastFrameNanos != 0L) {
            val dt = (frameTimeNanos - lastFrameNanos) * 1e-9f
            engine.update(dt)
        }
        lastFrameNanos = frameTimeNanos
        currentFrameNanos = frameTimeNanos

        checkHudDirtyAndNotify()
        invalidate()
        Choreographer.getInstance().postFrameCallback(this)
    }

    private fun checkHudDirtyAndNotify() {
        val dirty =
            lastPhase != engine.phase ||
                lastScore != engine.score ||
                lastHighScore != engine.highScore ||
                lastCountdown != engine.countdownDigit ||
                lastSpeedMult != engine.speedMultiplier ||
                lastModifier != engine.activeModifier ||
                lastPendingModifier != engine.pendingModifier ||
                lastWarningActive != engine.isWarningActive ||
                lastBannerId != engine.statusBannerId ||
                lastBannerText != engine.statusBannerText ||
                lastHintsRemaining != engine.hintsRemaining ||
                lastHintUnlocked != engine.isCurrentQuestionHintUnlocked

        if (dirty) {
            lastPhase = engine.phase
            lastScore = engine.score
            lastHighScore = engine.highScore
            lastCountdown = engine.countdownDigit
            lastSpeedMult = engine.speedMultiplier
            lastModifier = engine.activeModifier
            lastPendingModifier = engine.pendingModifier
            lastWarningActive = engine.isWarningActive
            lastBannerId = engine.statusBannerId
            lastBannerText = engine.statusBannerText
            lastHintsRemaining = engine.hintsRemaining
            lastHintUnlocked = engine.isCurrentQuestionHintUnlocked
            onHudStateDirty()
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (inputBlockedByModal) return false
        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
            when (engine.phase) {
                GamePhase.MENU -> {
                    engine.startGame(withInitialFlap = true)
                    checkHudDirtyAndNotify()
                    return true
                }

                GamePhase.PLAYING -> {
                    engine.flap()
                    return true
                }

                else -> return false
            }
        }
        return false
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w > 0 && h > 0) {
            engine.updateViewport(w.toFloat() / h.toFloat())
        }
    }

    override fun onDraw(canvas: Canvas) {
        val w = width
        val h = height
        if (w <= 0 || h <= 0) return

        val worldWidth = engine.worldWidth
        val ppu = w.toFloat() / worldWidth
        val centerX = w * 0.5f
        val centerY = h * 0.5f

        val curIdx = engine.currentBiomeIndex
        val nextIdx = engine.nextBiomeIndex
        val blend = engine.biomeBlendFraction
        val curBiome = biomes[curIdx]
        val nextBiome = biomes[nextIdx]
        val blendAlpha = (blend * 255f).roundToInt().coerceIn(0, 255)
        val isBlending = blendAlpha > 0 && curIdx != nextIdx

        // 1. Sky base color (blended cleanly in integer ARGB)
        val skyColor = if (isBlending) lerpArgb(curBiome.skyColor, nextBiome.skyColor, blend) else curBiome.skyColor
        canvas.drawColor(skyColor)

        // 2. Seamless horizontally-tiled parallax background (cross-fades smoothly during 10-pipe transition)
        val bgWorldHeight = 10.6667f
        val bgWorldWidth = bgWorldHeight * (curBiome.bg.width.toFloat() / curBiome.bg.height.toFloat())
        val bgPixelW = (bgWorldWidth * ppu).roundToInt().coerceAtLeast(1)
        val bgPixelH = (bgWorldHeight * ppu).roundToInt().coerceAtLeast(1)
        val bgTopY = (centerY - (bgWorldHeight * 0.5f) * ppu).roundToInt()
        val bgScrollPx = ((engine.backgroundScrollOffset * bgPixelW) % bgPixelW).roundToInt()

        spritePaint.alpha = 255
        var bx = -bgScrollPx
        while (bx < w) {
            dstRect.set(bx, bgTopY, bx + bgPixelW + 1, bgTopY + bgPixelH)
            canvas.drawBitmap(curBiome.bg, null, dstRect, spritePaint)
            if (isBlending) {
                blendPaint.alpha = blendAlpha
                canvas.drawBitmap(nextBiome.bg, null, dstRect, blendPaint)
            }
            bx += bgPixelW
        }

        // 2b. Subtle per-biome animated atmospheric particles (autumn leaves, embers, void motes, stardust)
        val groundTopScreenY = centerY - FlappyGameEngine.GROUND_TOP_Y * ppu
        drawBiomeAtmosphere(canvas, w.toFloat(), groundTopScreenY, curIdx, nextIdx, blend)

        // 3. Pipes (clipped cleanly above ground surface)
        val pipePixelW = (FlappyGameEngine.PIPE_WIDTH * ppu).roundToInt().coerceAtLeast(1)
        val pipePixelH = (FlappyGameEngine.PIPE_SPRITE_HEIGHT * ppu).roundToInt().coerceAtLeast(1)
        val pipeSrcW = curBiome.pipe.width
        val pipeSrcH = curBiome.pipe.height
        val pipes = engine.pipes
        val isGhostMode = engine.activeModifier == GameModifier.GHOST_PIPES
        val clock = engine.modeClockSeconds

        canvas.save()
        canvas.clipRect(0f, 0f, w.toFloat(), groundTopScreenY)
        for (i in 0 until pipes.size) {
            val pipe = pipes[i]
            val pipeAlpha = if (isGhostMode) {
                ((0.24f + 0.76f * (0.5f + 0.5f * sin(clock * 3.4f + pipe.ghostPhase))) * 255f)
                    .roundToInt().coerceIn(55, 255)
            } else {
                255
            }
            spritePaint.alpha = pipeAlpha

            val leftPx = ((centerX + pipe.x * ppu) - pipePixelW * 0.5f).roundToInt()
            val rightPx = leftPx + pipePixelW

            // Bottom pipe
            val bottomTopPx = (centerY - pipe.bottomPipeTopY * ppu).roundToInt()
            val bottomEndPx = bottomTopPx + pipePixelH
            dstRect.set(leftPx, bottomTopPx, rightPx, bottomEndPx)
            canvas.drawBitmap(curBiome.pipe, null, dstRect, spritePaint)
            if (isBlending) {
                blendPaint.alpha = (pipeAlpha * blendAlpha) / 255
                canvas.drawBitmap(nextBiome.pipe, null, dstRect, blendPaint)
            }
            if (bottomEndPx < groundTopScreenY) {
                val extraEnd = ceil(groundTopScreenY).toInt() + 2
                srcRect.set(0, 24, pipeSrcW, pipeSrcH - 8)
                dstRect.set(leftPx, bottomEndPx - 2, rightPx, extraEnd)
                canvas.drawBitmap(curBiome.pipe, srcRect, dstRect, spritePaint)
                if (isBlending) {
                    canvas.drawBitmap(nextBiome.pipe, srcRect, dstRect, blendPaint)
                }
            }

            // Top pipe (pre-flipped bitmap)
            val topBottomPx = (centerY - pipe.topPipeBottomY * ppu).roundToInt()
            val topSpriteTopPx = topBottomPx - pipePixelH
            dstRect.set(leftPx, topSpriteTopPx, rightPx, topBottomPx)
            canvas.drawBitmap(curBiome.pipeTop, null, dstRect, spritePaint)
            if (isBlending) {
                blendPaint.alpha = (pipeAlpha * blendAlpha) / 255
                canvas.drawBitmap(nextBiome.pipeTop, null, dstRect, blendPaint)
            }
            if (topSpriteTopPx > 0) {
                srcRect.set(0, 24, pipeSrcW, pipeSrcH - 8)
                dstRect.set(leftPx, 0, rightPx, topSpriteTopPx + 2)
                canvas.drawBitmap(curBiome.pipe, srcRect, dstRect, spritePaint)
                if (isBlending) {
                    canvas.drawBitmap(nextBiome.pipe, srcRect, dstRect, blendPaint)
                }
            }
        }
        canvas.restore()

        // 3b. Animated wind streaks during WIND_GUST
        if (engine.activeModifier == GameModifier.WIND_GUST) {
            val windForce = engine.currentWindForce
            val streakTiltY = -windForce * 5.5f
            val streakLen = w * 0.16f
            for (i in 0 until 7) {
                val speedOffset = (clock * (340f + i * 35f) + i * 197f) % (w + streakLen)
                val sx = w - speedOffset
                val sy = h * (0.14f + i * 0.10f)
                canvas.drawLine(sx, sy, sx + streakLen, sy + streakTiltY, windPaint)
            }
        }

        // 4. Seamless horizontally-tiled floor + sand extension
        val groundWorldH = 2.0f
        val groundWorldW = groundWorldH * (curBiome.ground.width.toFloat() / curBiome.ground.height.toFloat())
        val groundPixelW = (groundWorldW * ppu).roundToInt().coerceAtLeast(1)
        val groundPixelH = (groundWorldH * ppu).roundToInt().coerceAtLeast(1)
        val groundTopInt = floor(groundTopScreenY).toInt()

        solidPaint.color = if (isBlending) lerpArgb(curBiome.sandColor, nextBiome.sandColor, blend) else curBiome.sandColor
        canvas.drawRect(0f, groundTopScreenY + groundPixelH * 0.5f, w.toFloat(), h.toFloat(), solidPaint)

        val groundScrollPx = ((engine.groundScrollOffset * groundPixelW) % groundPixelW).roundToInt()
        spritePaint.alpha = 255
        var gx = -groundScrollPx
        while (gx < w) {
            dstRect.set(gx, groundTopInt, gx + groundPixelW + 1, groundTopInt + groundPixelH)
            canvas.drawBitmap(curBiome.ground, null, dstRect, spritePaint)
            if (isBlending) {
                blendPaint.alpha = blendAlpha
                canvas.drawBitmap(nextBiome.ground, null, dstRect, blendPaint)
            }
            gx += groundPixelW
        }

        // 5. Bird sprite (supports Tiny Bird, Giant Bird, and 2X Score golden aura)
        val birdCenterX = centerX + engine.birdX * ppu
        val birdCenterY = centerY - engine.birdY * ppu
        val birdScale = engine.effectiveBirdScale
        val birdW = (FlappyGameEngine.BIRD_WIDTH * birdScale * ppu).roundToInt().coerceAtLeast(1)
        val birdH = (FlappyGameEngine.BIRD_HEIGHT * birdScale * ppu).roundToInt().coerceAtLeast(1)
        val birdLeft = (birdCenterX - birdW * 0.5f).roundToInt()
        val birdTop = (birdCenterY - birdH * 0.5f).roundToInt()

        if (engine.activeModifier == GameModifier.DOUBLE_POINTS) {
            val auraPulse = 1.0f + 0.14f * sin(clock * 7f)
            solidPaint.color = 0x59FFD447
            canvas.drawCircle(birdCenterX, birdCenterY, birdW * 0.72f * auraPulse, solidPaint)
        }

        spritePaint.alpha = if (engine.immune) {
            val blinkPhase = ((currentFrameNanos / 80_000_000L) % 2L) == 0L
            if (blinkPhase) 115 else 255
        } else {
            255
        }
        val frame = birdFrames[engine.wingFrameIndex.coerceIn(0, birdFrames.lastIndex)]
        dstRect.set(birdLeft, birdTop, birdLeft + birdW, birdTop + birdH)
        canvas.drawBitmap(frame, null, dstRect, spritePaint)
        spritePaint.alpha = 255
    }

    private fun drawBiomeAtmosphere(
        canvas: Canvas,
        w: Float,
        groundY: Float,
        curIdx: Int,
        nextIdx: Int,
        blend: Float,
    ) {
        val clock = engine.modeClockSeconds
        val activeBiome = if (blend > 0.5f) nextIdx else curIdx
        val alphaScale = when {
            activeBiome == 0 -> 0f
            curIdx == nextIdx -> 1f
            blend > 0.5f -> (blend - 0.5f) * 2f
            else -> (0.5f - blend) * 2f
        }
        if (alphaScale <= 0.04f) return

        val a = (alphaScale * 220f).roundToInt().coerceIn(0, 255)
        when (activeBiome) {
            1 -> {
                // Drifting golden/crimson autumn leaves
                for (i in 0 until 10) {
                    val px = w - ((clock * (60f + i * 9f) + i * 137f) % (w + 20f))
                    val py = ((clock * (42f + i * 6f) + i * 97f) % groundY)
                    val wobble = sin(clock * 3f + i) * 10f
                    solidPaint.color = ((a shl 24) or if (i % 3 == 0) 0xFFD24C else if (i % 3 == 1) 0xFF6B2B else 0xD9381E)
                    canvas.drawRect(px, py + wobble, px + 9f, py + wobble + 5f, solidPaint)
                }
            }

            2 -> {
                // Rising glowing underworld embers
                for (i in 0 until 12) {
                    val px = ((i * 89 + 19) % 100) / 100f * w + sin(clock * 2.4f + i) * 16f
                    val py = groundY - ((clock * (65f + i * 10f) + i * 109f) % groundY)
                    solidPaint.color = ((a shl 24) or if (i % 2 == 0) 0xFFFF8C24.toInt() and 0xFFFFFF else 0xFFE066)
                    canvas.drawRect(px, py, px + 6f, py + 6f, solidPaint)
                }
            }

            3 -> {
                // Drifting astral void crystal motes
                for (i in 0 until 12) {
                    val px = w - ((clock * (36f + i * 5f) + i * 113f) % (w + 16f))
                    val py = ((i * 73 + 15) % 90) / 100f * groundY + sin(clock * 1.8f + i) * 14f
                    solidPaint.color = ((a shl 24) or if (i % 2 == 0) 0xE48CFF else 0xFFFFFF)
                    canvas.drawRect(px, py, px + 5f, py + 5f, solidPaint)
                }
            }

            4 -> {
                // Shimmering celestial golden & aurora emerald stardust
                for (i in 0 until 14) {
                    val px = w - ((clock * (44f + i * 6f) + i * 127f) % (w + 16f))
                    val py = ((i * 67 + 11) % 88) / 100f * groundY + sin(clock * 2.1f + i * 1.3f) * 12f
                    val tw = (0.5f + 0.5f * sin(clock * 3.5f + i * 1.7f))
                    val pa = (a * tw).roundToInt().coerceIn(0, 255)
                    val rgb = when (i % 3) {
                        0 -> 0xFFE57F
                        1 -> 0x52FFBE
                        else -> 0xFFFFFF
                    }
                    solidPaint.color = (pa shl 24) or rgb
                    canvas.drawRect(px, py, px + 6f, py + 6f, solidPaint)
                }
            }
        }
    }

    private fun lerpArgb(c1: Int, c2: Int, t: Float): Int {
        val r1 = Color.red(c1)
        val g1 = Color.green(c1)
        val b1 = Color.blue(c1)
        val r2 = Color.red(c2)
        val g2 = Color.green(c2)
        val b2 = Color.blue(c2)
        val r = (r1 + (r2 - r1) * t).roundToInt()
        val g = (g1 + (g2 - g1) * t).roundToInt()
        val b = (b1 + (b2 - b1) * t).roundToInt()
        return Color.rgb(r, g, b)
    }
}
