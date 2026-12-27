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
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicReferenceArray
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Hardware-accelerated native Android View game renderer driven directly by Choreographer.
 *
 * - Supports all 26 bespoke pixel-art biomes (pipes 0 to 1000+) with background preloading
 *   so app launch is instant and biome transitions have zero frame hitches.
 * - Zero per-frame heap allocations inside onDraw().
 * - Full 0-alpha invisibility beat for Ghost Pipes and visual cues for Bullet Time / Wind / 2X.
 */
@SuppressLint("ViewConstructor")
class FlappyGameView(
    context: Context,
    private val engine: FlappyGameEngine,
    private val onHudStateDirty: () -> Unit,
) : View(context), Choreographer.FrameCallback {

    var inputBlockedByModal: Boolean = false

    private data class BiomeSpec(
        val skyColor: Int,
        val sandColor: Int,
        val bgRes: Int,
        val pipeRes: Int,
        val groundRes: Int,
        val particleStyle: Int, // 0=none, 1=falling, 2=rising, 3=drifting, 4=sparkle
        val particleColors: IntArray,
    )

    private class BiomeBitmaps(
        val spec: BiomeSpec,
        val bg: Bitmap,
        val pipe: Bitmap,
        val pipeTop: Bitmap,
        val ground: Bitmap,
    )

    private val biomeSpecs: Array<BiomeSpec> = arrayOf(
        // 0 (0): Sunny Meadow
        BiomeSpec(0xFF4EC0CA.toInt(), 0xFFDED895.toInt(), R.drawable.bg_sky, R.drawable.pipe, R.drawable.ground_tile, 0, intArrayOf()),
        // 1 (40): Amber Autumn
        BiomeSpec(0xFFD66843.toInt(), 0xFFB57B4C.toInt(), R.drawable.bg_biome_1, R.drawable.pipe_biome_1, R.drawable.ground_biome_1, 1, intArrayOf(0xFFD24C, 0xFF6B2B, 0xD9381E)),
        // 2 (80): Abyssal Magma / Underworld
        BiomeSpec(0xFF1A0810.toInt(), 0xFF2C151B.toInt(), R.drawable.bg_biome_2, R.drawable.pipe_biome_2, R.drawable.ground_biome_2, 2, intArrayOf(0xFF8C24, 0xFFE066)),
        // 3 (120): Astral Void / Crystal Rift
        BiomeSpec(0xFF090616.toInt(), 0xFFD4C9A1.toInt(), R.drawable.bg_biome_3, R.drawable.pipe_biome_3, R.drawable.ground_biome_3, 3, intArrayOf(0xE48CFF, 0xFFFFFF)),
        // 4 (160): Celestial Aurora Sanctuary
        BiomeSpec(0xFF061326.toInt(), 0xFF1B4157.toInt(), R.drawable.bg_biome_4, R.drawable.pipe_biome_4, R.drawable.ground_biome_4, 4, intArrayOf(0xFFE57F, 0x52FFBE, 0xFFFFFF)),
        // 5 (200): Sakura Spring
        BiomeSpec(0xFFF598B8.toInt(), 0xFFD4B09B.toInt(), R.drawable.bg_biome_5, R.drawable.pipe_biome_5, R.drawable.ground_biome_5, 1, intArrayOf(0xFFD1E3, 0xFF9EC0, 0xFFFFFF)),
        // 6 (240): Sunken Atlantis
        BiomeSpec(0xFF0A3A52.toInt(), 0xFFC2B280.toInt(), R.drawable.bg_biome_6, R.drawable.pipe_biome_6, R.drawable.ground_biome_6, 2, intArrayOf(0xA6FFF5, 0xFFFFFF)),
        // 7 (280): Golden Pharaoh Sands
        BiomeSpec(0xFF2C6BB0.toInt(), 0xFFE0BC75.toInt(), R.drawable.bg_biome_7, R.drawable.pipe_biome_7, R.drawable.ground_biome_7, 3, intArrayOf(0xFFF0B3, 0xE8B65A)),
        // 8 (320): Emerald Rainforest
        BiomeSpec(0xFF1C5C4A.toInt(), 0xFF5C4028.toInt(), R.drawable.bg_biome_8, R.drawable.pipe_biome_8, R.drawable.ground_biome_8, 4, intArrayOf(0xCCFF66, 0x7AF2FF)),
        // 9 (360): Glacier Peaks
        BiomeSpec(0xFF245C8C.toInt(), 0xFFD8F1FA.toInt(), R.drawable.bg_biome_9, R.drawable.pipe_biome_9, R.drawable.ground_biome_9, 1, intArrayOf(0xFFFFFF, 0xCCF5FF)),
        // 10 (400): Cyberpunk Neon City
        BiomeSpec(0xFF090418.toInt(), 0xFF18162E.toInt(), R.drawable.bg_biome_10, R.drawable.pipe_biome_10, R.drawable.ground_biome_10, 1, intArrayOf(0x00F5FF, 0xFF2E93)),
        // 11 (440): Bioluminescent Mushroom Cavern
        BiomeSpec(0xFF0A0C24.toInt(), 0xFF1F2A4D.toInt(), R.drawable.bg_biome_11, R.drawable.pipe_biome_11, R.drawable.ground_biome_11, 2, intArrayOf(0x45F5D8, 0xFF70D9)),
        // 12 (480): Steampunk Skyworks
        BiomeSpec(0xFF7A5B47.toInt(), 0xFF6E5442.toInt(), R.drawable.bg_biome_12, R.drawable.pipe_biome_12, R.drawable.ground_biome_12, 3, intArrayOf(0xFFF2D4, 0xFFE099)),
        // 13 (520): Candy Kingdom
        BiomeSpec(0xFF6ED8FF.toInt(), 0xFFF2C48D.toInt(), R.drawable.bg_biome_13, R.drawable.pipe_biome_13, R.drawable.ground_biome_13, 1, intArrayOf(0xFF5E9C, 0xFFD24C, 0x5CE1FF)),
        // 14 (560): Haunted Midnight Manor
        BiomeSpec(0xFF0D0B1A.toInt(), 0xFF353547.toInt(), R.drawable.bg_biome_14, R.drawable.pipe_biome_14, R.drawable.ground_biome_14, 3, intArrayOf(0x82FF70, 0xD6E8FF)),
        // 15 (600): Toxic Wasteland
        BiomeSpec(0xFF2E3818.toInt(), 0xFF424739.toInt(), R.drawable.bg_biome_15, R.drawable.pipe_biome_15, R.drawable.ground_biome_15, 2, intArrayOf(0xA8FF2E, 0xFFD82E)),
        // 16 (640): Crystalline Geode Cavern
        BiomeSpec(0xFF10183D.toInt(), 0xFF2E3F73.toInt(), R.drawable.bg_biome_16, R.drawable.pipe_biome_16, R.drawable.ground_biome_16, 4, intArrayOf(0x70E8FF, 0xFF85DF, 0xFFFFFF)),
        // 17 (680): Red Mars Colony
        BiomeSpec(0xFF6E281C.toInt(), 0xFF9E4229.toInt(), R.drawable.bg_biome_17, R.drawable.pipe_biome_17, R.drawable.ground_biome_17, 3, intArrayOf(0xFFB28A, 0xE88F61)),
        // 18 (720): Stormy Thunder Peaks
        BiomeSpec(0xFF151D29.toInt(), 0xFF323E4F.toInt(), R.drawable.bg_biome_18, R.drawable.pipe_biome_18, R.drawable.ground_biome_18, 1, intArrayOf(0xA6D8FF, 0xFFF59D)),
        // 19 (760): Synthwave Outrun
        BiomeSpec(0xFF12042B.toInt(), 0xFF1A0838.toInt(), R.drawable.bg_biome_19, R.drawable.pipe_biome_19, R.drawable.ground_biome_19, 3, intArrayOf(0x00F5FF, 0xFF2E93, 0xFFF066)),
        // 20 (800): Floating Sky Citadel
        BiomeSpec(0xFF1F75DB.toInt(), 0xFFDCEAF7.toInt(), R.drawable.bg_biome_20, R.drawable.pipe_biome_20, R.drawable.ground_biome_20, 1, intArrayOf(0xFFFFFF, 0xFFE484)),
        // 21 (840): Bamboo Mist Highlands
        BiomeSpec(0xFF4B8F7C.toInt(), 0xFF7A8C7D.toInt(), R.drawable.bg_biome_21, R.drawable.pipe_biome_21, R.drawable.ground_biome_21, 3, intArrayOf(0xC8FFC2, 0xFFFFFF)),
        // 22 (880): Solar Corona
        BiomeSpec(0xFF4D0E04.toInt(), 0xFFB83E0E.toInt(), R.drawable.bg_biome_22, R.drawable.pipe_biome_22, R.drawable.ground_biome_22, 2, intArrayOf(0xFFF275, 0xFFFFFF, 0xFF8C1A)),
        // 23 (920): Quantum Matrix
        BiomeSpec(0xFF020A05.toInt(), 0xFF0A1F12.toInt(), R.drawable.bg_biome_23, R.drawable.pipe_biome_23, R.drawable.ground_biome_23, 1, intArrayOf(0x38FF85, 0xC8FFD8)),
        // 24 (960): Event Horizon Singularity
        BiomeSpec(0xFF04030A.toInt(), 0xFF1A1429.toInt(), R.drawable.bg_biome_24, R.drawable.pipe_biome_24, R.drawable.ground_biome_24, 4, intArrayOf(0xFFBE4F, 0xFFFFFF, 0xB8D8FF)),
        // 25 (1000+): Ascended Prismatic Infinity
        BiomeSpec(0xFF0A0E2B.toInt(), 0xFF1F2B54.toInt(), R.drawable.bg_biome_25, R.drawable.pipe_biome_25, R.drawable.ground_biome_25, 4, intArrayOf(0xFFE882, 0x52FFBE, 0xFF75C3, 0x5CE1FF)),
    )

    private val loadedBiomes = AtomicReferenceArray<BiomeBitmaps?>(biomeSpecs.size)
    private val preloadExecutor = Executors.newSingleThreadExecutor()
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
    private val strokePaint = Paint().apply {
        isAntiAlias = false
        style = Paint.Style.STROKE
        strokeWidth = 10f
    }
    private val windPaint = Paint().apply {
        color = 0x66FFFFFF
        strokeWidth = 3f
        isAntiAlias = false
    }
    private val srcRect = Rect()
    private val dstRect = Rect()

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

        birdFrames = arrayOf(
            BitmapFactory.decodeResource(res, R.drawable.bird_01, opts),
            BitmapFactory.decodeResource(res, R.drawable.bird_02, opts),
            BitmapFactory.decodeResource(res, R.drawable.bird_03, opts),
        )

        // Load Biome 0 synchronously for instant first frame; preload Biomes 1..25 off the UI thread
        loadedBiomes.set(0, decodeBiome(0))
        preloadExecutor.execute {
            for (idx in 1 until biomeSpecs.size) {
                if (Thread.currentThread().isInterrupted) break
                if (loadedBiomes.get(idx) == null) {
                    loadedBiomes.compareAndSet(idx, null, decodeBiome(idx))
                }
            }
        }
    }

    private fun decodeBiome(index: Int): BiomeBitmaps {
        val spec = biomeSpecs[index]
        val res = context.resources
        val opts = BitmapFactory.Options().apply { inScaled = false }
        val flipMatrix = Matrix().apply { postScale(1f, -1f) }
        val pipeBmp = BitmapFactory.decodeResource(res, spec.pipeRes, opts)
        val pipeTopBmp = Bitmap.createBitmap(pipeBmp, 0, 0, pipeBmp.width, pipeBmp.height, flipMatrix, false)
        return BiomeBitmaps(
            spec = spec,
            bg = BitmapFactory.decodeResource(res, spec.bgRes, opts),
            pipe = pipeBmp,
            pipeTop = pipeTopBmp,
            ground = BitmapFactory.decodeResource(res, spec.groundRes, opts),
        )
    }

    private fun getOrLoadBiome(index: Int): BiomeBitmaps {
        val clamped = index.coerceIn(0, biomeSpecs.lastIndex)
        loadedBiomes.get(clamped)?.let { return it }
        val freshly = decodeBiome(clamped)
        loadedBiomes.compareAndSet(clamped, null, freshly)
        return loadedBiomes.get(clamped) ?: freshly
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        startLoop()
    }

    override fun onDetachedFromWindow() {
        stopLoop()
        preloadExecutor.shutdownNow()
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
        val curBiome = getOrLoadBiome(curIdx)
        val nextBiome = if (nextIdx != curIdx) getOrLoadBiome(nextIdx) else curBiome
        val blendAlpha = (blend * 255f).roundToInt().coerceIn(0, 255)
        val isBlending = blendAlpha > 0 && curIdx != nextIdx

        // 1. Sky fill
        val skyColor = if (isBlending) {
            lerpArgb(curBiome.spec.skyColor, nextBiome.spec.skyColor, blend)
        } else {
            curBiome.spec.skyColor
        }
        canvas.drawColor(skyColor)

        // 2. Seamless parallax background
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

        // 2b. Lightweight per-biome animated atmospheric particles
        val groundTopScreenY = centerY - FlappyGameEngine.GROUND_TOP_Y * ppu
        drawBiomeAtmosphere(canvas, w.toFloat(), groundTopScreenY, curBiome.spec, nextBiome.spec, blend)

        // 3. Pipes (Ghost Pipes smoothly turn 100% invisible [alpha = 0] before reappearing!)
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
                // Shaped wave: stays solid -> fades to 0 -> fully invisible beat -> fades back in
                val wave = sin(clock * 2.8f + pipe.ghostPhase)
                val norm = ((wave + 0.35f) / 0.70f).coerceIn(0f, 1f)
                (norm * 255f).roundToInt()
            } else {
                255
            }
            if (pipeAlpha <= 0) continue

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

        // 4. Seamless floor + sand extension
        val groundWorldH = 2.0f
        val groundWorldW = groundWorldH * (curBiome.ground.width.toFloat() / curBiome.ground.height.toFloat())
        val groundPixelW = (groundWorldW * ppu).roundToInt().coerceAtLeast(1)
        val groundPixelH = (groundWorldH * ppu).roundToInt().coerceAtLeast(1)
        val groundTopInt = floor(groundTopScreenY).toInt()

        solidPaint.color = if (isBlending) {
            lerpArgb(curBiome.spec.sandColor, nextBiome.spec.sandColor, blend)
        } else {
            curBiome.spec.sandColor
        }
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

        // 5. Bird sprite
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

        // Subtle cyan time-warp border pulse during BULLET TIME (SLOW_MOTION)
        if (engine.activeModifier == GameModifier.SLOW_MOTION) {
            val pulseAlpha = ((0.35f + 0.25f * sin(clock * 4f)) * 255f).roundToInt().coerceIn(40, 180)
            strokePaint.color = (pulseAlpha shl 24) or 0x5CE1FF
            canvas.drawRect(5f, 5f, w - 5f, h - 5f, strokePaint)
        }
    }

    private fun drawBiomeAtmosphere(
        canvas: Canvas,
        w: Float,
        groundY: Float,
        curSpec: BiomeSpec,
        nextSpec: BiomeSpec,
        blend: Float,
    ) {
        val spec = if (blend > 0.5f) nextSpec else curSpec
        if (spec.particleStyle == 0 || spec.particleColors.isEmpty()) return

        val alphaScale = when {
            curSpec === nextSpec -> 1f
            blend > 0.5f -> (blend - 0.5f) * 2f
            else -> (0.5f - blend) * 2f
        }
        if (alphaScale <= 0.04f) return

        val clock = engine.modeClockSeconds
        val baseAlpha = (alphaScale * 220f).roundToInt().coerceIn(0, 255)
        val colors = spec.particleColors
        val count = 11

        when (spec.particleStyle) {
            1 -> { // Falling (leaves, petals, snow, neon rain, sprinkles)
                for (i in 0 until count) {
                    val px = w - ((clock * (58f + i * 8f) + i * 137f) % (w + 20f))
                    val py = ((clock * (48f + i * 7f) + i * 97f) % groundY)
                    val wobble = sin(clock * 2.8f + i) * 9f
                    solidPaint.color = (baseAlpha shl 24) or colors[i % colors.size]
                    canvas.drawRect(px, py + wobble, px + 8f, py + wobble + 5f, solidPaint)
                }
            }

            2 -> { // Rising (embers, bubbles, spores, acid mist, solar sparks)
                for (i in 0 until count) {
                    val px = ((i * 89 + 19) % 100) / 100f * w + sin(clock * 2.3f + i) * 14f
                    val py = groundY - ((clock * (62f + i * 9f) + i * 109f) % groundY)
                    solidPaint.color = (baseAlpha shl 24) or colors[i % colors.size]
                    canvas.drawRect(px, py, px + 6f, py + 6f, solidPaint)
                }
            }

            3 -> { // Drifting horizontal motes (dust, steam, wisps, synth sparks)
                for (i in 0 until count) {
                    val px = w - ((clock * (42f + i * 6f) + i * 113f) % (w + 16f))
                    val py = ((i * 73 + 15) % 90) / 100f * groundY + sin(clock * 1.8f + i) * 14f
                    solidPaint.color = (baseAlpha shl 24) or colors[i % colors.size]
                    canvas.drawRect(px, py, px + 6f, py + 5f, solidPaint)
                }
            }

            4 -> { // Twinkling cosmic stardust / fireflies / prism glints
                for (i in 0 until count + 2) {
                    val px = w - ((clock * (38f + i * 5f) + i * 127f) % (w + 16f))
                    val py = ((i * 67 + 11) % 88) / 100f * groundY + sin(clock * 2.0f + i * 1.3f) * 12f
                    val tw = 0.45f + 0.55f * sin(clock * 3.4f + i * 1.7f)
                    val pa = (baseAlpha * tw).roundToInt().coerceIn(0, 255)
                    solidPaint.color = (pa shl 24) or colors[i % colors.size]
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
