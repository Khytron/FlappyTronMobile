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
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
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
        val particleStyle: Int, // 0=none, 1=falling, 2=rising, 3=drifting, 4=sparkle, 5=birds, 6=rain streaks, 7=bubbles
        val particleColors: IntArray,
        val hasMovingStars: Boolean = false,
        val hasShootingStars: Boolean = false,
    )

    private class BiomeBitmaps(
        val spec: BiomeSpec,
        val bg: Bitmap,
        val pipe: Bitmap,
        val pipeTop: Bitmap,
        val ground: Bitmap,
    )

    private val biomeSpecs: Array<BiomeSpec> = arrayOf(
        // 0 (0): Sunny Meadow — subtle distant animated birds gliding across the sky!
        BiomeSpec(0xFF4EC0CA.toInt(), 0xFFDED895.toInt(), R.drawable.bg_sky, R.drawable.pipe, R.drawable.ground_tile, 5, intArrayOf(0x275B68, 0xE8F6F8)),
        // 1 (40): Amber Autumn
        BiomeSpec(0xFFD66843.toInt(), 0xFFB57B4C.toInt(), R.drawable.bg_biome_1, R.drawable.pipe_biome_1, R.drawable.ground_biome_1, 1, intArrayOf(0xFFD24C, 0xFF6B2B, 0xD9381E)),
        // 2 (80): Abyssal Magma / Underworld
        BiomeSpec(0xFF1A0810.toInt(), 0xFF2C151B.toInt(), R.drawable.bg_biome_2, R.drawable.pipe_biome_2, R.drawable.ground_biome_2, 2, intArrayOf(0xFF8C24, 0xFFE066)),
        // 3 (120): Astral Void / Crystal Rift
        BiomeSpec(0xFF090616.toInt(), 0xFFD4C9A1.toInt(), R.drawable.bg_biome_3, R.drawable.pipe_biome_3, R.drawable.ground_biome_3, 3, intArrayOf(0xE48CFF, 0xFFFFFF), hasMovingStars = true, hasShootingStars = true),
        // 4 (160): Celestial Aurora Sanctuary
        BiomeSpec(0xFF061326.toInt(), 0xFF1B4157.toInt(), R.drawable.bg_biome_4, R.drawable.pipe_biome_4, R.drawable.ground_biome_4, 4, intArrayOf(0xFFE57F, 0x52FFBE, 0xFFFFFF), hasMovingStars = true, hasShootingStars = true),
        // 5 (200): Sakura Spring
        BiomeSpec(0xFFF598B8.toInt(), 0xFFD4B09B.toInt(), R.drawable.bg_biome_5, R.drawable.pipe_biome_5, R.drawable.ground_biome_5, 1, intArrayOf(0xFFD1E3, 0xFF9EC0, 0xFFFFFF)),
        // 6 (240): Sunken Atlantis — rising translucent bubbles with white highlight glints!
        BiomeSpec(0xFF0A3A52.toInt(), 0xFFC2B280.toInt(), R.drawable.bg_biome_6, R.drawable.pipe_biome_6, R.drawable.ground_biome_6, 7, intArrayOf(0xA6FFF5, 0xFFFFFF)),
        // 7 (280): Golden Pharaoh Sands
        BiomeSpec(0xFF2C6BB0.toInt(), 0xFFE0BC75.toInt(), R.drawable.bg_biome_7, R.drawable.pipe_biome_7, R.drawable.ground_biome_7, 3, intArrayOf(0xFFF0B3, 0xE8B65A)),
        // 8 (320): Emerald Rainforest
        BiomeSpec(0xFF1C5C4A.toInt(), 0xFF5C4028.toInt(), R.drawable.bg_biome_8, R.drawable.pipe_biome_8, R.drawable.ground_biome_8, 4, intArrayOf(0xCCFF66, 0x7AF2FF)),
        // 9 (360): Glacier Peaks
        BiomeSpec(0xFF245C8C.toInt(), 0xFFD8F1FA.toInt(), R.drawable.bg_biome_9, R.drawable.pipe_biome_9, R.drawable.ground_biome_9, 1, intArrayOf(0xFFFFFF, 0xCCF5FF), hasMovingStars = true),
        // 10 (400): Cyberpunk Neon City — sleek neon rain streaks + moving stars
        BiomeSpec(0xFF090418.toInt(), 0xFF18162E.toInt(), R.drawable.bg_biome_10, R.drawable.pipe_biome_10, R.drawable.ground_biome_10, 6, intArrayOf(0x00F5FF, 0xFF2E93), hasMovingStars = true),
        // 11 (440): Bioluminescent Mushroom Cavern
        BiomeSpec(0xFF0A0C24.toInt(), 0xFF1F2A4D.toInt(), R.drawable.bg_biome_11, R.drawable.pipe_biome_11, R.drawable.ground_biome_11, 2, intArrayOf(0x45F5D8, 0xFF70D9), hasMovingStars = true),
        // 12 (480): Steampunk Skyworks
        BiomeSpec(0xFF7A5B47.toInt(), 0xFF6E5442.toInt(), R.drawable.bg_biome_12, R.drawable.pipe_biome_12, R.drawable.ground_biome_12, 3, intArrayOf(0xFFF2D4, 0xFFE099)),
        // 13 (520): Candy Kingdom
        BiomeSpec(0xFF6ED8FF.toInt(), 0xFFF2C48D.toInt(), R.drawable.bg_biome_13, R.drawable.pipe_biome_13, R.drawable.ground_biome_13, 1, intArrayOf(0xFF5E9C, 0xFFD24C, 0x5CE1FF)),
        // 14 (560): Haunted Midnight Manor
        BiomeSpec(0xFF0D0B1A.toInt(), 0xFF353547.toInt(), R.drawable.bg_biome_14, R.drawable.pipe_biome_14, R.drawable.ground_biome_14, 3, intArrayOf(0x82FF70, 0xD6E8FF), hasMovingStars = true),
        // 15 (600): Toxic Wasteland
        BiomeSpec(0xFF2E3818.toInt(), 0xFF424739.toInt(), R.drawable.bg_biome_15, R.drawable.pipe_biome_15, R.drawable.ground_biome_15, 2, intArrayOf(0xA8FF2E, 0xFFD82E)),
        // 16 (640): Crystalline Geode Cavern
        BiomeSpec(0xFF10183D.toInt(), 0xFF2E3F73.toInt(), R.drawable.bg_biome_16, R.drawable.pipe_biome_16, R.drawable.ground_biome_16, 4, intArrayOf(0x70E8FF, 0xFF85DF, 0xFFFFFF), hasMovingStars = true),
        // 17 (680): Red Mars Colony
        BiomeSpec(0xFF6E281C.toInt(), 0xFF9E4229.toInt(), R.drawable.bg_biome_17, R.drawable.pipe_biome_17, R.drawable.ground_biome_17, 3, intArrayOf(0xFFB28A, 0xE88F61), hasMovingStars = true),
        // 18 (720): Stormy Thunder Peaks — sleek slanted/vertical rain streaks
        BiomeSpec(0xFF151D29.toInt(), 0xFF323E4F.toInt(), R.drawable.bg_biome_18, R.drawable.pipe_biome_18, R.drawable.ground_biome_18, 6, intArrayOf(0xA6D8FF, 0xD4EAFF)),
        // 19 (760): Synthwave Outrun
        BiomeSpec(0xFF12042B.toInt(), 0xFF1A0838.toInt(), R.drawable.bg_biome_19, R.drawable.pipe_biome_19, R.drawable.ground_biome_19, 3, intArrayOf(0x00F5FF, 0xFF2E93, 0xFFF066), hasMovingStars = true, hasShootingStars = true),
        // 20 (800): Floating Sky Citadel — subtle distant sky birds above the clouds!
        BiomeSpec(0xFF1F75DB.toInt(), 0xFFDCEAF7.toInt(), R.drawable.bg_biome_20, R.drawable.pipe_biome_20, R.drawable.ground_biome_20, 5, intArrayOf(0xFFFFFF, 0xFFE484)),
        // 21 (840): Bamboo Mist Highlands
        BiomeSpec(0xFF4B8F7C.toInt(), 0xFF7A8C7D.toInt(), R.drawable.bg_biome_21, R.drawable.pipe_biome_21, R.drawable.ground_biome_21, 3, intArrayOf(0xC8FFC2, 0xFFFFFF)),
        // 22 (880): Solar Corona
        BiomeSpec(0xFF4D0E04.toInt(), 0xFFB83E0E.toInt(), R.drawable.bg_biome_22, R.drawable.pipe_biome_22, R.drawable.ground_biome_22, 2, intArrayOf(0xFFF275, 0xFFFFFF, 0xFF8C1A)),
        // 23 (920): Quantum Matrix — sleek falling digital green code streaks + moving stars
        BiomeSpec(0xFF020A05.toInt(), 0xFF0A1F12.toInt(), R.drawable.bg_biome_23, R.drawable.pipe_biome_23, R.drawable.ground_biome_23, 6, intArrayOf(0x38FF85, 0xC8FFD8), hasMovingStars = true),
        // 24 (960): Event Horizon Singularity
        BiomeSpec(0xFF04030A.toInt(), 0xFF1A1429.toInt(), R.drawable.bg_biome_24, R.drawable.pipe_biome_24, R.drawable.ground_biome_24, 4, intArrayOf(0xFFBE4F, 0xFFFFFF, 0xB8D8FF), hasMovingStars = true, hasShootingStars = true),
        // 25 (1000+): Ascended Prismatic Infinity
        BiomeSpec(0xFF0A0E2B.toInt(), 0xFF1F2B54.toInt(), R.drawable.bg_biome_25, R.drawable.pipe_biome_25, R.drawable.ground_biome_25, 4, intArrayOf(0xFFE882, 0x52FFBE, 0xFF75C3, 0x5CE1FF), hasMovingStars = true, hasShootingStars = true),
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
    private var ambientClockSeconds = 0f

    // Zero-allocation Bird Juice state (velocity tilt, feather/impact particles, micro screen shake)
    private class JuiceParticle {
        var x = 0f
        var y = 0f
        var vx = 0f
        var vy = 0f
        var age = 1f
        var maxAge = 0.35f
        var sizePx = 7f
        var colorRgb = 0xFFFFFF
        val active: Boolean get() = age < maxAge
    }

    private val juiceParticles = Array(24) { JuiceParticle() }
    private var juiceCursor = 0
    private var birdTiltDeg = 0f
    private var shakeTimer = 0f
    private var lastFlapEventId = engine.flapEventId
    private var lastHitEventId = engine.hitEventId
    private var lastGroundHitEventId = engine.groundHitEventId
    private var groundSquashTimer = 0f
    private var groundCrackTimer = 0f
    private var groundCrackWorldX = 0f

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
            val clampedDt = dt.coerceIn(0f, 0.033f)
            if (engine.phase == GamePhase.MENU || engine.phase == GamePhase.PLAYING) {
                ambientClockSeconds += clampedDt
            }
            engine.update(dt)
            updateBirdJuice(clampedDt)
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

        // Apply damped micro screen-shake on collision impact
        val isShaking = shakeTimer > 0f
        if (isShaking) {
            val ratio = (shakeTimer / SHAKE_DURATION).coerceIn(0f, 1f)
            val amp = 11f * ratio
            val sx = sin(ambientClockSeconds * 95f + shakeTimer * 180f) * amp
            val sy = sin(ambientClockSeconds * 118f + shakeTimer * 145f) * amp * 0.7f
            canvas.save()
            canvas.translate(sx, sy)
        }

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
                FlappyGameEngine.computeGhostPipeAlpha(clock, pipe.ghostPhase, engine.hardMode)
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

        // 4b. Subtle pixel floor crack after slamming into the ground
        drawGroundCrack(canvas, centerX, groundTopScreenY, ppu)

        // 4c. Zero-allocation feather puffs, ground-skid dust & collision spark particles
        drawJuiceParticles(canvas, centerX, centerY, ppu)

        // 5. Bird sprite (with smooth velocity-based pitch tilt & subtle ground-slam squash)
        val birdCenterX = centerX + engine.birdX * ppu
        val birdCenterY = centerY - engine.birdY * ppu
        val birdScale = engine.effectiveBirdScale
        val birdW = (FlappyGameEngine.BIRD_WIDTH * birdScale * ppu).roundToInt().coerceAtLeast(1)
        val birdH = (FlappyGameEngine.BIRD_HEIGHT * birdScale * ppu).roundToInt().coerceAtLeast(1)
        val birdLeft = (birdCenterX - birdW * 0.5f).roundToInt()
        val birdTop = (birdCenterY - birdH * 0.5f).roundToInt()

        if (engine.activeModifier != GameModifier.NONE) {
            drawModifierBirdEffect(
                canvas = canvas,
                modifier = engine.activeModifier,
                cx = birdCenterX,
                cy = birdCenterY,
                birdW = birdW.toFloat(),
                clock = clock,
                isHardMode = engine.hardMode,
            )
        }

        spritePaint.alpha = if (engine.immune) {
            val blinkPhase = ((currentFrameNanos / 80_000_000L) % 2L) == 0L
            if (blinkPhase) 115 else 255
        } else {
            255
        }
        val frame = birdFrames[engine.wingFrameIndex.coerceIn(0, birdFrames.lastIndex)]
        dstRect.set(birdLeft, birdTop, birdLeft + birdW, birdTop + birdH)
        canvas.save()
        if (groundSquashTimer > 0f) {
            val sq = (groundSquashTimer / GROUND_SQUASH_DURATION).coerceIn(0f, 1f)
            canvas.scale(1f + 0.28f * sq, 1f - 0.28f * sq, birdCenterX, birdCenterY)
        }
        canvas.rotate(birdTiltDeg, birdCenterX, birdCenterY)
        canvas.drawBitmap(frame, null, dstRect, spritePaint)
        canvas.restore()
        spritePaint.alpha = 255

        if (isShaking) {
            canvas.restore()
        }

        if (engine.activeModifier != GameModifier.NONE) {
            drawModifierBorderAndOverlay(
                canvas = canvas,
                modifier = engine.activeModifier,
                w = w.toFloat(),
                h = h.toFloat(),
                clock = clock,
                isHardMode = engine.hardMode,
            )
        }
    }

    private fun drawLayeredBorderGlow(
        canvas: Canvas,
        w: Float,
        h: Float,
        rgbColor: Int,
        pulseAlpha: Int,
        outerStroke: Float = 18f,
        innerStroke: Float = 6f,
    ) {
        val clamped = pulseAlpha.coerceIn(0, 220)
        val outerAlpha = (clamped * 0.38f).roundToInt().coerceIn(0, 255)
        strokePaint.color = (outerAlpha shl 24) or rgbColor
        strokePaint.strokeWidth = outerStroke
        val outerInset = outerStroke * 0.5f
        canvas.drawRect(outerInset, outerInset, w - outerInset, h - outerInset, strokePaint)

        strokePaint.color = (clamped shl 24) or rgbColor
        strokePaint.strokeWidth = innerStroke
        val innerInset = innerStroke * 0.5f
        canvas.drawRect(innerInset, innerInset, w - innerInset, h - innerInset, strokePaint)
    }

    private fun drawModifierBirdEffect(
        canvas: Canvas,
        modifier: GameModifier,
        cx: Float,
        cy: Float,
        birdW: Float,
        clock: Float,
        isHardMode: Boolean,
    ) {
        val speedMul = if (isHardMode) 1.32f else 1.0f
        when (modifier) {
            GameModifier.MOVING_PIPES -> {
                val color = 0xFF9F1C
                val pulse = 1.0f + 0.08f * sin(clock * 6f * speedMul)
                val r = birdW * 0.68f * pulse
                solidPaint.color = 0x33FF9F1C
                canvas.drawCircle(cx, cy, r, solidPaint)
                strokePaint.color = 0xAAFF9F1C.toInt()
                strokePaint.strokeWidth = 3f
                canvas.drawCircle(cx, cy, r, strokePaint)

                // Up / down vertical pixel chevrons flanking the ring
                val bob = sin(clock * 7f * speedMul) * 5f
                solidPaint.color = (0xCC shl 24) or color
                val topY = cy - r - 12f + bob
                canvas.drawRect(cx - 3f, topY - 4f, cx + 3f, topY, solidPaint)
                canvas.drawRect(cx - 7f, topY, cx + 7f, topY + 3f, solidPaint)
                val botY = cy + r + 12f - bob
                canvas.drawRect(cx - 7f, botY - 3f, cx + 7f, botY, solidPaint)
                canvas.drawRect(cx - 3f, botY, cx + 3f, botY + 4f, solidPaint)
            }

            GameModifier.VARIABLE_SPACING -> {
                val ox = sin(clock * 5.2f * speedMul) * 6f
                val oy = cos(clock * 4.4f * speedMul) * 4f
                solidPaint.color = 0x2BFF3DF5
                canvas.drawCircle(cx - ox, cy + oy, birdW * 0.66f, solidPaint)
                solidPaint.color = 0x2B00F5FF
                canvas.drawCircle(cx + ox, cy - oy, birdW * 0.62f, solidPaint)
                strokePaint.color = 0x99FF3DF5.toInt()
                strokePaint.strokeWidth = 3f
                canvas.drawCircle(cx - ox, cy + oy, birdW * 0.66f, strokePaint)
                strokePaint.color = 0x8800F5FF.toInt()
                canvas.drawCircle(cx + ox, cy - oy, birdW * 0.62f, strokePaint)
            }

            GameModifier.STRONG_GRAVITY -> {
                val pulse = 1.0f + 0.10f * sin(clock * 8f * speedMul)
                val r = birdW * 0.70f * pulse
                solidPaint.color = 0x3DFF3B30
                canvas.drawCircle(cx, cy, r, solidPaint)
                strokePaint.color = 0xBBFF3B30.toInt()
                strokePaint.strokeWidth = 4f
                canvas.drawCircle(cx, cy, r, strokePaint)

                // 4 tiny falling downward red gravity streaks around the bird
                for (i in 0 until 4) {
                    val phase = (clock * 2.6f * speedMul + i * 0.25f) % 1f
                    val sx = cx + (i - 1.5f) * (birdW * 0.42f)
                    val sy = cy - birdW * 0.45f + phase * birdW * 1.35f
                    val alpha = ((1f - phase) * 210f).roundToInt().coerceIn(0, 255)
                    solidPaint.color = (alpha shl 24) or 0xFF5A4E
                    canvas.drawRect(sx - 2f, sy, sx + 2f, sy + 10f, solidPaint)
                }
            }

            GameModifier.LOW_GRAVITY -> {
                val pulse = 1.0f + 0.10f * sin(clock * 3.8f * speedMul)
                val r = birdW * 0.74f * pulse
                solidPaint.color = 0x3DB8A6FF
                canvas.drawCircle(cx, cy, r, solidPaint)
                strokePaint.color = 0x99E4DCFF.toInt()
                strokePaint.strokeWidth = 3f
                canvas.drawCircle(cx, cy, r, strokePaint)

                // 4 gently rising pale-silver moon dust pixels
                for (i in 0 until 4) {
                    val phase = (clock * 1.4f * speedMul + i * 0.25f) % 1f
                    val sx = cx + (i - 1.5f) * (birdW * 0.42f) + sin(clock * 3f + i) * 5f
                    val sy = cy + birdW * 0.48f - phase * birdW * 1.35f
                    val alpha = ((1f - phase) * 215f).roundToInt().coerceIn(0, 255)
                    solidPaint.color = (alpha shl 24) or 0xF0EEFF
                    canvas.drawRect(sx - 3f, sy - 3f, sx + 3f, sy + 3f, solidPaint)
                }
            }

            GameModifier.TINY_BIRD -> {
                val pulse = 1.0f + 0.16f * sin(clock * 8.5f * speedMul)
                val r = (birdW * 0.95f * pulse).coerceAtLeast(26f)
                solidPaint.color = 0x453BFF9C
                canvas.drawCircle(cx, cy, r, solidPaint)
                strokePaint.color = 0xDD3BFF9C.toInt()
                strokePaint.strokeWidth = 3f
                canvas.drawCircle(cx, cy, r, strokePaint)

                // 4 cardinal diamond glints so the tiny bird stays crystal clear to track
                val dist = r + 7f
                solidPaint.color = 0xE6C8FFE4.toInt()
                canvas.drawRect(cx - 3f, cy - dist - 3f, cx + 3f, cy - dist + 3f, solidPaint)
                canvas.drawRect(cx - 3f, cy + dist - 3f, cx + 3f, cy + dist + 3f, solidPaint)
                canvas.drawRect(cx - dist - 3f, cy - 3f, cx - dist + 3f, cy + 3f, solidPaint)
                canvas.drawRect(cx + dist - 3f, cy - 3f, cx + dist + 3f, cy + 3f, solidPaint)
            }

            GameModifier.GIANT_BIRD -> {
                val pulse = 1.0f + 0.08f * sin(clock * 5.8f * speedMul)
                val r = birdW * 0.66f * pulse
                solidPaint.color = 0x3DFF6B2B
                canvas.drawCircle(cx, cy, r, solidPaint)

                // Expanding shockwave ring
                val wave = (clock * 1.15f * speedMul) % 1f
                val waveR = r + wave * birdW * 0.34f
                val waveAlpha = ((1f - wave) * 185f).roundToInt().coerceIn(0, 255)
                strokePaint.color = (waveAlpha shl 24) or 0xFFB347
                strokePaint.strokeWidth = 4f
                canvas.drawCircle(cx, cy, waveR, strokePaint)
            }

            GameModifier.TURBO_RUSH -> {
                val pulse = 1.0f + 0.14f * sin(clock * 12f * speedMul)
                val r = birdW * 0.68f * pulse
                solidPaint.color = 0x4DFFAE00
                canvas.drawCircle(cx, cy, r, solidPaint)
                strokePaint.color = 0xCCFFF099.toInt()
                strokePaint.strokeWidth = 3f
                canvas.drawCircle(cx, cy, r, strokePaint)

                // 3 fiery afterburner streaks trailing behind the bird
                for (i in 0 until 3) {
                    val flicker = 0.65f + 0.35f * sin(clock * 22f + i * 2.1f)
                    val len = birdW * (0.65f + i * 0.24f) * flicker
                    val sy = cy + (i - 1) * (birdW * 0.20f)
                    val sx = cx - birdW * 0.42f
                    solidPaint.color = if (i == 1) 0xD9FFF5B3.toInt() else 0xCCFF8800.toInt()
                    canvas.drawRect(sx - len, sy - 3f, sx, sy + 3f, solidPaint)
                }
            }

            GameModifier.WIND_GUST -> {
                val r = birdW * 0.72f
                solidPaint.color = 0x2F7CF7FF
                canvas.drawCircle(cx, cy, r, solidPaint)
                strokePaint.color = 0x99A6FAFF.toInt()
                strokePaint.strokeWidth = 3f
                canvas.drawCircle(cx, cy, r * (0.94f + 0.08f * sin(clock * 7f)), strokePaint)

                // 3 orbiting wind wisps swirling around the bird
                for (i in 0 until 3) {
                    val ang = clock * 4.8f * speedMul + i * 2.0944f
                    val wx = cx + cos(ang) * (r + 5f)
                    val wy = cy + sin(ang) * (r * 0.85f + 3f)
                    solidPaint.color = 0xCCE8FDFF.toInt()
                    canvas.drawRect(wx - 6f, wy - 2f, wx + 6f, wy + 2f, solidPaint)
                }
            }

            GameModifier.GHOST_PIPES -> {
                val pulse = 1.0f + 0.12f * sin(clock * 3.2f * speedMul)
                val r = birdW * 0.72f * pulse
                solidPaint.color = 0x42A855F7
                canvas.drawCircle(cx, cy, r, solidPaint)

                // 3 slow orbiting spectral violet wisp pixels
                for (i in 0 until 3) {
                    val ang = clock * 2.4f * speedMul + i * 2.0944f
                    val wx = cx + cos(ang) * (r + 4f)
                    val wy = cy + sin(ang) * (r + 4f)
                    val tw = 0.55f + 0.45f * sin(clock * 5f + i * 1.7f)
                    val alpha = (tw * 215f).roundToInt().coerceIn(0, 255)
                    solidPaint.color = (alpha shl 24) or 0xE9D5FF
                    canvas.drawRect(wx - 3.5f, wy - 3.5f, wx + 3.5f, wy + 3.5f, solidPaint)
                }
            }

            GameModifier.DOUBLE_POINTS -> {
                // Signature glowing yellow-gold circle + inner shimmer ring + 3 orbiting gold stars
                val auraPulse = 1.0f + 0.14f * sin(clock * 7f * speedMul)
                val r = birdW * 0.72f * auraPulse
                solidPaint.color = 0x59FFD447
                canvas.drawCircle(cx, cy, r, solidPaint)
                strokePaint.color = 0xB8FFF3A8.toInt()
                strokePaint.strokeWidth = 3f
                canvas.drawCircle(cx, cy, r * 0.86f, strokePaint)

                for (i in 0 until 3) {
                    val ang = clock * 3.4f * speedMul + i * 2.0944f
                    val sx = cx + cos(ang) * (r + 6f)
                    val sy = cy + sin(ang) * (r + 6f)
                    solidPaint.color = 0xF0FFF5B8.toInt()
                    canvas.drawRect(sx - 4f, sy - 1.5f, sx + 4f, sy + 1.5f, solidPaint)
                    canvas.drawRect(sx - 1.5f, sy - 4f, sx + 1.5f, sy + 4f, solidPaint)
                }
            }

            GameModifier.TIGHT_SQUEEZE -> {
                val pulse = 1.0f + 0.06f * sin(clock * 9f * speedMul)
                val r = birdW * 0.58f * pulse
                solidPaint.color = 0x33FF2E63
                canvas.drawCircle(cx, cy, r, solidPaint)
                strokePaint.color = 0xDDFF2E63.toInt()
                strokePaint.strokeWidth = 3.5f
                canvas.drawCircle(cx, cy, r, strokePaint)
            }

            GameModifier.HYPER_FLAP -> {
                val pulse = 1.0f + 0.15f * sin(clock * 11f * speedMul)
                val r = birdW * 0.68f * pulse
                solidPaint.color = 0x42C8FF00
                canvas.drawCircle(cx, cy, r, solidPaint)
                strokePaint.color = 0xC8EEFF80.toInt()
                strokePaint.strokeWidth = 3f
                canvas.drawCircle(cx, cy, r, strokePaint)

                // 4 snappy alternating electric-lime pixel sparks
                val snap = ((clock * 10f * speedMul).toInt() % 2)
                solidPaint.color = 0xE6F4FFB3.toInt()
                for (i in 0 until 4) {
                    val ang = i * 1.5708f + snap * 0.7854f
                    val sx = cx + cos(ang) * (r + 7f)
                    val sy = cy + sin(ang) * (r + 7f)
                    canvas.drawRect(sx - 3f, sy - 3f, sx + 3f, sy + 3f, solidPaint)
                }
            }

            GameModifier.STAIRCASE -> {
                val pulse = 1.0f + 0.08f * sin(clock * 5.2f * speedMul)
                val r = birdW * 0.68f * pulse
                solidPaint.color = 0x383B82F6
                canvas.drawCircle(cx, cy, r, solidPaint)
                strokePaint.color = 0xB893C5FD.toInt()
                strokePaint.strokeWidth = 3f
                canvas.drawCircle(cx, cy, r, strokePaint)

                // Subtle stepped pixel chevron trail behind the bird
                for (i in 1..3) {
                    val alpha = (210 - i * 48).coerceIn(40, 220)
                    solidPaint.color = (alpha shl 24) or 0x60A5FA
                    val tx = cx - r - i * 11f
                    val ty = cy + (i - 2) * 8f
                    canvas.drawRect(tx - 5f, ty - 3f, tx + 5f, ty + 3f, solidPaint)
                }
            }

            GameModifier.PULSE_GAPS -> {
                val breath = 0.5f + 0.5f * sin(clock * engine.pulseGapFrequency)
                val rOuter = birdW * (0.64f + 0.24f * breath)
                val rInner = birdW * (0.50f + 0.14f * (1f - breath))
                solidPaint.color = 0x3814F195
                canvas.drawCircle(cx, cy, rOuter, solidPaint)
                strokePaint.color = 0xCC14F195.toInt()
                strokePaint.strokeWidth = 3.5f
                canvas.drawCircle(cx, cy, rOuter, strokePaint)
                strokePaint.color = 0x99B3FFE0.toInt()
                strokePaint.strokeWidth = 2.5f
                canvas.drawCircle(cx, cy, rInner, strokePaint)
            }

            GameModifier.SLOW_MOTION -> {
                val r = birdW * 0.72f
                solidPaint.color = 0x385CE1FF
                canvas.drawCircle(cx, cy, r, solidPaint)
                strokePaint.color = 0xAA5CE1FF.toInt()
                strokePaint.strokeWidth = 3f
                canvas.drawCircle(cx, cy, r, strokePaint)

                // Slow-orbiting chrono clock-tick dot around the bird
                val ang = clock * 1.4f * speedMul
                val tx = cx + cos(ang) * r
                val ty = cy + sin(ang) * r
                solidPaint.color = 0xF0E6FAFF.toInt()
                canvas.drawRect(tx - 4f, ty - 4f, tx + 4f, ty + 4f, solidPaint)
            }

            GameModifier.NONE -> Unit
        }
    }

    private fun drawModifierBorderAndOverlay(
        canvas: Canvas,
        modifier: GameModifier,
        w: Float,
        h: Float,
        clock: Float,
        isHardMode: Boolean,
    ) {
        val speedMul = if (isHardMode) 1.32f else 1.0f
        val hardBoost = if (isHardMode) 22 else 0
        when (modifier) {
            GameModifier.MOVING_PIPES -> {
                val alpha = (((0.42f + 0.22f * sin(clock * 4.5f * speedMul)) * 255f).roundToInt() + hardBoost).coerceIn(55, 210)
                drawLayeredBorderGlow(canvas, w, h, 0xFF9F1C, alpha)
                // Gliding vertical motion ticks along left & right edges
                solidPaint.color = (alpha shl 24) or 0xFFD27F
                for (i in 0 until 4) {
                    val y = ((clock * (90f + i * 18f) * speedMul + i * h * 0.25f) % (h - 60f)) + 30f
                    val yR = h - y
                    canvas.drawRect(10f, y - 14f, 16f, y + 14f, solidPaint)
                    canvas.drawRect(w - 16f, yR - 14f, w - 10f, yR + 14f, solidPaint)
                }
            }

            GameModifier.VARIABLE_SPACING -> {
                val alpha = (((0.42f + 0.26f * sin(clock * 6.0f * speedMul)) * 255f).roundToInt() + hardBoost).coerceIn(55, 210)
                drawLayeredBorderGlow(canvas, w, h, 0xFF3DF5, alpha)
                // Shifting cyan corner L-brackets
                val shift = sin(clock * 5.5f * speedMul) * 8f
                val arm = 36f
                val thick = 6f
                solidPaint.color = ((alpha * 0.9f).roundToInt().coerceIn(0, 255) shl 24) or 0x00F5FF
                // Top-left
                canvas.drawRect(12f + shift, 12f, 12f + shift + arm, 12f + thick, solidPaint)
                canvas.drawRect(12f, 12f + shift, 12f + thick, 12f + shift + arm, solidPaint)
                // Top-right
                canvas.drawRect(w - 12f - shift - arm, 12f, w - 12f - shift, 12f + thick, solidPaint)
                canvas.drawRect(w - 12f - thick, 12f - shift, w - 12f, 12f - shift + arm, solidPaint)
                // Bottom-left
                canvas.drawRect(12f - shift, h - 12f - thick, 12f - shift + arm, h - 12f, solidPaint)
                canvas.drawRect(12f, h - 12f + shift - arm, 12f + thick, h - 12f + shift, solidPaint)
                // Bottom-right
                canvas.drawRect(w - 12f + shift - arm, h - 12f - thick, w - 12f + shift, h - 12f, solidPaint)
                canvas.drawRect(w - 12f - thick, h - 12f - shift - arm, w - 12f, h - 12f - shift, solidPaint)
            }

            GameModifier.STRONG_GRAVITY -> {
                val alpha = (((0.48f + 0.24f * sin(clock * 6.5f * speedMul)) * 255f).roundToInt() + hardBoost).coerceIn(65, 215)
                drawLayeredBorderGlow(canvas, w, h, 0xFF3B30, alpha, outerStroke = 22f, innerStroke = 7f)
                // Reinforced glowing bottom gravity weight bar
                solidPaint.color = ((alpha * 0.65f).roundToInt().coerceIn(0, 255) shl 24) or 0xFF3B30
                canvas.drawRect(0f, h - 18f, w, h, solidPaint)
            }

            GameModifier.LOW_GRAVITY -> {
                val alpha = (((0.38f + 0.20f * sin(clock * 2.8f * speedMul)) * 255f).roundToInt() + hardBoost).coerceIn(45, 195)
                drawLayeredBorderGlow(canvas, w, h, 0xB8A6FF, alpha, outerStroke = 20f, innerStroke = 5f)
            }

            GameModifier.TINY_BIRD -> {
                val alpha = (((0.44f + 0.22f * sin(clock * 5.2f * speedMul)) * 255f).roundToInt() + hardBoost).coerceIn(55, 210)
                drawLayeredBorderGlow(canvas, w, h, 0x3BFF9C, alpha)
                // Precision corner reticle ticks
                val t = 28f
                val th = 5f
                solidPaint.color = (alpha shl 24) or 0xB3FFD6
                canvas.drawRect(14f, 14f, 14f + t, 14f + th, solidPaint)
                canvas.drawRect(14f, 14f, 14f + th, 14f + t, solidPaint)
                canvas.drawRect(w - 14f - t, 14f, w - 14f, 14f + th, solidPaint)
                canvas.drawRect(w - 14f - th, 14f, w - 14f, 14f + t, solidPaint)
                canvas.drawRect(14f, h - 14f - th, 14f + t, h - 14f, solidPaint)
                canvas.drawRect(14f, h - 14f - t, 14f + th, h - 14f, solidPaint)
                canvas.drawRect(w - 14f - t, h - 14f - th, w - 14f, h - 14f, solidPaint)
                canvas.drawRect(w - 14f - th, h - 14f - t, w - 14f, h - 14f, solidPaint)
            }

            GameModifier.GIANT_BIRD -> {
                val alpha = (((0.46f + 0.22f * sin(clock * 4.8f * speedMul)) * 255f).roundToInt() + hardBoost).coerceIn(60, 215)
                drawLayeredBorderGlow(canvas, w, h, 0xFF6B2B, alpha, outerStroke = 24f, innerStroke = 8f)
            }

            GameModifier.TURBO_RUSH -> {
                val alpha = (((0.48f + 0.26f * sin(clock * 9.5f * speedMul)) * 255f).roundToInt() + hardBoost).coerceIn(65, 218)
                drawLayeredBorderGlow(canvas, w, h, 0xFFAE00, alpha, outerStroke = 20f, innerStroke = 6f)
                // Crisp horizontal speed lines zipping along top & bottom edges
                for (i in 0 until 6) {
                    val len = 70f + (i % 3) * 34f
                    val speed = (680f + (i % 3) * 160f) * speedMul
                    val x = w - ((clock * speed + i * 240f) % (w + len))
                    val y = if (i % 2 == 0) 22f + (i / 2) * 14f else h - 24f - (i / 2) * 14f
                    solidPaint.color = ((alpha * 0.85f).roundToInt().coerceIn(0, 255) shl 24) or (if (i % 2 == 0) 0xFFF5CC else 0xFFD04D)
                    canvas.drawRect(x, y, x + len, y + 4f, solidPaint)
                }
            }

            GameModifier.WIND_GUST -> {
                val windStrength = (abs(engine.currentWindForce) / 5.6f).coerceIn(0f, 1f)
                val alpha = (((0.32f + 0.42f * windStrength) * 255f).roundToInt() + hardBoost).coerceIn(50, 215)
                drawLayeredBorderGlow(canvas, w, h, 0x7CF7FF, alpha)
            }

            GameModifier.GHOST_PIPES -> {
                val alpha = (((0.34f + 0.26f * sin(clock * 2.5f * speedMul)) * 255f).roundToInt() + hardBoost).coerceIn(45, 200)
                drawLayeredBorderGlow(canvas, w, h, 0xA855F7, alpha, outerStroke = 22f, innerStroke = 6f)
            }

            GameModifier.DOUBLE_POINTS -> {
                val alpha = (((0.42f + 0.24f * sin(clock * 5.0f * speedMul)) * 255f).roundToInt() + hardBoost).coerceIn(55, 210)
                drawLayeredBorderGlow(canvas, w, h, 0xFFD447, alpha, outerStroke = 20f, innerStroke = 6f)
                // Twinkling gold corner sparkles
                val tw = 0.45f + 0.55f * sin(clock * 6.5f * speedMul)
                val spA = (tw * 230f).roundToInt().coerceIn(0, 255)
                solidPaint.color = (spA shl 24) or 0xFFF5B8
                val inset = 22f
                // Top-left
                canvas.drawRect(inset - 8f, inset - 2f, inset + 8f, inset + 2f, solidPaint)
                canvas.drawRect(inset - 2f, inset - 8f, inset + 2f, inset + 8f, solidPaint)
                // Top-right
                canvas.drawRect(w - inset - 8f, inset - 2f, w - inset + 8f, inset + 2f, solidPaint)
                canvas.drawRect(w - inset - 2f, inset - 8f, w - inset + 2f, inset + 8f, solidPaint)
                // Bottom-left
                canvas.drawRect(inset - 8f, h - inset - 2f, inset + 8f, h - inset + 2f, solidPaint)
                canvas.drawRect(inset - 2f, h - inset - 8f, inset + 2f, h - inset + 8f, solidPaint)
                // Bottom-right
                canvas.drawRect(w - inset - 8f, h - inset - 2f, w - inset + 8f, h - inset + 2f, solidPaint)
                canvas.drawRect(w - inset - 2f, h - inset - 8f, w - inset + 2f, h - inset + 8f, solidPaint)
            }

            GameModifier.TIGHT_SQUEEZE -> {
                val sq = 0.5f + 0.5f * sin(clock * 6.2f * speedMul)
                val alpha = (((0.40f + 0.28f * sq) * 255f).roundToInt() + hardBoost).coerceIn(55, 215)
                drawLayeredBorderGlow(canvas, w, h, 0xFF2E63, alpha, outerStroke = 18f, innerStroke = 6f)
                // Subtle pulsing top & bottom inward squeeze bars
                val barH = 8f + 12f * sq
                solidPaint.color = ((alpha * 0.42f).roundToInt().coerceIn(0, 255) shl 24) or 0xFF2E63
                canvas.drawRect(0f, 0f, w, barH, solidPaint)
                canvas.drawRect(0f, h - barH, w, h, solidPaint)
            }

            GameModifier.HYPER_FLAP -> {
                val alpha = (((0.46f + 0.28f * sin(clock * 10.5f * speedMul)) * 255f).roundToInt() + hardBoost).coerceIn(60, 215)
                drawLayeredBorderGlow(canvas, w, h, 0xC8FF00, alpha)
                // Alternating electric corner spark ticks
                val on = ((clock * 12f * speedMul).toInt() % 2) == 0
                solidPaint.color = (alpha shl 24) or 0xF5FF99
                if (on) {
                    canvas.drawRect(12f, 12f, 34f, 17f, solidPaint)
                    canvas.drawRect(w - 34f, h - 17f, w - 12f, h - 12f, solidPaint)
                } else {
                    canvas.drawRect(w - 34f, 12f, w - 12f, 17f, solidPaint)
                    canvas.drawRect(12f, h - 17f, 34f, h - 12f, solidPaint)
                }
            }

            GameModifier.STAIRCASE -> {
                val alpha = (((0.40f + 0.22f * sin(clock * 4.2f * speedMul)) * 255f).roundToInt() + hardBoost).coerceIn(55, 205)
                drawLayeredBorderGlow(canvas, w, h, 0x3B82F6, alpha)
                // Stepped pixel stair accents in top-left & bottom-right corners
                solidPaint.color = (alpha shl 24) or 0x93C5FD
                for (step in 0 until 3) {
                    val s = step * 10f
                    canvas.drawRect(12f + s, 12f + s, 26f + s, 18f + s, solidPaint)
                    canvas.drawRect(w - 26f - s, h - 18f - s, w - 12f - s, h - 12f - s, solidPaint)
                }
            }

            GameModifier.PULSE_GAPS -> {
                val breath = 0.5f + 0.5f * sin(clock * engine.pulseGapFrequency)
                val alpha = (((0.34f + 0.34f * breath) * 255f).roundToInt() + hardBoost).coerceIn(50, 215)
                val outerStroke = 14f + 12f * breath
                val innerStroke = 4f + 4f * breath
                drawLayeredBorderGlow(canvas, w, h, 0x14F195, alpha, outerStroke = outerStroke, innerStroke = innerStroke)
            }

            GameModifier.SLOW_MOTION -> {
                val pulseAlpha = (((0.38f + 0.25f * sin(clock * 4f * speedMul)) * 255f).roundToInt() + hardBoost).coerceIn(50, 205)
                drawLayeredBorderGlow(canvas, w, h, 0x5CE1FF, pulseAlpha, outerStroke = 20f, innerStroke = 7f)
            }

            GameModifier.NONE -> Unit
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
        val alphaScale = when {
            curSpec === nextSpec -> 1f
            blend > 0.5f -> (blend - 0.5f) * 2f
            else -> (0.5f - blend) * 2f
        }
        if (alphaScale <= 0.04f) return

        val clock = ambientClockSeconds
        val baseAlpha = (alphaScale * 220f).roundToInt().coerceIn(0, 255)

        // Subtle moving twinkling pixel stars (+ optional shooting stars on cosmic biomes)
        if (spec.hasMovingStars) {
            drawMovingStars(canvas, w, groundY, clock, baseAlpha, spec.hasShootingStars)
        }

        if (spec.particleStyle == 0 || spec.particleColors.isEmpty()) return

        val colors = spec.particleColors
        val count = 11

        when (spec.particleStyle) {
            1 -> { // Falling (leaves, petals, snow, sprinkles)
                for (i in 0 until count) {
                    val px = w - ((clock * (58f + i * 8f) + i * 137f) % (w + 20f))
                    val py = ((clock * (48f + i * 7f) + i * 97f) % groundY)
                    val wobble = sin(clock * 2.8f + i) * 9f
                    solidPaint.color = (baseAlpha shl 24) or colors[i % colors.size]
                    canvas.drawRect(px, py + wobble, px + 8f, py + wobble + 5f, solidPaint)
                }
            }

            2 -> { // Rising (embers, spores, acid mist, solar sparks)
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

            4 -> { // Twinkling fireflies / cosmic stardust / prism glints
                for (i in 0 until count + 2) {
                    val px = w - ((clock * (38f + i * 5f) + i * 127f) % (w + 16f))
                    val py = ((i * 67 + 11) % 88) / 100f * groundY + sin(clock * 2.0f + i * 1.3f) * 12f
                    val tw = 0.45f + 0.55f * sin(clock * 3.4f + i * 1.7f)
                    val pa = (baseAlpha * tw).roundToInt().coerceIn(0, 255)
                    solidPaint.color = (pa shl 24) or colors[i % colors.size]
                    canvas.drawRect(px, py, px + 6f, py + 6f, solidPaint)
                }
            }

            5 -> { // Subtle distant gliding pixel birds (Sunny Meadow & Sky Citadel)
                drawDistantBirds(canvas, w, groundY, clock, baseAlpha, colors)
            }

            6 -> { // Sleek falling rain / neon rain / Matrix code streaks
                val streakAlpha = (alphaScale * 170f).roundToInt().coerceIn(0, 255)
                for (i in 0 until count + 4) {
                    val px = w - ((clock * (34f + i * 5f) + i * 119f) % (w + 12f))
                    val py = ((clock * (185f + (i % 4) * 32f) + i * 93f) % (groundY + 14f)) - 14f
                    solidPaint.color = (streakAlpha shl 24) or colors[i % colors.size]
                    canvas.drawRect(px, py, px + 3f, py + 12f, solidPaint)
                }
            }

            7 -> { // Rising translucent bubbles with tiny white highlight glint (Atlantis)
                val bubbleAlpha = (alphaScale * 140f).roundToInt().coerceIn(0, 255)
                val glintAlpha = (alphaScale * 220f).roundToInt().coerceIn(0, 255)
                for (i in 0 until count) {
                    val size = if (i % 3 == 0) 9f else 6f
                    val px = ((i * 83 + 17) % 100) / 100f * w + sin(clock * 1.9f + i * 1.1f) * 12f
                    val py = groundY - ((clock * (40f + i * 6f) + i * 107f) % groundY)
                    solidPaint.color = (bubbleAlpha shl 24) or colors[0]
                    canvas.drawRect(px, py, px + size, py + size, solidPaint)
                    solidPaint.color = (glintAlpha shl 24) or colors[colors.lastIndex]
                    canvas.drawRect(px + 1f, py + 1f, px + 3f, py + 3f, solidPaint)
                }
            }
        }
    }

    private fun drawMovingStars(
        canvas: Canvas,
        w: Float,
        groundY: Float,
        clock: Float,
        baseAlpha: Int,
        includeShootingStars: Boolean,
    ) {
        val skyLimit = groundY * 0.62f
        val starCount = 10
        for (i in 0 until starCount) {
            val speed = 10f + (i % 4) * 4.5f
            val px = w - ((clock * speed + i * 131f) % (w + 16f))
            val py = ((i * 59 + 13) % 88) / 100f * skyLimit + 8f
            val tw = 0.30f + 0.70f * (0.5f + 0.5f * sin(clock * (1.8f + (i % 3) * 0.8f) + i * 1.9f))
            val starAlpha = (baseAlpha * 0.82f * tw).roundToInt().coerceIn(0, 255)
            solidPaint.color = (starAlpha shl 24) or 0xFFFFFF
            if (i % 3 == 0) {
                // Crisp 5x5 twinkling pixel '+' star
                canvas.drawRect(px - 2f, py, px + 3f, py + 1.5f, solidPaint)
                canvas.drawRect(px, py - 2f, px + 1.5f, py + 3f, solidPaint)
            } else {
                // Subtle 3x3 drifting pixel star dot
                canvas.drawRect(px, py, px + 3f, py + 3f, solidPaint)
            }
        }

        if (includeShootingStars) {
            val period = 6.5f
            val local = clock % period
            if (local < 0.85f) {
                val p = local / 0.85f
                val sx = w * (0.88f - p * 0.55f)
                val sy = skyLimit * (0.10f + p * 0.38f)
                val tailAlpha = ((1f - p) * baseAlpha * 0.78f).roundToInt().coerceIn(0, 255)
                solidPaint.color = (tailAlpha shl 24) or 0xFFF5D4
                canvas.drawRect(sx, sy, sx + 5f, sy + 3f, solidPaint)
                canvas.drawRect(sx + 5f, sy - 3f, sx + 12f, sy - 1f, solidPaint)
                solidPaint.color = ((tailAlpha / 2) shl 24) or 0xFFFFFF
                canvas.drawRect(sx + 12f, sy - 6f, sx + 22f, sy - 4f, solidPaint)
            }
        }
    }

    private fun drawDistantBirds(
        canvas: Canvas,
        w: Float,
        groundY: Float,
        clock: Float,
        baseAlpha: Int,
        colors: IntArray,
    ) {
        val birdAlpha = (baseAlpha * 0.58f).roundToInt().coerceIn(0, 255)
        for (i in 0 until 5) {
            val speed = 22f + (i % 3) * 8.5f
            val px = w - ((clock * speed + i * 173f) % (w + 40f)) + 16f
            val basePy = groundY * (0.11f + (i * 0.08f))
            val py = basePy + sin(clock * 1.1f + i * 1.7f) * 6f
            val wingUp = sin(clock * 5.2f + i * 1.9f) > 0f
            val col = colors[i % colors.size]
            solidPaint.color = (birdAlpha shl 24) or col

            // Tiny crisp 3-rect distant pixel bird silhouette (body + flapping left/right wings)
            canvas.drawRect(px, py, px + 4f, py + 3f, solidPaint)
            if (wingUp) {
                canvas.drawRect(px - 5f, py - 3f, px, py, solidPaint)
                canvas.drawRect(px + 4f, py - 3f, px + 9f, py, solidPaint)
            } else {
                canvas.drawRect(px - 5f, py + 1f, px, py + 4f, solidPaint)
                canvas.drawRect(px + 4f, py + 1f, px + 9f, py + 4f, solidPaint)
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

    private fun updateBirdJuice(dt: Float) {
        if (engine.phase == GamePhase.PAUSED) return
        if (engine.phase == GamePhase.MENU || engine.phase == GamePhase.COUNTDOWN) {
            groundSquashTimer = 0f
            groundCrackTimer = 0f
        }

        // Detect new flap -> spawn 5 soft feather/air-puff pixels behind bird
        if (engine.flapEventId != lastFlapEventId) {
            lastFlapEventId = engine.flapEventId
            for (i in 0 until 5) {
                val p = nextJuiceParticle()
                p.x = engine.birdX - 0.18f - (i % 3) * 0.08f
                p.y = engine.birdY - 0.06f + (i - 2) * 0.045f
                p.vx = -1.6f - (i % 3) * 0.55f
                p.vy = -0.8f - (i % 2) * 0.7f
                p.age = 0f
                p.maxAge = 0.28f + (i % 3) * 0.05f
                p.sizePx = if (i % 2 == 0) 7f else 5f
                p.colorRgb = when (i % 3) {
                    0 -> 0xFFFFFF
                    1 -> 0xFFF4CE
                    else -> 0xFFD966
                }
            }
        }

        // Detect ground slam -> subtle bird squash, floor crack & horizontal ground-skid dust!
        if (engine.groundHitEventId != lastGroundHitEventId) {
            lastGroundHitEventId = engine.groundHitEventId
            lastHitEventId = engine.hitEventId
            shakeTimer = SHAKE_DURATION
            groundSquashTimer = GROUND_SQUASH_DURATION
            groundCrackTimer = GROUND_CRACK_DURATION
            groundCrackWorldX = engine.birdX
            birdTiltDeg = 18f
            for (i in 0 until 10) {
                val side = if (i % 2 == 0) -1f else 1f
                val p = nextJuiceParticle()
                p.x = engine.birdX + side * (0.06f + (i / 2) * 0.05f)
                p.y = FlappyGameEngine.GROUND_TOP_Y + 0.08f
                p.vx = side * (1.4f + (i % 4) * 0.55f)
                p.vy = 0.55f + (i % 3) * 0.42f
                p.age = 0f
                p.maxAge = 0.42f + (i % 3) * 0.07f
                p.sizePx = if (i % 3 == 0) 9f else 6f
                p.colorRgb = when (i % 3) {
                    0 -> 0xE8DFC0
                    1 -> 0xCBB994
                    else -> 0xFFFFFF
                }
            }
        } else if (engine.hitEventId != lastHitEventId) {
            // Detect pipe/ceiling hit -> micro screen-shake + 12 radial impact sparks/dust
            lastHitEventId = engine.hitEventId
            shakeTimer = SHAKE_DURATION
            for (i in 0 until 12) {
                val angle = (i * 0.5236f) + 0.18f // ~30 deg radial spread
                val speed = 1.9f + (i % 3) * 0.9f
                val p = nextJuiceParticle()
                p.x = engine.birdX
                p.y = engine.birdY
                p.vx = kotlin.math.cos(angle) * speed
                p.vy = sin(angle) * speed
                p.age = 0f
                p.maxAge = 0.36f + (i % 3) * 0.06f
                p.sizePx = if (i % 3 == 0) 9f else 6f
                p.colorRgb = when (i % 3) {
                    0 -> 0xFFFFFF
                    1 -> 0xFFD447
                    else -> 0xFF784F
                }
            }
        }

        // Smooth velocity-based pitch rotation (tilts up on flap, dives nose-down on fall)
        val targetTilt = when (engine.phase) {
            GamePhase.MENU,
            GamePhase.COUNTDOWN -> 0f

            else -> {
                val vy = engine.birdVelocityY
                when {
                    groundSquashTimer > 0f -> 18f
                    vy >= 0f -> (-24f * (vy / 5f).coerceIn(0.35f, 1.0f))
                    vy > -1.2f -> (vy / -1.2f) * 8f
                    else -> ((vy + 1.2f) / -6.5f).coerceIn(0f, 1f) * 62f + 8f
                }
            }
        }
        val lerpRate = if (targetTilt < birdTiltDeg) 18f else 9f
        birdTiltDeg += (targetTilt - birdTiltDeg) * (dt * lerpRate).coerceAtMost(1f)

        if (shakeTimer > 0f) {
            shakeTimer = (shakeTimer - dt).coerceAtLeast(0f)
        }
        if (groundSquashTimer > 0f) {
            groundSquashTimer = (groundSquashTimer - dt).coerceAtLeast(0f)
        }
        if (groundCrackTimer > 0f) {
            groundCrackTimer = (groundCrackTimer - dt).coerceAtLeast(0f)
        }

        for (i in juiceParticles.indices) {
            val p = juiceParticles[i]
            if (!p.active) continue
            p.age += dt
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.vy -= 3.2f * dt
        }
    }

    private fun nextJuiceParticle(): JuiceParticle {
        val p = juiceParticles[juiceCursor]
        juiceCursor = (juiceCursor + 1) % juiceParticles.size
        return p
    }

    private fun drawJuiceParticles(canvas: Canvas, centerX: Float, centerY: Float, ppu: Float) {
        for (i in juiceParticles.indices) {
            val p = juiceParticles[i]
            if (!p.active) continue
            val life = 1f - (p.age / p.maxAge).coerceIn(0f, 1f)
            val alpha = (life * 235f).roundToInt().coerceIn(0, 255)
            val px = centerX + p.x * ppu
            val py = centerY - p.y * ppu
            val hs = p.sizePx * 0.5f * (0.55f + 0.45f * life)
            solidPaint.color = (alpha shl 24) or p.colorRgb
            canvas.drawRect(px - hs, py - hs, px + hs, py + hs, solidPaint)
        }
    }

    private fun drawGroundCrack(canvas: Canvas, centerX: Float, groundTopY: Float, ppu: Float) {
        if (groundCrackTimer <= 0f) return
        val fade = (groundCrackTimer / 0.5f).coerceIn(0f, 1f)
        val alpha = (fade * 215f).roundToInt().coerceIn(0, 255)
        val cx = centerX + groundCrackWorldX * ppu
        solidPaint.color = (alpha shl 24) or 0x2F241C
        // Crisp pixel crater seam + jagged crack branches on the floor surface
        canvas.drawRect(cx - 26f, groundTopY - 1f, cx + 26f, groundTopY + 5f, solidPaint)
        canvas.drawRect(cx - 18f, groundTopY + 5f, cx - 10f, groundTopY + 13f, solidPaint)
        canvas.drawRect(cx - 10f, groundTopY + 13f, cx - 4f, groundTopY + 21f, solidPaint)
        canvas.drawRect(cx + 8f, groundTopY + 5f, cx + 16f, groundTopY + 12f, solidPaint)
        canvas.drawRect(cx + 16f, groundTopY + 12f, cx + 22f, groundTopY + 19f, solidPaint)
        canvas.drawRect(cx - 3f, groundTopY + 5f, cx + 3f, groundTopY + 17f, solidPaint)
        // Small displaced earth chips flanking the crack
        solidPaint.color = ((alpha * 0.8f).roundToInt() shl 24) or 0x7A6648
        canvas.drawRect(cx - 33f, groundTopY - 4f, cx - 27f, groundTopY + 1f, solidPaint)
        canvas.drawRect(cx + 28f, groundTopY - 5f, cx + 34f, groundTopY + 1f, solidPaint)
    }

    companion object {
        private const val SHAKE_DURATION = 0.22f
        private const val GROUND_SQUASH_DURATION = 0.36f
        private const val GROUND_CRACK_DURATION = 1.8f
    }
}
