package com.khytron.flappytron.ui

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.view.Choreographer
import android.view.MotionEvent
import android.view.View
import com.khytron.flappytron.R
import com.khytron.flappytron.data.BirdSkinCatalog
import com.khytron.flappytron.data.BirdSkinSpec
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
 * - Full 0-alpha invisibility beat for Ghost Pipes and visual cues for Time Warp / Wind / 2X.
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

    private class HighResBiomeBitmaps(
        val pipe: Bitmap,
        val pipeTop: Bitmap,
        val ground: Bitmap,
    )

    private val biomeSpecs: Array<BiomeSpec> = arrayOf(
        // 0 (0): Sunny Meadow — subtle distant animated birds gliding across the sky!
        BiomeSpec(0xFF54C0C9.toInt(), 0xFFDED798.toInt(), R.drawable.bg_sky, R.drawable.pipe, R.drawable.ground_tile, 5, intArrayOf(0x275B68, 0xE8F6F8)),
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
    private val skinFramesCache = HashMap<String, Array<Bitmap>>()
    private var activeSkinId: String = BirdSkinCatalog.DEFAULT_SKIN_ID
    private var activeSkinSpec: BirdSkinSpec = BirdSkinCatalog.findById(BirdSkinCatalog.DEFAULT_SKIN_ID)
    private var birdFrames: Array<Bitmap>
    private val defaultBirdShadowFrames: Array<Bitmap>
    private var prismaticTrailTimer = 0f
    private var prismaticColorIdx = 0
    @Volatile
    private var mirrorMode: Boolean = false
    @Volatile
    private var graphicsQuality: GraphicsQuality = GraphicsQuality.MEDIUM

    // Bounded 3-biome LRU cache for 4x HD procedural textures (HIGH graphics only)
    private val highResCache = object : LinkedHashMap<Int, HighResBiomeBitmaps>(4, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Int, HighResBiomeBitmaps>?): Boolean =
            size > 3
    }
    private val highResLock = Any()
    private val highResPending = HashSet<Int>()

    // Cached HD atmosphere / vignette shaders (rebuilt ONLY on viewport resize or biome change)
    private val hdTopAtmospherePaint = Paint(Paint.DITHER_FLAG)
    private val hdBottomDepthPaint = Paint(Paint.DITHER_FLAG)
    private val hdSunRayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val hdCloudPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val hdCelestialPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val hdCelestialStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val hdVignettePaint = Paint(Paint.DITHER_FLAG)
    private val birdShadowPaint = Paint().apply {
        isFilterBitmap = false
        isDither = false
        isAntiAlias = false
    }
    private val hdOvalRect = RectF()
    private val hdRayPath = Path()
    private val hdMoonCutPath = Path()
    private var hdSunRayShader: LinearGradient? = null
    private var cachedSunW = 0
    private var cachedSunGroundY = 0f
    private var cachedSunColor = 0
    private var cachedTopAtmoH = 0f
    private var cachedTopAtmoColor = 0
    private var cachedBottomDepthTop = 0f
    private var cachedBottomDepthH = 0f
    private var cachedVignetteW = 0
    private var cachedVignetteH = 0

    fun setMirrorMode(enabled: Boolean) {
        if (mirrorMode == enabled) return
        mirrorMode = enabled
        invalidate()
    }

    fun setGraphicsQuality(quality: GraphicsQuality) {
        if (graphicsQuality == quality) return
        graphicsQuality = quality
        if (quality == GraphicsQuality.HIGH) {
            requestHighResBiome(engine.currentBiomeIndex)
            requestHighResBiome(engine.nextBiomeIndex)
        }
        invalidate()
    }

    private fun requestHighResBiome(index: Int) {
        val clamped = index.coerceIn(0, biomeSpecs.lastIndex)
        synchronized(highResLock) {
            if (highResCache.containsKey(clamped) || clamped in highResPending) return
            highResPending.add(clamped)
        }
        preloadExecutor.execute {
            try {
                val base = getOrLoadBiome(clamped)
                val enhanced = buildHighResBiome(clamped, base)
                synchronized(highResLock) {
                    highResCache[clamped] = enhanced
                    highResPending.remove(clamped)
                }
                postInvalidate()
            } catch (_: Throwable) {
                synchronized(highResLock) {
                    highResPending.remove(clamped)
                }
            }
        }
    }

    private fun getHighResBiomeOrNull(index: Int): HighResBiomeBitmaps? {
        val clamped = index.coerceIn(0, biomeSpecs.lastIndex)
        synchronized(highResLock) {
            val hit = highResCache[clamped]
            if (hit != null) return hit
        }
        requestHighResBiome(clamped)
        return null
    }

    private fun darkenRgb(rgb: Int, factor: Float): Int {
        val r = (Color.red(rgb) * factor).roundToInt().coerceIn(0, 255)
        val g = (Color.green(rgb) * factor).roundToInt().coerceIn(0, 255)
        val b = (Color.blue(rgb) * factor).roundToInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }

    private fun brightenRgb(rgb: Int, amount: Float): Int {
        val r = (Color.red(rgb) + (255 - Color.red(rgb)) * amount).roundToInt().coerceIn(0, 255)
        val g = (Color.green(rgb) + (255 - Color.green(rgb)) * amount).roundToInt().coerceIn(0, 255)
        val b = (Color.blue(rgb) + (255 - Color.blue(rgb)) * amount).roundToInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }

    private fun buildHighResBiome(biomeIndex: Int, base: BiomeBitmaps): HighResBiomeBitmaps {
        val scale = 4

        // 1. Enhanced 4x HD Pipe — per-pixel cylindrical lighting preserving 100% of outlines & alpha!
        val pipeW = base.pipe.width * scale
        val pipeH = base.pipe.height * scale
        val pipeHd = Bitmap.createScaledBitmap(base.pipe, pipeW, pipeH, false).copy(Bitmap.Config.ARGB_8888, true)
        run {
            val pixels = IntArray(pipeW * pipeH)
            pipeHd.getPixels(pixels, 0, pipeW, 0, 0, pipeW, pipeH)
            val invPipeW = 1f / pipeW.toFloat()
            for (py in 0 until pipeH) {
                val lipShadow = if (py in 48..62) (1f - (py - 48f) / 15f) * 0.22f else 0f
                val topRim = if (py in 4..8) 0.11f else 0f
                val rowOff = py * pipeW
                for (px in 0 until pipeW) {
                    val idx = rowOff + px
                    val argb = pixels[idx]
                    val a = (argb ushr 24) and 0xFF
                    if (a == 0) continue
                    val r = (argb ushr 16) and 0xFF
                    val g = (argb ushr 8) and 0xFF
                    val b = argb and 0xFF
                    if (r < 68 && g < 68 && b < 68) continue

                    val nx = px * invPipeW
                    val highlight = (1f - (abs(nx - 0.24f) / 0.14f)).coerceIn(0f, 1f) * 0.16f
                    val shade = ((nx - 0.56f) / 0.38f).coerceIn(0f, 1f) * 0.18f
                    val netBoost = highlight + topRim
                    val netDark = (shade + lipShadow).coerceAtMost(0.35f)

                    var nr = r.toFloat()
                    var ng = g.toFloat()
                    var nb = b.toFloat()
                    if (netBoost > 0f) {
                        nr += (255f - nr) * netBoost
                        ng += (255f - ng) * netBoost
                        nb += (255f - nb) * netBoost
                    }
                    if (netDark > 0f) {
                        val mul = 1f - netDark
                        nr *= mul
                        ng *= mul
                        nb *= mul
                    }
                    pixels[idx] = Color.argb(
                        a,
                        nr.roundToInt().coerceIn(0, 255),
                        ng.roundToInt().coerceIn(0, 255),
                        nb.roundToInt().coerceIn(0, 255),
                    )
                }
            }
            pipeHd.setPixels(pixels, 0, pipeW, 0, 0, pipeW, pipeH)
        }
        val flipMatrix = Matrix().apply { postScale(1f, -1f) }
        val pipeTopHd = Bitmap.createBitmap(pipeHd, 0, 0, pipeHd.width, pipeHd.height, flipMatrix, false)

        // 2. Enhanced 4x HD Ground — preserves top outline & pure bottom sand band (ZERO bottom seam!)
        val grW = base.ground.width * scale
        val grH = base.ground.height * scale
        val groundHd = Bitmap.createScaledBitmap(base.ground, grW, grH, false).copy(Bitmap.Config.ARGB_8888, true)
        run {
            val c = Canvas(groundHd)
            val p = Paint()
            val accentA = base.spec.particleColors.firstOrNull() ?: 0xFFFFFF
            val accentB = base.spec.particleColors.lastOrNull() ?: 0xFFE57F
            val isNatural = biomeIndex in setOf(0, 1, 5, 8, 13, 20, 21)
            val isCrystalOrIce = biomeIndex in setOf(3, 4, 6, 9, 16, 25)
            val isCyber = biomeIndex in setOf(10, 19, 23)
            val isVolcanic = biomeIndex in setOf(2, 15, 17, 22)

            // Sample top-surface turf hue across the tile so blades match EVERY biome harmoniously!
            val sampleGrass = base.ground.getPixel(base.ground.width / 2, 3)
            val turfLight = brightenRgb(sampleGrass, 0.28f)
            val turfMid = sampleGrass and 0x00FFFFFF
            val turfDark = darkenRgb(sampleGrass, 0.68f)

            // Crisp shaded horizontal turf overhang shadow for 3D depth separation
            val trimY = 12f * scale
            p.color = Color.argb(72, 18, 12, 8)
            c.drawRect(0f, trimY, grW.toFloat(), trimY + 6f, p)
            p.color = Color.argb(34, 18, 12, 8)
            c.drawRect(0f, trimY + 6f, grW.toFloat(), trimY + 14f, p)

            // Detailed grass blades / flora / crystalline / circuit ridges strictly inside turf band (y=6..44)
            val rng = java.util.Random((biomeIndex + 1) * 9173L)
            for (x in 4 until grW - 4 step 8) {
                val hBlade = 4 + rng.nextInt(9)
                val topY = 6 + rng.nextInt(8)
                val botY = (topY + hBlade).coerceAtMost(44)
                when {
                    isNatural -> {
                        val bladeCol = if (rng.nextBoolean()) turfLight else turfMid
                        p.color = (0xFF shl 24) or bladeCol
                        c.drawRect(x.toFloat(), topY.toFloat(), (x + 4).toFloat(), botY.toFloat(), p)
                        p.color = (0xFF shl 24) or turfDark
                        c.drawRect((x + 3).toFloat(), (topY + 2).coerceAtMost(botY).toFloat(), (x + 5).toFloat(), botY.toFloat(), p)
                        if (rng.nextInt(7) == 0) {
                            val petal = when (biomeIndex) {
                                0 -> if (rng.nextBoolean()) 0xFFFFFF else 0xFFE46B
                                1 -> accentA
                                5 -> 0xFFD1E3
                                else -> accentA
                            }
                            p.color = (0xEE shl 24) or petal
                            val fy = (8 + rng.nextInt(14)).toFloat()
                            c.drawRect(x.toFloat(), fy, (x + 6).toFloat(), fy + 4f, p)
                            p.color = Color.argb(230, 255, 224, 92)
                            c.drawRect((x + 2).toFloat(), fy + 1f, (x + 4).toFloat(), fy + 3f, p)
                        }
                    }
                    isCrystalOrIce -> {
                        if (rng.nextInt(3) == 0) {
                            val fy = (6 + rng.nextInt(14)).toFloat()
                            val fh = (6 + rng.nextInt(8)).toFloat().coerceAtMost(44f - fy)
                            p.color = Color.argb(180, 255, 255, 255)
                            c.drawRect(x.toFloat(), fy, (x + 5).toFloat(), fy + fh, p)
                            p.color = (0xAA shl 24) or accentA
                            c.drawRect((x + 1).toFloat(), (fy + 2f).coerceAtMost(44f), (x + 4).toFloat(), (fy + fh).coerceAtMost(44f), p)
                        }
                    }
                    isCyber -> {
                        if (rng.nextInt(4) == 0) {
                            val traceLen = 14 + rng.nextInt(26)
                            val ty = (18 + rng.nextInt(20)).toFloat()
                            p.color = (0xCC shl 24) or (if (rng.nextBoolean()) accentA else accentB)
                            c.drawRect(x.toFloat(), ty, (x + traceLen).coerceAtMost(grW).toFloat(), ty + 3f, p)
                            c.drawRect(x.toFloat(), ty - 3f, (x + 5).toFloat(), (ty + 6f).coerceAtMost(44f), p)
                        }
                    }
                    isVolcanic -> {
                        if (rng.nextInt(5) == 0) {
                            val ty = (12 + rng.nextInt(24)).toFloat()
                            p.color = (0xD8 shl 24) or accentA
                            c.drawRect(x.toFloat(), ty, (x + 10 + rng.nextInt(16)).coerceAtMost(grW).toFloat(), ty + 3f, p)
                            p.color = (0xEE shl 24) or accentB
                            c.drawRect((x + 2).toFloat(), ty + 1f, (x + 7).toFloat(), ty + 2f, p)
                        }
                    }
                    else -> {
                        val fy = (8 + rng.nextInt(14)).toFloat()
                        p.color = Color.argb(65, 255, 248, 224)
                        c.drawRect(x.toFloat(), fy, (x + 6).toFloat(), fy + 2f, p)
                    }
                }
            }

            // Layered shaded pebbles strictly inside y=68..(grH-56) so bottom ~56px stays pure sandColor!
            val pebbleMinY = 68
            val pebbleMaxY = (grH - 56 - 9).coerceAtLeast(pebbleMinY + 1)
            val pebbleDark = Color.argb(62, 24, 16, 10)
            val pebbleLight = Color.argb(56, 255, 248, 232)
            repeat(42) {
                val px = rng.nextInt(grW - 14).toFloat()
                val py = (pebbleMinY + rng.nextInt(pebbleMaxY - pebbleMinY)).toFloat()
                val pw = (6 + rng.nextInt(12)).toFloat()
                val ph = (4 + rng.nextInt(5)).toFloat()
                p.color = pebbleDark
                c.drawRect(px, py, px + pw, py + ph, p)
                p.color = pebbleLight
                c.drawRect(px, py, px + pw * 0.65f, py + 2f, p)
            }
        }

        return HighResBiomeBitmaps(pipeHd, pipeTopHd, groundHd)
    }

    fun setBirdSkin(skinId: String) {
        val spec = BirdSkinCatalog.findById(skinId)
        if (spec.id == activeSkinId) return
        activeSkinId = spec.id
        activeSkinSpec = spec
        birdFrames = skinFramesCache.getOrPut(spec.id) {
            val res = context.resources
            val opts = BitmapFactory.Options().apply { inScaled = false }
            val (f1, f2, f3) = BirdSkinResources.frameResIds(spec.id)
            arrayOf(
                BitmapFactory.decodeResource(res, f1, opts),
                BitmapFactory.decodeResource(res, f2, opts),
                BitmapFactory.decodeResource(res, f3, opts),
            )
        }
        invalidate()
    }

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
    private val echoPaint = Paint().apply {
        isFilterBitmap = false
        isDither = false
        isAntiAlias = false
        colorFilter = PorterDuffColorFilter(0xFF5CE1FF.toInt(), PorterDuff.Mode.SRC_ATOP)
    }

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
    private var modeFlapPulseTimer = 0f
    private var moonFlapWorldX = 0f
    private var moonFlapWorldY = 0f
    private val echoX = FloatArray(4)
    private val echoY = FloatArray(4)
    private val echoTilt = FloatArray(4)
    private var echoCount = 0
    private var echoSampleTimer = 0f

    init {
        val res = context.resources
        val opts = BitmapFactory.Options().apply { inScaled = false }

        birdFrames = arrayOf(
            BitmapFactory.decodeResource(res, R.drawable.bird_01, opts),
            BitmapFactory.decodeResource(res, R.drawable.bird_02, opts),
            BitmapFactory.decodeResource(res, R.drawable.bird_03, opts),
        )
        defaultBirdShadowFrames = Array(birdFrames.size) { idx ->
            buildBirdSilhouetteBitmap(birdFrames[idx])
        }
        skinFramesCache[BirdSkinCatalog.DEFAULT_SKIN_ID] = birdFrames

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

    private fun buildBirdSilhouetteBitmap(source: Bitmap): Bitmap {
        val w = source.width
        val h = source.height
        val out = source.copy(Bitmap.Config.ARGB_8888, true)
        val pixels = IntArray(w * h)
        out.getPixels(pixels, 0, w, 0, 0, w, h)
        for (i in pixels.indices) {
            val a = (pixels[i] ushr 24) and 0xFF
            pixels[i] = if (a > 0) Color.argb(a, 12, 16, 28) else 0
        }
        out.setPixels(pixels, 0, w, 0, 0, w, h)
        return out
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

        val rawCurIdx = engine.currentBiomeIndex
        val rawNextIdx = engine.nextBiomeIndex
        val rawBlend = engine.biomeBlendFraction
        val quality = graphicsQuality
        val isLow = quality == GraphicsQuality.LOW
        val isHigh = quality == GraphicsQuality.HIGH
        val renderBlend = FlappyGameEngine.resolveBiomeRenderBlend(
            rawCurrentIndex = rawCurIdx,
            nextIndex = rawNextIdx,
            blendFraction = rawBlend,
            snapForLowQuality = isLow,
        )
        val curIdx = renderBlend.primaryBiomeIndex
        val nextIdx = renderBlend.secondaryBiomeIndex
        val blendAlpha = renderBlend.blendAlpha
        val isBlending = renderBlend.isBlending
        val blend = if (isBlending) rawBlend else 0f
        val curBiome = getOrLoadBiome(curIdx)
        val nextBiome = if (isBlending) getOrLoadBiome(nextIdx) else curBiome

        val curHd = if (isHigh) getHighResBiomeOrNull(curIdx) else null
        val nextHd = if (isHigh && isBlending) getHighResBiomeOrNull(nextIdx) else null
        if (isHigh && curIdx < biomeSpecs.lastIndex) {
            requestHighResBiome(curIdx + 1)
        }
        val curBgBmp = curBiome.bg
        val nextBgBmp = nextBiome.bg
        val curPipeBmp = curHd?.pipe ?: curBiome.pipe
        val nextPipeBmp = nextHd?.pipe ?: nextBiome.pipe
        val curPipeTopBmp = curHd?.pipeTop ?: curBiome.pipeTop
        val nextPipeTopBmp = nextHd?.pipeTop ?: nextBiome.pipeTop
        val curGroundBmp = curHd?.ground ?: curBiome.ground
        val nextGroundBmp = nextHd?.ground ?: nextBiome.ground

        // 1. Clean base sky fill
        val skyColor = if (isBlending) {
            lerpArgb(curBiome.spec.skyColor, nextBiome.spec.skyColor, blend)
        } else {
            curBiome.spec.skyColor
        }
        canvas.drawColor(skyColor)

        // Mirror Mode flips the entire game world horizontally around screen center
        // so pipes flow left-to-right and bird sits on the right facing left with exact hitboxes!
        val isMirrored = mirrorMode
        if (isMirrored) {
            canvas.save()
            canvas.scale(-1f, 1f, centerX, centerY)
        }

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

        val groundTopScreenY = centerY - FlappyGameEngine.GROUND_TOP_Y * ppu

        // 2. Seamless parallax background (exact biome skyColor fills above bgTopY cleanly)
        val bgWorldHeight = 10.6667f
        val bgWorldWidth = bgWorldHeight * (curBgBmp.width.toFloat() / curBgBmp.height.toFloat())
        val bgPixelW = (bgWorldWidth * ppu).roundToInt().coerceAtLeast(1)
        val bgPixelH = (bgWorldHeight * ppu).roundToInt().coerceAtLeast(1)
        val bgTopY = (centerY - (bgWorldHeight * 0.5f) * ppu).roundToInt()
        val bgScrollPx = ((engine.backgroundScrollOffset * bgPixelW) % bgPixelW).roundToInt()

        spritePaint.alpha = 255
        var bx = -bgScrollPx
        while (bx < w) {
            dstRect.set(bx, bgTopY, bx + bgPixelW + 1, bgTopY + bgPixelH)
            canvas.drawBitmap(curBgBmp, null, dstRect, spritePaint)
            if (isBlending) {
                blendPaint.alpha = blendAlpha
                canvas.drawBitmap(nextBgBmp, null, dstRect, blendPaint)
            }
            bx += bgPixelW
        }

        // 2a. HIGH Graphics: Continuous upper-sky depth glaze + 26 unique biome celestial landmarks & matched clouds
        if (isHigh) {
            val atmoH = (groundTopScreenY * 0.42f).coerceAtLeast(1f)
            if (abs(cachedTopAtmoH - atmoH) > 1f || cachedTopAtmoColor != skyColor) {
                cachedTopAtmoH = atmoH
                cachedTopAtmoColor = skyColor
                val topDark = darkenRgb(skyColor, 0.45f)
                hdTopAtmospherePaint.shader = LinearGradient(
                    0f, 0f, 0f, atmoH,
                    intArrayOf(
                        Color.argb(38, Color.red(topDark), Color.green(topDark), Color.blue(topDark)),
                        Color.argb(0, Color.red(topDark), Color.green(topDark), Color.blue(topDark)),
                    ),
                    floatArrayOf(0f, 1f),
                    Shader.TileMode.CLAMP,
                )
            }
            canvas.drawRect(0f, 0f, w.toFloat(), atmoH, hdTopAtmospherePaint)

            drawHighSkyCelestialAndClouds(
                canvas = canvas,
                w = w.toFloat(),
                groundY = groundTopScreenY,
                curIdx = curIdx,
                nextIdx = nextIdx,
                blend = blend,
                isBlending = isBlending,
            )
        }

        // 2b. Lightweight per-biome animated atmospheric particles
        drawBiomeAtmosphere(canvas, w.toFloat(), groundTopScreenY, curBiome.spec, nextBiome.spec, blend, quality)

        // 2c. Sky-layer world accents for specific modes (zero-allocation, no bird glow clutter)
        val clock = engine.modeClockSeconds
        if (engine.activeModifier != GameModifier.NONE) {
            drawModifierWorldEffect(
                canvas = canvas,
                modifier = engine.activeModifier,
                w = w.toFloat(),
                groundY = groundTopScreenY,
                clock = clock,
                isHardMode = engine.hardMode,
            )
        }

        // 3. Pipes (Ghost Pipes smoothly turn 100% invisible [alpha = 0] before reappearing!)
        val pipePixelW = (FlappyGameEngine.PIPE_WIDTH * ppu).roundToInt().coerceAtLeast(1)
        val pipePixelH = (FlappyGameEngine.PIPE_SPRITE_HEIGHT * ppu).roundToInt().coerceAtLeast(1)
        val pipes = engine.pipes
        val isGhostMode = engine.activeModifier == GameModifier.GHOST_PIPES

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
            val bottomTopPx = (centerY - pipe.bottomPipeTopY * ppu).roundToInt()
            val bottomEndPx = bottomTopPx + pipePixelH
            val topBottomPx = (centerY - pipe.topPipeBottomY * ppu).roundToInt()
            val topSpriteTopPx = topBottomPx - pipePixelH

            // Bottom pipe
            dstRect.set(leftPx, bottomTopPx, rightPx, bottomEndPx)
            canvas.drawBitmap(curPipeBmp, null, dstRect, spritePaint)
            if (isBlending) {
                blendPaint.alpha = (pipeAlpha * blendAlpha) / 255
                canvas.drawBitmap(nextPipeBmp, null, dstRect, blendPaint)
            }
            if (bottomEndPx < groundTopScreenY) {
                val extraEnd = ceil(groundTopScreenY).toInt() + 2
                dstRect.set(leftPx, bottomEndPx - 2, rightPx, extraEnd)
                srcRect.set(0, (curPipeBmp.height * 0.20f).toInt(), curPipeBmp.width, (curPipeBmp.height * 0.90f).toInt())
                canvas.drawBitmap(curPipeBmp, srcRect, dstRect, spritePaint)
                if (isBlending) {
                    srcRect.set(0, (nextPipeBmp.height * 0.20f).toInt(), nextPipeBmp.width, (nextPipeBmp.height * 0.90f).toInt())
                    canvas.drawBitmap(nextPipeBmp, srcRect, dstRect, blendPaint)
                }
            }

            // Top pipe (pre-flipped bitmap)
            dstRect.set(leftPx, topSpriteTopPx, rightPx, topBottomPx)
            canvas.drawBitmap(curPipeTopBmp, null, dstRect, spritePaint)
            if (isBlending) {
                blendPaint.alpha = (pipeAlpha * blendAlpha) / 255
                canvas.drawBitmap(nextPipeTopBmp, null, dstRect, blendPaint)
            }
            if (topSpriteTopPx > 0) {
                dstRect.set(leftPx, 0, rightPx, topSpriteTopPx + 2)
                srcRect.set(0, (curPipeBmp.height * 0.20f).toInt(), curPipeBmp.width, (curPipeBmp.height * 0.90f).toInt())
                canvas.drawBitmap(curPipeBmp, srcRect, dstRect, spritePaint)
                if (isBlending) {
                    srcRect.set(0, (nextPipeBmp.height * 0.20f).toInt(), nextPipeBmp.width, (nextPipeBmp.height * 0.90f).toInt())
                    canvas.drawBitmap(nextPipeBmp, srcRect, dstRect, blendPaint)
                }
            }

            if (engine.activeModifier != GameModifier.NONE) {
                drawModifierPipeEffect(
                    canvas = canvas,
                    modifier = engine.activeModifier,
                    pipe = pipe,
                    leftPx = leftPx.toFloat(),
                    rightPx = rightPx.toFloat(),
                    bottomPipeTopPx = bottomTopPx.toFloat(),
                    topPipeBottomPx = topBottomPx.toFloat(),
                    groundTopPx = groundTopScreenY,
                    pipeAlpha = pipeAlpha,
                    clock = clock,
                    isHardMode = engine.hardMode,
                )
            }
        }
        canvas.restore()

        // 3b. Animated wind streaks during WIND_GUST
        if (engine.activeModifier == GameModifier.WIND_GUST) {
            val windForce = engine.currentWindForce
            val streakTiltY = -windForce * 5.5f
            val streakLen = w * 0.16f
            for (i in 0 until 9) {
                val speedOffset = (clock * (330f + i * 33f) + i * 179f) % (w + streakLen)
                val sx = w - speedOffset
                val sy = h * (0.10f + i * 0.085f)
                canvas.drawLine(sx, sy, sx + streakLen, sy + streakTiltY, windPaint)
            }
        }

        // 4. Seamless floor + sand extension (4x HD flora/pebble texture on HIGH!)
        val groundWorldH = 2.0f
        val groundWorldW = groundWorldH * (curGroundBmp.width.toFloat() / curGroundBmp.height.toFloat())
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
            canvas.drawBitmap(curGroundBmp, null, dstRect, spritePaint)
            if (isBlending) {
                blendPaint.alpha = blendAlpha
                canvas.drawBitmap(nextGroundBmp, null, dstRect, blendPaint)
            }
            gx += groundPixelW
        }

        // Seamless bottom earth depth glaze spanning lower floor + sand fill on HIGH (zero bottom seam!)
        if (isHigh) {
            val depthTop = groundTopScreenY + groundPixelH * 0.45f
            val depthH = h.toFloat()
            if (abs(cachedBottomDepthTop - depthTop) > 1f || abs(cachedBottomDepthH - depthH) > 1f) {
                cachedBottomDepthTop = depthTop
                cachedBottomDepthH = depthH
                hdBottomDepthPaint.shader = LinearGradient(
                    0f, depthTop, 0f, depthH,
                    intArrayOf(Color.argb(0, 12, 8, 6), Color.argb(42, 12, 8, 6)),
                    floatArrayOf(0f, 1f),
                    Shader.TileMode.CLAMP,
                )
            }
            canvas.drawRect(0f, depthTop, w.toFloat(), depthH, hdBottomDepthPaint)
        }

        // 4b. Subtle pixel floor crack after slamming into the ground (skipped on LOW)
        if (!isLow) {
            drawGroundCrack(canvas, centerX, groundTopScreenY, ppu)
        }

        // 4c. Zero-allocation feather puffs, ground-skid dust & collision spark particles
        drawJuiceParticles(canvas, centerX, centerY, ppu)

        // 5. Bird sprite (with smooth velocity-based pitch tilt & subtle ground-slam squash)
        val birdCenterX = centerX + engine.birdX * ppu
        val birdCenterY = centerY - engine.birdY * ppu
        val birdScale = engine.effectiveBirdScale
        val birdW = (FlappyGameEngine.BIRD_WIDTH * birdScale * ppu).roundToInt().coerceAtLeast(1)
        val birdH = (FlappyGameEngine.BIRD_HEIGHT * birdScale * ppu).roundToInt().coerceAtLeast(1)

        // Dynamic altitude-aware bird-shaped silhouette shadow on the ground on HIGH graphics!
        if (isHigh) {
            val altitude = (engine.birdY - FlappyGameEngine.GROUND_TOP_Y).coerceIn(0f, 8f)
            val norm = 1f - altitude / 8f
            val shAlpha = (28f + norm * 82f).roundToInt().coerceIn(22, 115)
            val altScale = 0.68f + 0.36f * norm
            val shW = (birdW * altScale).roundToInt().coerceAtLeast(1)
            val shH = (birdH * 0.42f * altScale).roundToInt().coerceAtLeast(1)
            val shCenterX = birdCenterX + 4f
            val shCenterY = groundTopScreenY + shH * 0.38f
            val shadowFrame = defaultBirdShadowFrames[engine.wingFrameIndex.coerceIn(0, defaultBirdShadowFrames.lastIndex)]
            birdShadowPaint.alpha = shAlpha
            dstRect.set(
                (shCenterX - shW * 0.5f).roundToInt(),
                (shCenterY - shH * 0.5f).roundToInt(),
                (shCenterX + shW * 0.5f).roundToInt(),
                (shCenterY + shH * 0.5f).roundToInt(),
            )
            canvas.drawBitmap(shadowFrame, null, dstRect, birdShadowPaint)
        }

        val frame = birdFrames[engine.wingFrameIndex.coerceIn(0, birdFrames.lastIndex)]
        val drawScaleW = frame.width.toFloat() / 17f
        val drawScaleH = frame.height.toFloat() / 12f
        val spriteDrawW = (birdW * drawScaleW).roundToInt().coerceAtLeast(1)
        val spriteDrawH = (birdH * drawScaleH).roundToInt().coerceAtLeast(1)
        val spriteLeft = (birdCenterX - spriteDrawW * 0.5f).roundToInt()
        val spriteTop = (birdCenterY - spriteDrawH * 0.5f).roundToInt()
        if (engine.activeModifier != GameModifier.NONE) {
            drawModifierBirdEffect(
                canvas = canvas,
                modifier = engine.activeModifier,
                cx = birdCenterX,
                cy = birdCenterY,
                birdW = birdW.toFloat(),
                birdH = birdH.toFloat(),
                centerX = centerX,
                centerY = centerY,
                ppu = ppu,
                frame = frame,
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
        dstRect.set(spriteLeft, spriteTop, spriteLeft + spriteDrawW, spriteTop + spriteDrawH)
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

        if (isMirrored) {
            canvas.restore()
        }

        // Subtle cinematic edge vignette on HIGH graphics (outside mirror flip)
        if (isHigh) {
            if (cachedVignetteW != w || cachedVignetteH != h) {
                cachedVignetteW = w
                cachedVignetteH = h
                hdVignettePaint.shader = RadialGradient(
                    w * 0.5f, h * 0.48f, (maxOf(w, h) * 0.78f),
                    intArrayOf(Color.argb(0, 0, 0, 0), Color.argb(0, 0, 0, 0), Color.argb(34, 6, 10, 22)),
                    floatArrayOf(0f, 0.65f, 1f),
                    Shader.TileMode.CLAMP,
                )
            }
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), hdVignettePaint)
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
        if (graphicsQuality != GraphicsQuality.LOW) {
            val outerAlpha = (clamped * 0.38f).roundToInt().coerceIn(0, 255)
            strokePaint.color = (outerAlpha shl 24) or rgbColor
            strokePaint.strokeWidth = outerStroke
            val outerInset = outerStroke * 0.5f
            canvas.drawRect(outerInset, outerInset, w - outerInset, h - outerInset, strokePaint)
        }

        strokePaint.color = (clamped shl 24) or rgbColor
        strokePaint.strokeWidth = innerStroke
        val innerInset = innerStroke * 0.5f
        canvas.drawRect(innerInset, innerInset, w - innerInset, h - innerInset, strokePaint)
    }

    private fun drawModifierWorldEffect(
        canvas: Canvas,
        modifier: GameModifier,
        w: Float,
        groundY: Float,
        clock: Float,
        isHardMode: Boolean,
    ) {
        val speedMul = if (isHardMode) 1.32f else 1.0f
        when (modifier) {
            GameModifier.VARIABLE_SPACING -> {
                // Subtle horizontal glitch scanlines shifting across the sky
                for (i in 0 until 5) {
                    val phase = (clock * (0.9f + i * 0.25f) * speedMul + i * 0.37f) % 1f
                    val y = groundY * (0.14f + i * 0.17f) + sin(clock * 7f + i * 2.1f) * 14f
                    val segW = 48f + (i % 3) * 32f
                    val x = (w + segW) * phase - segW
                    val rgb = if (i % 2 == 0) 0xFF3DF5 else 0x00F5FF
                    solidPaint.color = (0x3D shl 24) or rgb
                    canvas.drawRect(x, y, x + segW, y + 3f, solidPaint)
                }
            }

            GameModifier.STRONG_GRAVITY -> {
                // Faint crimson downward gravity pull lines across the sky
                for (i in 0 until 9) {
                    val px = ((i * 79 + 23) % 94 + 3) / 100f * w
                    val py = ((clock * (310f + (i % 3) * 85f) * speedMul + i * 143f) % (groundY + 40f)) - 40f
                    val len = 26f + (i % 3) * 14f
                    solidPaint.color = (0x3B shl 24) or 0xFF4D42
                    canvas.drawRect(px, py, px + 3f, py + len, solidPaint)
                }
            }

            GameModifier.LOW_GRAVITY -> {
                // Gently rising pale-lavender lunar motes floating upward across the sky
                for (i in 0 until 10) {
                    val px = ((i * 91 + 17) % 92 + 4) / 100f * w + sin(clock * 1.6f + i * 1.3f) * 16f
                    val py = groundY - ((clock * (38f + (i % 4) * 11f) * speedMul + i * 117f) % groundY)
                    val sz = if (i % 3 == 0) 6f else 4f
                    val tw = 0.45f + 0.55f * sin(clock * 2.5f + i * 1.7f)
                    val a = (tw * 125f).roundToInt().coerceIn(25, 135)
                    solidPaint.color = (a shl 24) or 0xE4DCFF
                    canvas.drawRect(px, py, px + sz, py + sz, solidPaint)
                }
            }

            GameModifier.GHOST_PIPES -> {
                // Drifting spectral violet wisps floating lazily through the background
                for (i in 0 until 8) {
                    val px = w - ((clock * (28f + (i % 3) * 14f) * speedMul + i * 157f) % (w + 24f))
                    val py = groundY * (0.16f + (i % 5) * 0.16f) + sin(clock * 1.7f + i * 2.0f) * 18f
                    val tw = 0.35f + 0.65f * (0.5f + 0.5f * sin(clock * 2.4f + i * 1.5f))
                    val a = (tw * 115f).roundToInt().coerceIn(20, 120)
                    solidPaint.color = (a shl 24) or 0xC084FC
                    canvas.drawRect(px, py, px + 7f, py + 7f, solidPaint)
                    solidPaint.color = ((a / 2) shl 24) or 0xF3E8FF
                    canvas.drawRect(px + 2f, py + 2f, px + 5f, py + 5f, solidPaint)
                }
            }

            else -> Unit
        }
    }

    private fun drawModifierPipeEffect(
        canvas: Canvas,
        modifier: GameModifier,
        pipe: com.khytron.flappytron.game.PipePair,
        leftPx: Float,
        rightPx: Float,
        bottomPipeTopPx: Float,
        topPipeBottomPx: Float,
        groundTopPx: Float,
        pipeAlpha: Int,
        clock: Float,
        isHardMode: Boolean,
    ) {
        val midX = (leftPx + rightPx) * 0.5f
        when (modifier) {
            GameModifier.MOVING_PIPES -> {
                val vy = pipe.verticalVelocity
                if (abs(vy) > 0.12f) {
                    val movingUp = vy > 0f
                    val bob = sin(clock * 9f) * 2.5f
                    solidPaint.color = 0xE6FFBE42.toInt()
                    if (movingUp) {
                        val ay = bottomPipeTopPx + 14f - bob
                        canvas.drawRect(midX - 3f, ay - 6f, midX + 3f, ay - 2f, solidPaint)
                        canvas.drawRect(midX - 7f, ay - 2f, midX + 7f, ay + 2f, solidPaint)
                        canvas.drawRect(midX - 11f, ay + 2f, midX + 11f, ay + 5f, solidPaint)
                    } else {
                        val ay = topPipeBottomPx - 14f + bob
                        canvas.drawRect(midX - 11f, ay - 5f, midX + 11f, ay - 2f, solidPaint)
                        canvas.drawRect(midX - 7f, ay - 2f, midX + 7f, ay + 2f, solidPaint)
                        canvas.drawRect(midX - 3f, ay + 2f, midX + 3f, ay + 6f, solidPaint)
                    }
                }
            }

            GameModifier.TIGHT_SQUEEZE -> {
                // Crisp coral-pink laser rim along both inner pipe opening lips
                val pulse = 0.65f + 0.35f * sin(clock * if (isHardMode) 11f else 8f)
                val a = (pulse * 225f).roundToInt().coerceIn(80, 235)
                solidPaint.color = (a shl 24) or 0xFF2E63
                canvas.drawRect(leftPx - 2f, topPipeBottomPx - 5f, rightPx + 2f, topPipeBottomPx + 2f, solidPaint)
                canvas.drawRect(leftPx - 2f, bottomPipeTopPx - 2f, rightPx + 2f, bottomPipeTopPx + 5f, solidPaint)
            }

            GameModifier.PULSE_GAPS -> {
                // Bioluminescent teal rim breathing in exact sync with this pipe's gap
                val breath = 0.5f + 0.5f * sin(clock * engine.pulseGapFrequency + pipe.ghostPhase)
                val a = (95f + breath * 145f).roundToInt().coerceIn(60, 240)
                val thick = 3f + breath * 5f
                solidPaint.color = (a shl 24) or 0x14F195
                canvas.drawRect(leftPx - 1f, topPipeBottomPx - thick, rightPx + 1f, topPipeBottomPx + 1f, solidPaint)
                canvas.drawRect(leftPx - 1f, bottomPipeTopPx - 1f, rightPx + 1f, bottomPipeTopPx + thick, solidPaint)
            }

            GameModifier.GHOST_PIPES -> {
                // Faint spectral violet shimmer hugging the rim while phasing in/out
                if (pipeAlpha in 20..195) {
                    val shimmerAlpha = (pipeAlpha * 0.55f).roundToInt().coerceIn(18, 120)
                    solidPaint.color = (shimmerAlpha shl 24) or 0xC084FC
                    canvas.drawRect(leftPx - 1f, topPipeBottomPx - 4f, rightPx + 1f, topPipeBottomPx + 1f, solidPaint)
                    canvas.drawRect(leftPx - 1f, bottomPipeTopPx - 1f, rightPx + 1f, bottomPipeTopPx + 4f, solidPaint)
                }
            }

            GameModifier.STAIRCASE -> {
                // Crisp cobalt-blue inner opening trim bars + clean 3-step pixel stair emblem on the pipe body
                solidPaint.color = (0xA5 shl 24) or 0x3B82F6
                canvas.drawRect(leftPx - 1f, topPipeBottomPx - 3f, rightPx + 1f, topPipeBottomPx + 1f, solidPaint)
                canvas.drawRect(leftPx - 1f, bottomPipeTopPx - 1f, rightPx + 1f, bottomPipeTopPx + 3f, solidPaint)

                val stepW = 9f
                val totalW = stepW * 3f
                val emblemX = midX - totalW * 0.5f
                val baseY = if (groundTopPx - bottomPipeTopPx >= 64f) {
                    bottomPipeTopPx + 56f
                } else {
                    topPipeBottomPx - 24f
                }
                val h1 = 8f
                val h2 = 16f
                val h3 = 24f
                solidPaint.color = (0xCF shl 24) or 0x2563EB
                canvas.drawRect(emblemX, baseY - h1, emblemX + stepW, baseY, solidPaint)
                canvas.drawRect(emblemX + stepW, baseY - h2, emblemX + stepW * 2f, baseY, solidPaint)
                canvas.drawRect(emblemX + stepW * 2f, baseY - h3, emblemX + totalW, baseY, solidPaint)
                // Bright sky-blue step-top highlights
                solidPaint.color = (0xE8 shl 24) or 0xBFDBFE
                canvas.drawRect(emblemX, baseY - h1, emblemX + stepW, baseY - h1 + 3f, solidPaint)
                canvas.drawRect(emblemX + stepW, baseY - h2, emblemX + stepW * 2f, baseY - h2 + 3f, solidPaint)
                canvas.drawRect(emblemX + stepW * 2f, baseY - h3, emblemX + totalW, baseY - h3 + 3f, solidPaint)
            }

            else -> Unit
        }
    }

    private fun drawModifierBirdEffect(
        canvas: Canvas,
        modifier: GameModifier,
        cx: Float,
        cy: Float,
        birdW: Float,
        birdH: Float,
        centerX: Float,
        centerY: Float,
        ppu: Float,
        frame: Bitmap,
        clock: Float,
        isHardMode: Boolean,
    ) {
        val speedMul = if (isHardMode) 1.32f else 1.0f
        when (modifier) {
            GameModifier.DOUBLE_POINTS -> {
                // ONLY mode with the signature glowing yellow-gold circle around the bird!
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

            GameModifier.TURBO_RUSH -> {
                // Trail ONLY — no glowing circle around the bird!
                val sx = cx - birdW * 0.42f
                for (i in 0 until 4) {
                    val flicker = 0.62f + 0.38f * sin(clock * 24f + i * 1.9f)
                    val len = birdW * (0.55f + (i % 3) * 0.28f) * flicker
                    val sy = cy + (i - 1.5f) * (birdH * 0.26f)
                    solidPaint.color = when (i) {
                        1, 2 -> 0xE6FFF2A6.toInt()
                        else -> 0xCCFF8800.toInt()
                    }
                    canvas.drawRect(sx - len, sy - 2.5f, sx, sy + 2.5f, solidPaint)
                }
                // Tiny hot spark pixels trailing past the streaks
                for (i in 0 until 3) {
                    val p = (clock * 4.5f * speedMul + i * 0.33f) % 1f
                    val px = sx - birdW * (0.55f + p * 0.95f)
                    val py = cy + sin(clock * 14f + i * 2.6f) * (birdH * 0.38f)
                    val a = ((1f - p) * 225f).roundToInt().coerceIn(0, 255)
                    solidPaint.color = (a shl 24) or 0xFFD966
                    canvas.drawRect(px - 2.5f, py - 2.5f, px + 2.5f, py + 2.5f, solidPaint)
                }
            }

            GameModifier.SLOW_MOTION -> {
                // Translucent cyan hologram afterimages trailing behind the bird (no circle aura)
                val maxEchoes = echoCount.coerceAtMost(if (graphicsQuality == GraphicsQuality.LOW) 2 else 3)
                for (i in maxEchoes - 1 downTo 0) {
                    val ex = centerX + echoX[i] * ppu
                    val ey = centerY - echoY[i] * ppu
                    val alpha = when (i) {
                        0 -> 115
                        1 -> 75
                        else -> 40
                    }
                    echoPaint.alpha = alpha
                    val echoW = birdW * (frame.width.toFloat() / 17f)
                    val echoH = birdH * (frame.height.toFloat() / 12f)
                    dstRect.set(
                        (ex - echoW * 0.5f).roundToInt(),
                        (ey - echoH * 0.5f).roundToInt(),
                        (ex + echoW * 0.5f).roundToInt(),
                        (ey + echoH * 0.5f).roundToInt(),
                    )
                    canvas.save()
                    canvas.rotate(echoTilt[i], ex, ey)
                    canvas.drawBitmap(frame, null, dstRect, echoPaint)
                    canvas.restore()
                }
            }

            GameModifier.TINY_BIRD -> {
                // Crisp neon-mint corner target brackets framing the tiny bird (no circle glow)
                val pad = (birdW * 0.72f).coerceAtLeast(18f)
                val arm = 9f
                val th = 3f
                solidPaint.color = 0xE63BFF9C.toInt()
                // Top-left
                canvas.drawRect(cx - pad, cy - pad, cx - pad + arm, cy - pad + th, solidPaint)
                canvas.drawRect(cx - pad, cy - pad, cx - pad + th, cy - pad + arm, solidPaint)
                // Top-right
                canvas.drawRect(cx + pad - arm, cy - pad, cx + pad, cy - pad + th, solidPaint)
                canvas.drawRect(cx + pad - th, cy - pad, cx + pad, cy - pad + arm, solidPaint)
                // Bottom-left
                canvas.drawRect(cx - pad, cy + pad - th, cx - pad + arm, cy + pad, solidPaint)
                canvas.drawRect(cx - pad, cy + pad - arm, cx - pad + th, cy + pad, solidPaint)
                // Bottom-right
                canvas.drawRect(cx + pad - arm, cy + pad - th, cx + pad, cy + pad, solidPaint)
                canvas.drawRect(cx + pad - th, cy + pad - arm, cx + pad, cy + pad, solidPaint)
            }

            GameModifier.GIANT_BIRD -> {
                // Flap-triggered expanding orange-gold air-thump shockwave (no constant aura!)
                if (modeFlapPulseTimer > 0f) {
                    val t = 1f - (modeFlapPulseTimer / GIANT_FLAP_PULSE_DURATION).coerceIn(0f, 1f)
                    val waveR = birdW * (0.48f + t * 0.62f)
                    val waveAlpha = ((1f - t) * 205f).roundToInt().coerceIn(0, 255)
                    strokePaint.color = (waveAlpha shl 24) or 0xFF9F43
                    strokePaint.strokeWidth = 4.5f * (1f - t * 0.4f)
                    canvas.drawCircle(cx, cy, waveR, strokePaint)

                    // 2 short downward air-burst dashes under the heavy wings
                    val burstY = cy + birdH * 0.62f + t * 18f
                    solidPaint.color = ((waveAlpha * 0.85f).roundToInt() shl 24) or 0xFFD99A
                    canvas.drawRect(cx - birdW * 0.34f, burstY, cx - birdW * 0.14f, burstY + 4f, solidPaint)
                    canvas.drawRect(cx + birdW * 0.14f, burstY, cx + birdW * 0.34f, burstY + 4f, solidPaint)
                }
            }

            GameModifier.HYPER_FLAP -> {
                // Flap-triggered volt-lime wing-spark bolts radiating outward (no constant aura!)
                if (modeFlapPulseTimer > 0f) {
                    val t = 1f - (modeFlapPulseTimer / HYPER_FLAP_SPARK_DURATION).coerceIn(0f, 1f)
                    val a = ((1f - t) * 240f).roundToInt().coerceIn(0, 255)
                    val dist = birdW * (0.46f + t * 0.48f)
                    solidPaint.color = (a shl 24) or 0xE2FF4D
                    for (i in 0 until 4) {
                        val ang = i * 1.5708f + 0.7854f
                        val bx = cx + cos(ang) * dist
                        val by = cy + sin(ang) * dist
                        canvas.drawRect(bx - 4f, by - 4f, bx + 4f, by + 4f, solidPaint)
                        val bx2 = cx + cos(ang) * (dist + 7f)
                        val by2 = cy + sin(ang) * (dist + 7f)
                        solidPaint.color = ((a * 0.75f).roundToInt() shl 24) or 0xFFFFFF
                        canvas.drawRect(bx2 - 2f, by2 - 2f, bx2 + 2f, by2 + 2f, solidPaint)
                        solidPaint.color = (a shl 24) or 0xE2FF4D
                    }
                }
            }

            GameModifier.STRONG_GRAVITY -> {
                // Heavy downward gravity-drag streaks + pulsing downward chevrons pulling the bird down
                val fallFactor = if (engine.birdVelocityY < 0f) {
                    (-engine.birdVelocityY / 6.5f).coerceIn(0f, 1f)
                } else {
                    0f
                }
                val baseA = (135f + fallFactor * 95f).roundToInt().coerceIn(120, 235)
                val dragSpan = birdH * (1.85f + fallFactor * 0.45f)

                // 4 scrolling crimson/ember vertical streaks dragging downward off the bird
                for (i in 0 until 4) {
                    val p = (clock * 3.8f * speedMul + i * 0.27f) % 1f
                    val sx = cx + (i - 1.5f) * (birdW * 0.28f)
                    val sy = cy + birdH * 0.12f + p * dragSpan
                    val segLen = 12f + (1f - p) * 14f + fallFactor * 6f
                    val a = ((1f - p) * baseA).roundToInt().coerceIn(0, 235)
                    val rgb = if (i % 2 == 0) 0xFF3B30 else 0xFF784F
                    solidPaint.color = (a shl 24) or rgb
                    canvas.drawRect(sx - 2f, sy, sx + 2f, sy + segLen, solidPaint)
                }

                // 2 crisp downward pixel chevrons cycling directly underneath the bird
                for (j in 0 until 2) {
                    val cp = (clock * 2.8f * speedMul + j * 0.5f) % 1f
                    val cyOff = cy + birdH * 0.68f + cp * (birdH * 1.15f)
                    val ca = ((1f - cp) * (175f + fallFactor * 65f)).roundToInt().coerceIn(0, 240)
                    solidPaint.color = (ca shl 24) or 0xFF5A4E
                    canvas.drawRect(cx - 10f, cyOff, cx - 5f, cyOff + 3f, solidPaint)
                    canvas.drawRect(cx + 5f, cyOff, cx + 10f, cyOff + 3f, solidPaint)
                    canvas.drawRect(cx - 6f, cyOff + 3f, cx - 2f, cyOff + 6f, solidPaint)
                    canvas.drawRect(cx + 2f, cyOff + 3f, cx + 6f, cyOff + 6f, solidPaint)
                    canvas.drawRect(cx - 3f, cyOff + 6f, cx + 3f, cyOff + 9f, solidPaint)
                }
            }

            GameModifier.LOW_GRAVITY -> {
                // Flap-triggered dreamy zero-G horizontal lunar ripple + rising stardust
                if (modeFlapPulseTimer > 0f) {
                    val t = 1f - (modeFlapPulseTimer / MOON_FLAP_PULSE_DURATION).coerceIn(0f, 1f)
                    val ax = centerX + moonFlapWorldX * ppu
                    val ay = centerY - moonFlapWorldY * ppu + birdH * 0.45f
                    val rx = birdW * (0.38f + t * 0.82f)
                    val ry = birdH * (0.14f + t * 0.22f)
                    val outerA = ((1f - t) * 210f).roundToInt().coerceIn(0, 220)

                    strokePaint.color = (outerA shl 24) or 0xD8CCFF
                    strokePaint.strokeWidth = 3.5f * (1f - t * 0.35f)
                    canvas.drawOval(ax - rx, ay - ry, ax + rx, ay + ry, strokePaint)

                    val innerA = ((1f - t) * 115f).roundToInt().coerceIn(0, 140)
                    strokePaint.color = (innerA shl 24) or 0xFFFFFF
                    strokePaint.strokeWidth = 2f
                    canvas.drawOval(ax - rx * 0.62f, ay - ry * 0.62f, ax + rx * 0.62f, ay + ry * 0.62f, strokePaint)

                    // 5 tiny crisp pale-silver/lavender '+' pixel stars drifting outward & gently upward
                    val starA = ((1f - t) * 225f).roundToInt().coerceIn(0, 230)
                    for (i in 0 until 5) {
                        val spread = (i - 2) * (birdW * 0.28f) * (0.45f + t * 0.85f)
                        val lift = -t * (28f + (i % 2) * 14f) - (i % 3) * 4f
                        val sx = ax + spread
                        val sy = ay + lift
                        val rgb = if (i % 2 == 0) 0xFFFFFF else 0xD8CCFF
                        solidPaint.color = (starA shl 24) or rgb
                        canvas.drawRect(sx - 4f, sy - 1.5f, sx + 4f, sy + 1.5f, solidPaint)
                        canvas.drawRect(sx - 1.5f, sy - 4f, sx + 1.5f, sy + 4f, solidPaint)
                    }
                }
            }

            GameModifier.MOVING_PIPES,
            GameModifier.VARIABLE_SPACING,
            GameModifier.WIND_GUST,
            GameModifier.GHOST_PIPES,
            GameModifier.TIGHT_SQUEEZE,
            GameModifier.STAIRCASE,
            GameModifier.PULSE_GAPS,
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
                // Soft lunar top-edge highlight band
                solidPaint.color = ((alpha * 0.42f).roundToInt().coerceIn(0, 255) shl 24) or 0xE4DCFF
                canvas.drawRect(0f, 0f, w, 14f, solidPaint)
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
                // Clean connected 3-step pixel stair silhouettes anchored to bottom-left & bottom-right corners
                val stepW = 12f
                val baseOff = 6f
                solidPaint.color = (alpha shl 24) or 0x2563EB
                // Bottom-left ascending inward
                canvas.drawRect(baseOff, h - baseOff - 36f, baseOff + stepW, h - baseOff, solidPaint)
                canvas.drawRect(baseOff + stepW, h - baseOff - 24f, baseOff + stepW * 2f, h - baseOff, solidPaint)
                canvas.drawRect(baseOff + stepW * 2f, h - baseOff - 12f, baseOff + stepW * 3f, h - baseOff, solidPaint)
                // Bottom-right ascending outward
                canvas.drawRect(w - baseOff - stepW, h - baseOff - 36f, w - baseOff, h - baseOff, solidPaint)
                canvas.drawRect(w - baseOff - stepW * 2f, h - baseOff - 24f, w - baseOff - stepW, h - baseOff, solidPaint)
                canvas.drawRect(w - baseOff - stepW * 3f, h - baseOff - 12f, w - baseOff - stepW * 2f, h - baseOff, solidPaint)
                // Subtle light-blue step cap highlights
                solidPaint.color = (alpha shl 24) or 0xBFDBFE
                canvas.drawRect(baseOff, h - baseOff - 36f, baseOff + stepW, h - baseOff - 33f, solidPaint)
                canvas.drawRect(baseOff + stepW, h - baseOff - 24f, baseOff + stepW * 2f, h - baseOff - 21f, solidPaint)
                canvas.drawRect(baseOff + stepW * 2f, h - baseOff - 12f, baseOff + stepW * 3f, h - baseOff - 9f, solidPaint)
                canvas.drawRect(w - baseOff - stepW, h - baseOff - 36f, w - baseOff, h - baseOff - 33f, solidPaint)
                canvas.drawRect(w - baseOff - stepW * 2f, h - baseOff - 24f, w - baseOff - stepW, h - baseOff - 21f, solidPaint)
                canvas.drawRect(w - baseOff - stepW * 3f, h - baseOff - 12f, w - baseOff - stepW * 2f, h - baseOff - 9f, solidPaint)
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
                // Crisp chrono corner tick marks
                val tickLen = 22f
                val th = 5f
                solidPaint.color = (pulseAlpha shl 24) or 0xD6F7FF
                canvas.drawRect(14f, 14f, 14f + tickLen, 14f + th, solidPaint)
                canvas.drawRect(w - 14f - tickLen, 14f, w - 14f, 14f + th, solidPaint)
                canvas.drawRect(14f, h - 14f - th, 14f + tickLen, h - 14f, solidPaint)
                canvas.drawRect(w - 14f - tickLen, h - 14f - th, w - 14f, h - 14f, solidPaint)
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
        quality: GraphicsQuality,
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
            drawMovingStars(
                canvas, w, groundY, clock, baseAlpha,
                includeShootingStars = spec.hasShootingStars && quality != GraphicsQuality.LOW,
                quality = quality,
            )
        }

        if (spec.particleStyle == 0 || spec.particleColors.isEmpty()) return
        if (spec.particleStyle == 5 && quality == GraphicsQuality.LOW) return

        val colors = spec.particleColors
        val count = when (quality) {
            GraphicsQuality.LOW -> 5
            GraphicsQuality.MEDIUM -> 11
            GraphicsQuality.HIGH -> 17
        }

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
        quality: GraphicsQuality,
    ) {
        val skyLimit = groundY * 0.62f
        val starCount = when (quality) {
            GraphicsQuality.LOW -> 6
            GraphicsQuality.MEDIUM -> 10
            GraphicsQuality.HIGH -> 18
        }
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
            modeFlapPulseTimer = 0f
            echoCount = 0
            echoSampleTimer = 0f
        }

        // Detect new flap -> spawn 5 soft feather/air-puff pixels behind bird
        if (engine.flapEventId != lastFlapEventId) {
            lastFlapEventId = engine.flapEventId
            when (engine.activeModifier) {
                GameModifier.GIANT_BIRD -> modeFlapPulseTimer = GIANT_FLAP_PULSE_DURATION
                GameModifier.HYPER_FLAP -> modeFlapPulseTimer = HYPER_FLAP_SPARK_DURATION
                GameModifier.LOW_GRAVITY -> {
                    modeFlapPulseTimer = MOON_FLAP_PULSE_DURATION
                    moonFlapWorldX = engine.birdX
                    moonFlapWorldY = engine.birdY
                }
                else -> Unit
            }
            val palette = activeSkinSpec.featherPalette
            val puffCount = when (graphicsQuality) {
                GraphicsQuality.LOW -> 2
                GraphicsQuality.MEDIUM -> 5
                GraphicsQuality.HIGH -> 7
            }
            for (i in 0 until puffCount) {
                val p = nextJuiceParticle()
                p.x = engine.birdX - 0.18f - (i % 3) * 0.08f
                p.y = engine.birdY - 0.06f + (i - 2) * 0.045f
                p.vx = -1.6f - (i % 3) * 0.55f
                p.vy = -0.8f - (i % 2) * 0.7f
                p.age = 0f
                p.maxAge = 0.28f + (i % 3) * 0.05f
                p.sizePx = if (i % 2 == 0) 7f else 5f
                p.colorRgb = palette[i % palette.size]
            }
        }

        // Solar Seraphim (PB 1000) passive prismatic stardust trail while flying!
        if (activeSkinSpec.hasPrismaticTrail && engine.phase == GamePhase.PLAYING) {
            prismaticTrailTimer += dt
            if (prismaticTrailTimer >= 0.055f) {
                prismaticTrailTimer = 0f
                val palette = activeSkinSpec.featherPalette
                val p = nextJuiceParticle()
                p.x = engine.birdX - 0.28f
                p.y = engine.birdY + sin(ambientClockSeconds * 9f) * 0.12f
                p.vx = -2.2f
                p.vy = sin(ambientClockSeconds * 13f) * 0.45f
                p.age = 0f
                p.maxAge = 0.36f
                p.sizePx = if (prismaticColorIdx % 2 == 0) 8f else 6f
                p.colorRgb = palette[prismaticColorIdx % palette.size]
                prismaticColorIdx = (prismaticColorIdx + 1) % palette.size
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
        if (modeFlapPulseTimer > 0f) {
            modeFlapPulseTimer = (modeFlapPulseTimer - dt).coerceAtLeast(0f)
            if (engine.activeModifier == GameModifier.LOW_GRAVITY && engine.phase == GamePhase.PLAYING) {
                moonFlapWorldX -= engine.currentPipeSpeed * 0.45f * dt
            }
        }

        if (engine.phase == GamePhase.PLAYING && engine.activeModifier == GameModifier.SLOW_MOTION) {
            echoSampleTimer += dt
            if (echoSampleTimer >= 0.045f) {
                echoSampleTimer = 0f
                for (i in 3 downTo 1) {
                    echoX[i] = echoX[i - 1]
                    echoY[i] = echoY[i - 1]
                    echoTilt[i] = echoTilt[i - 1]
                }
                echoX[0] = engine.birdX
                echoY[0] = engine.birdY
                echoTilt[0] = birdTiltDeg
                echoCount = (echoCount + 1).coerceAtMost(4)
            }
        } else {
            echoCount = 0
            echoSampleTimer = 0f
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

    private fun argbScaled(baseAlpha: Int, rgb: Int, scale: Float): Int {
        val a = (baseAlpha * scale).roundToInt().coerceIn(0, 255)
        return (a shl 24) or (rgb and 0x00FFFFFF)
    }

    private fun drawHighSkyCelestialAndClouds(
        canvas: Canvas,
        w: Float,
        groundY: Float,
        curIdx: Int,
        nextIdx: Int,
        blend: Float,
        isBlending: Boolean,
    ) {
        val activeBiomeIdx = if (isBlending && blend >= 0.5f) nextIdx else curIdx
        val alphaScale = when {
            !isBlending -> 1f
            blend >= 0.5f -> ((blend - 0.5f) * 2f).coerceIn(0f, 1f)
            else -> ((0.5f - blend) * 2f).coerceIn(0f, 1f)
        }
        if (alphaScale <= 0.02f) return

        drawBiomeCelestial(canvas, w, groundY, activeBiomeIdx, alphaScale)
        drawBiomeSkyClouds(canvas, w, groundY, activeBiomeIdx, alphaScale)
    }

    private fun drawCelestialShafts(
        canvas: Canvas,
        w: Float,
        groundY: Float,
        cx: Float,
        cy: Float,
        shaftRgb: Int,
        baseAlpha: Int,
        alphaScale: Float,
        shaftCount: Int = 2,
    ) {
        val shaftEndY = groundY * 0.62f
        val wi = w.roundToInt()
        val colorKey = (baseAlpha shl 24) or (shaftRgb and 0x00FFFFFF)
        if (cachedSunW != wi || abs(cachedSunGroundY - groundY) > 1f || cachedSunColor != colorKey) {
            cachedSunW = wi
            cachedSunGroundY = groundY
            cachedSunColor = colorKey
            hdSunRayShader = LinearGradient(
                cx, cy, cx - w * 0.24f, shaftEndY,
                intArrayOf(
                    Color.argb(baseAlpha, Color.red(shaftRgb), Color.green(shaftRgb), Color.blue(shaftRgb)),
                    Color.argb(0, Color.red(shaftRgb), Color.green(shaftRgb), Color.blue(shaftRgb)),
                ),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        hdSunRayPaint.shader = hdSunRayShader
        hdSunRayPaint.alpha = (255f * alphaScale).roundToInt().coerceIn(0, 255)
        for (r in 0 until shaftCount) {
            val drift = sin(ambientClockSeconds * 0.26f + r * 1.6f) * w * 0.03f
            val bx0 = cx - 18f + r * 52f + drift
            hdRayPath.reset()
            hdRayPath.moveTo(bx0, cy)
            hdRayPath.lineTo(bx0 + 34f, cy)
            hdRayPath.lineTo(bx0 - w * 0.24f, shaftEndY)
            hdRayPath.lineTo(bx0 - w * 0.34f, shaftEndY)
            hdRayPath.close()
            canvas.drawPath(hdRayPath, hdSunRayPaint)
        }
        hdSunRayPaint.shader = null
        hdSunRayPaint.alpha = 255
    }

    private fun drawStarGlint(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        arm: Float,
        thickness: Float,
        colorArgb: Int,
    ) {
        hdCelestialPaint.color = colorArgb
        canvas.drawRect(cx - arm, cy - thickness * 0.5f, cx + arm, cy + thickness * 0.5f, hdCelestialPaint)
        canvas.drawRect(cx - thickness * 0.5f, cy - arm, cx + thickness * 0.5f, cy + arm, hdCelestialPaint)
    }

    private fun drawBiomeCelestial(
        canvas: Canvas,
        w: Float,
        groundY: Float,
        biomeIndex: Int,
        alphaScale: Float,
    ) {
        val cx = w * 0.77f
        val cy = groundY * 0.19f
        val r = w * 0.056f
        val clock = ambientClockSeconds

        when (biomeIndex) {
            0 -> { // Sunny Meadow — classic warm golden sun + soft diagonal sunbeams
                drawCelestialShafts(canvas, w, groundY, cx, cy, 0xFFF4C4, 28, alphaScale)
                hdCelestialPaint.color = argbScaled(36, 0xFFF4C4, alphaScale)
                canvas.drawCircle(cx, cy, r * 2.7f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(70, 0xFFF4C4, alphaScale)
                canvas.drawCircle(cx, cy, r * 1.65f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(195, 0xFFFFF5, alphaScale)
                canvas.drawCircle(cx, cy, r * 0.96f, hdCelestialPaint)
            }

            1 -> { // Amber Autumn — pale dusk harvest crescent moon opposite the horizon sunset
                hdCelestialPaint.color = argbScaled(36, 0xFFF2D6, alphaScale)
                canvas.drawCircle(cx, cy, r * 2.15f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(62, 0xFFE6C2, alphaScale)
                canvas.drawCircle(cx, cy, r * 1.42f, hdCelestialPaint)
                hdRayPath.reset()
                hdRayPath.addCircle(cx, cy, r * 1.04f, Path.Direction.CW)
                hdMoonCutPath.reset()
                hdMoonCutPath.addCircle(cx + r * 0.44f, cy - r * 0.16f, r * 0.88f, Path.Direction.CW)
                hdRayPath.op(hdMoonCutPath, Path.Op.DIFFERENCE)
                hdCelestialPaint.color = argbScaled(230, 0xFFF6E3, alphaScale)
                canvas.drawPath(hdRayPath, hdCelestialPaint)
                drawStarGlint(canvas, cx - r * 1.35f, cy - r * 0.55f, r * 0.28f, 2.5f, argbScaled(195, 0xFFF8E6, alphaScale))
            }

            2 -> { // Abyssal Magma — cracked volcanic blood moon / molten core
                val pulse = 0.9f + 0.1f * sin(clock * 2.4f)
                hdCelestialPaint.color = argbScaled(52, 0xCC2218, alphaScale)
                canvas.drawCircle(cx, cy, r * 2.5f * pulse, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(95, 0xFF5A1F, alphaScale)
                canvas.drawCircle(cx, cy, r * 1.48f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(230, 0xFF7B24, alphaScale)
                canvas.drawCircle(cx, cy, r * 1.06f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(215, 0xFFE066, alphaScale)
                canvas.drawCircle(cx - r * 0.18f, cy - r * 0.18f, r * 0.42f, hdCelestialPaint)
                // Dark volcanic crust fissures across the molten face
                hdCelestialPaint.color = argbScaled(210, 0x2B0C10, alphaScale)
                canvas.drawRect(cx - r * 0.85f, cy + r * 0.08f, cx + r * 0.72f, cy + r * 0.22f, hdCelestialPaint)
                canvas.drawRect(cx - r * 0.35f, cy - r * 0.65f, cx + r * 0.55f, cy - r * 0.48f, hdCelestialPaint)
                canvas.drawRect(cx - r * 0.15f, cy + r * 0.44f, cx + r * 0.65f, cy + r * 0.58f, hdCelestialPaint)
            }

            3 -> { // Astral Void — tilted ringed violet exoplanet
                hdCelestialPaint.color = argbScaled(48, 0xA855F7, alphaScale)
                canvas.drawCircle(cx, cy, r * 2.3f, hdCelestialPaint)
                // Back half of tilted ring
                canvas.save()
                canvas.rotate(-22f, cx, cy)
                hdCelestialStrokePaint.color = argbScaled(150, 0xE0B3FF, alphaScale)
                hdCelestialStrokePaint.strokeWidth = r * 0.22f
                hdOvalRect.set(cx - r * 2.0f, cy - r * 0.48f, cx + r * 2.0f, cy + r * 0.48f)
                canvas.drawArc(hdOvalRect, 180f, 180f, false, hdCelestialStrokePaint)
                canvas.restore()
                // Planet sphere + dark shadowed crescent
                hdCelestialPaint.color = argbScaled(235, 0x7C3AED, alphaScale)
                canvas.drawCircle(cx, cy, r * 1.02f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(175, 0xD8B4FE, alphaScale)
                canvas.drawCircle(cx - r * 0.26f, cy - r * 0.24f, r * 0.56f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(165, 0x1E1038, alphaScale)
                canvas.drawCircle(cx + r * 0.30f, cy + r * 0.22f, r * 0.80f, hdCelestialPaint)
                // Front half of tilted ring
                canvas.save()
                canvas.rotate(-22f, cx, cy)
                hdCelestialStrokePaint.color = argbScaled(195, 0x93E5FF, alphaScale)
                hdCelestialStrokePaint.strokeWidth = r * 0.20f
                hdOvalRect.set(cx - r * 2.0f, cy - r * 0.48f, cx + r * 2.0f, cy + r * 0.48f)
                canvas.drawArc(hdOvalRect, 0f, 180f, false, hdCelestialStrokePaint)
                canvas.restore()
            }

            4 -> { // Celestial Aurora — glowing emerald-cyan crescent moon
                val pulse = 0.85f + 0.15f * sin(clock * 1.8f)
                hdCelestialPaint.color = argbScaled(42, 0x52FFBE, alphaScale)
                canvas.drawCircle(cx, cy, r * 2.4f * pulse, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(75, 0x7CF7FF, alphaScale)
                canvas.drawCircle(cx, cy, r * 1.5f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(230, 0xD6FFF5, alphaScale)
                canvas.drawCircle(cx, cy, r * 1.0f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(255, 0x061326, alphaScale)
                canvas.drawCircle(cx + r * 0.42f, cy - r * 0.14f, r * 0.86f, hdCelestialPaint)
                drawStarGlint(canvas, cx - r * 1.35f, cy - r * 0.7f, r * 0.32f, 3f, argbScaled(210, 0xFFE57F, alphaScale))
            }

            5 -> { // Sakura Spring — pastel rose-blush spring sun
                hdCelestialPaint.color = argbScaled(52, 0xFFC2DA, alphaScale)
                canvas.drawCircle(cx, cy, r * 2.6f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(88, 0xFFE4EE, alphaScale)
                canvas.drawCircle(cx, cy, r * 1.6f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(220, 0xFFF5F8, alphaScale)
                canvas.drawCircle(cx, cy, r * 0.96f, hdCelestialPaint)
            }

            6 -> { // Sunken Atlantis — shimmering underwater caustic sun disc
                val ripple = 0.92f + 0.08f * sin(clock * 3.0f)
                drawCelestialShafts(canvas, w, groundY, cx, cy, 0x64F4E8, 34, alphaScale)
                hdCelestialStrokePaint.color = argbScaled(105, 0xA6FFF5, alphaScale)
                hdCelestialStrokePaint.strokeWidth = 3.5f
                canvas.drawCircle(cx, cy, r * 1.85f * ripple, hdCelestialStrokePaint)
                hdCelestialStrokePaint.color = argbScaled(145, 0x64F4E8, alphaScale)
                hdCelestialStrokePaint.strokeWidth = 3f
                canvas.drawCircle(cx, cy, r * 1.32f, hdCelestialStrokePaint)
                hdCelestialPaint.color = argbScaled(175, 0xD8FFF9, alphaScale)
                canvas.drawCircle(cx, cy, r * 0.90f, hdCelestialPaint)
            }

            7 -> { // Golden Pharaoh Sands — blazing desert solar disk + crisp halo ring
                drawCelestialShafts(canvas, w, groundY, cx, cy, 0xFFD447, 30, alphaScale)
                hdCelestialPaint.color = argbScaled(46, 0xFFB82E, alphaScale)
                canvas.drawCircle(cx, cy, r * 2.8f, hdCelestialPaint)
                hdCelestialStrokePaint.color = argbScaled(145, 0xFFF0B3, alphaScale)
                hdCelestialStrokePaint.strokeWidth = 3f
                canvas.drawCircle(cx, cy, r * 1.72f, hdCelestialStrokePaint)
                hdCelestialPaint.color = argbScaled(225, 0xFFE98A, alphaScale)
                canvas.drawCircle(cx, cy, r * 1.08f, hdCelestialPaint)
            }

            8 -> { // Emerald Rainforest — misty jungle lime-gold sunburst
                drawCelestialShafts(canvas, w, groundY, cx, cy, 0xD9FF8C, 28, alphaScale)
                hdCelestialPaint.color = argbScaled(42, 0x9DFF70, alphaScale)
                canvas.drawCircle(cx, cy, r * 2.6f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(82, 0xE5FFB8, alphaScale)
                canvas.drawCircle(cx, cy, r * 1.5f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(195, 0xF5FFE0, alphaScale)
                canvas.drawCircle(cx, cy, r * 0.90f, hdCelestialPaint)
            }

            9 -> { // Glacier Peaks — frosted ice moon with frozen halo ring
                hdCelestialPaint.color = argbScaled(44, 0x9BE8FF, alphaScale)
                canvas.drawCircle(cx, cy, r * 2.3f, hdCelestialPaint)
                hdCelestialStrokePaint.color = argbScaled(145, 0xD8F6FF, alphaScale)
                hdCelestialStrokePaint.strokeWidth = 3.5f
                canvas.drawCircle(cx, cy, r * 1.62f, hdCelestialStrokePaint)
                hdCelestialPaint.color = argbScaled(225, 0xEBFBFF, alphaScale)
                canvas.drawCircle(cx, cy, r * 0.96f, hdCelestialPaint)
                drawStarGlint(canvas, cx, cy, r * 2.15f, 2.5f, argbScaled(115, 0xFFFFFF, alphaScale))
            }

            10 -> { // Cyberpunk Neon City — holographic scanline cyan/magenta holo-moon
                hdCelestialPaint.color = argbScaled(48, 0xFF2E93, alphaScale)
                canvas.drawCircle(cx, cy, r * 2.3f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(220, 0x00F5FF, alphaScale)
                canvas.drawCircle(cx, cy, r * 1.06f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(180, 0xFF2E93, alphaScale)
                canvas.drawCircle(cx, cy + r * 0.25f, r * 0.78f, hdCelestialPaint)
                // Sleek horizontal hologram scanline slices
                hdCelestialPaint.color = argbScaled(235, 0x090418, alphaScale)
                for (si in 0 until 4) {
                    val sy = cy - r * 0.45f + si * (r * 0.34f)
                    canvas.drawRect(cx - r * 1.15f, sy, cx + r * 1.15f, sy + r * 0.11f, hdCelestialPaint)
                }
                hdCelestialStrokePaint.color = argbScaled(175, 0x00F5FF, alphaScale)
                hdCelestialStrokePaint.strokeWidth = 3f
                canvas.drawCircle(cx, cy, r * 1.42f, hdCelestialStrokePaint)
            }

            11 -> { // Bioluminescent Mushroom Cavern — pulsing spore-lantern cluster + orbiting spores
                val pulse = 0.85f + 0.15f * sin(clock * 2.5f)
                hdCelestialPaint.color = argbScaled(48, 0x45F5D8, alphaScale)
                canvas.drawCircle(cx, cy, r * 2.1f * pulse, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(205, 0x45F5D8, alphaScale)
                canvas.drawCircle(cx - r * 0.22f, cy, r * 0.65f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(195, 0xFF70D9, alphaScale)
                canvas.drawCircle(cx + r * 0.38f, cy - r * 0.28f, r * 0.46f, hdCelestialPaint)
                for (si in 0 until 3) {
                    val ang = clock * (1.1f + si * 0.35f) + si * 2.094f
                    val ox = cx + cos(ang) * r * (1.35f + (si % 2) * 0.28f)
                    val oy = cy + sin(ang) * r * 0.95f
                    hdCelestialPaint.color = argbScaled(210, if (si % 2 == 0) 0xA6FFF5 else 0xFFB8EC, alphaScale)
                    canvas.drawCircle(ox, oy, r * 0.16f, hdCelestialPaint)
                }
            }

            12 -> { // Steampunk Skyworks — rotating brass clockwork gear-sun
                hdCelestialPaint.color = argbScaled(42, 0xE0A04B, alphaScale)
                canvas.drawCircle(cx, cy, r * 2.2f, hdCelestialPaint)
                canvas.save()
                canvas.rotate(clock * 14f, cx, cy)
                hdCelestialPaint.color = argbScaled(220, 0xC6863E, alphaScale)
                for (ti in 0 until 8) {
                    canvas.rotate(45f, cx, cy)
                    canvas.drawRect(cx - r * 0.18f, cy - r * 1.38f, cx + r * 0.18f, cy - r * 0.85f, hdCelestialPaint)
                }
                canvas.restore()
                hdCelestialPaint.color = argbScaled(235, 0xE8B464, alphaScale)
                canvas.drawCircle(cx, cy, r * 1.0f, hdCelestialPaint)
                hdCelestialStrokePaint.color = argbScaled(200, 0x6E4521, alphaScale)
                hdCelestialStrokePaint.strokeWidth = r * 0.16f
                canvas.drawCircle(cx, cy, r * 0.66f, hdCelestialStrokePaint)
                hdCelestialPaint.color = argbScaled(235, 0xFFF2C8, alphaScale)
                canvas.drawCircle(cx, cy, r * 0.34f, hdCelestialPaint)
            }

            13 -> { // Candy Kingdom — cheerful pastel lollipop swirl sun
                hdCelestialPaint.color = argbScaled(52, 0xFF9EC7, alphaScale)
                canvas.drawCircle(cx, cy, r * 2.2f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(230, 0xFF78B8, alphaScale)
                canvas.drawCircle(cx, cy, r * 1.08f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(230, 0xFFF08A, alphaScale)
                canvas.drawCircle(cx, cy, r * 0.78f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(230, 0xFF78B8, alphaScale)
                canvas.drawCircle(cx, cy, r * 0.50f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(240, 0xFFFFFF, alphaScale)
                canvas.drawCircle(cx, cy, r * 0.24f, hdCelestialPaint)
                drawStarGlint(canvas, cx - r * 1.35f, cy - r * 0.68f, r * 0.34f, 3.5f, argbScaled(225, 0xFFFFFF, alphaScale))
            }

            14 -> { // Haunted Midnight Manor — eerie cratered full moon
                hdCelestialPaint.color = argbScaled(38, 0x9EFFA6, alphaScale)
                canvas.drawCircle(cx, cy, r * 2.3f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(225, 0xDCEFD8, alphaScale)
                canvas.drawCircle(cx, cy, r * 1.12f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(95, 0x6B8570, alphaScale)
                canvas.drawCircle(cx - r * 0.38f, cy - r * 0.22f, r * 0.26f, hdCelestialPaint)
                canvas.drawCircle(cx + r * 0.32f, cy + r * 0.28f, r * 0.32f, hdCelestialPaint)
                canvas.drawCircle(cx + r * 0.16f, cy - r * 0.45f, r * 0.16f, hdCelestialPaint)
            }

            15 -> { // Toxic Wasteland — pulsing radioactive acid-green sun
                val pulse = 0.88f + 0.12f * sin(clock * 3.1f)
                hdCelestialPaint.color = argbScaled(46, 0xA8FF2E, alphaScale)
                canvas.drawCircle(cx, cy, r * 2.4f * pulse, hdCelestialPaint)
                hdCelestialStrokePaint.color = argbScaled(150, 0xFFD82E, alphaScale)
                hdCelestialStrokePaint.strokeWidth = 3.5f
                canvas.drawCircle(cx, cy, r * 1.56f * pulse, hdCelestialStrokePaint)
                hdCelestialPaint.color = argbScaled(225, 0xD2FF4D, alphaScale)
                canvas.drawCircle(cx, cy, r * 0.98f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(200, 0xF7FF9E, alphaScale)
                canvas.drawCircle(cx, cy, r * 0.48f, hdCelestialPaint)
            }

            16 -> { // Crystalline Geode Cavern — bobbing faceted prism crystal
                val bobY = cy + sin(clock * 1.9f) * r * 0.18f
                hdCelestialPaint.color = argbScaled(46, 0x70E8FF, alphaScale)
                canvas.drawCircle(cx, bobY, r * 2.0f, hdCelestialPaint)
                // Outer cyan crystal diamond
                hdRayPath.reset()
                hdRayPath.moveTo(cx, bobY - r * 1.45f)
                hdRayPath.lineTo(cx + r * 0.95f, bobY)
                hdRayPath.lineTo(cx, bobY + r * 1.45f)
                hdRayPath.lineTo(cx - r * 0.95f, bobY)
                hdRayPath.close()
                hdCelestialPaint.color = argbScaled(220, 0x70E8FF, alphaScale)
                canvas.drawPath(hdRayPath, hdCelestialPaint)
                // Inner magenta-white facet
                hdRayPath.reset()
                hdRayPath.moveTo(cx, bobY - r * 1.05f)
                hdRayPath.lineTo(cx + r * 0.46f, bobY)
                hdRayPath.lineTo(cx, bobY + r * 1.05f)
                hdRayPath.lineTo(cx - r * 0.46f, bobY)
                hdRayPath.close()
                hdCelestialPaint.color = argbScaled(195, 0xFF85DF, alphaScale)
                canvas.drawPath(hdRayPath, hdCelestialPaint)
                drawStarGlint(canvas, cx - r * 0.25f, bobY - r * 0.65f, r * 0.36f, 3f, argbScaled(235, 0xFFFFFF, alphaScale))
            }

            17 -> { // Red Mars Colony — dusty Martian sun + drifting asteroid moon
                hdCelestialPaint.color = argbScaled(48, 0xE87A4A, alphaScale)
                canvas.drawCircle(cx, cy, r * 2.1f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(210, 0xFFD0B2, alphaScale)
                canvas.drawCircle(cx, cy, r * 0.72f, hdCelestialPaint)
                // Drifting Phobos-style jagged asteroid nearby
                val ax = cx - r * 1.95f + sin(clock * 0.6f) * r * 0.38f
                val ay = cy + r * 0.85f + cos(clock * 0.6f) * r * 0.14f
                hdRayPath.reset()
                hdRayPath.moveTo(ax - r * 0.52f, ay - r * 0.10f)
                hdRayPath.lineTo(ax - r * 0.18f, ay - r * 0.42f)
                hdRayPath.lineTo(ax + r * 0.38f, ay - r * 0.30f)
                hdRayPath.lineTo(ax + r * 0.58f, ay + r * 0.12f)
                hdRayPath.lineTo(ax + r * 0.15f, ay + r * 0.40f)
                hdRayPath.lineTo(ax - r * 0.42f, ay + r * 0.28f)
                hdRayPath.close()
                hdCelestialPaint.color = argbScaled(230, 0x5C2C20, alphaScale)
                canvas.drawPath(hdRayPath, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(190, 0x3D1B14, alphaScale)
                canvas.drawCircle(ax - r * 0.10f, ay + r * 0.04f, r * 0.14f, hdCelestialPaint)
                canvas.drawCircle(ax + r * 0.24f, ay - r * 0.10f, r * 0.10f, hdCelestialPaint)
            }

            18 -> { // Stormy Thunder Peaks — brooding storm vortex + periodic lightning flash
                val flashPeriod = clock % 4.6f
                val flashOn = flashPeriod < 0.14f || (flashPeriod in 0.22f..0.30f)
                val eyeRgb = if (flashOn) 0xD4F0FF else 0x4A6382
                hdCelestialPaint.color = argbScaled(if (flashOn) 95 else 48, eyeRgb, alphaScale)
                canvas.drawCircle(cx, cy, r * 2.4f, hdCelestialPaint)
                hdCelestialStrokePaint.color = argbScaled(if (flashOn) 210 else 110, if (flashOn) 0xFFFFFF else 0x7DA1C4, alphaScale)
                hdCelestialStrokePaint.strokeWidth = 3.5f
                canvas.drawCircle(cx, cy, r * 1.18f, hdCelestialStrokePaint)
                hdCelestialPaint.color = argbScaled(210, if (flashOn) 0xE6F7FF else 0x263242, alphaScale)
                canvas.drawCircle(cx, cy, r * 0.85f, hdCelestialPaint)
                if (flashOn) {
                    hdRayPath.reset()
                    hdRayPath.moveTo(cx + r * 0.08f, cy + r * 0.2f)
                    hdRayPath.lineTo(cx - r * 0.42f, cy + r * 1.45f)
                    hdRayPath.lineTo(cx + r * 0.05f, cy + r * 1.45f)
                    hdRayPath.lineTo(cx - r * 0.32f, cy + r * 2.8f)
                    hdRayPath.lineTo(cx + r * 0.45f, cy + r * 1.18f)
                    hdRayPath.lineTo(cx + r * 0.02f, cy + r * 1.18f)
                    hdRayPath.close()
                    hdCelestialPaint.color = argbScaled(240, 0xE0F7FF, alphaScale)
                    canvas.drawPath(hdRayPath, hdCelestialPaint)
                }
            }

            19 -> { // Synthwave Outrun — iconic striped retro sunset sun
                val sy = cy + groundY * 0.04f
                val sr = r * 1.42f
                hdCelestialPaint.color = argbScaled(52, 0xFF2E93, alphaScale)
                canvas.drawCircle(cx, sy, sr * 1.85f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(235, 0xFFE066, alphaScale)
                canvas.drawCircle(cx, sy, sr, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(215, 0xFF2E93, alphaScale)
                hdOvalRect.set(cx - sr, sy - sr, cx + sr, sy + sr)
                canvas.drawArc(hdOvalRect, 0f, 180f, true, hdCelestialPaint)
                // 4 widening retro horizontal sunset scan-gaps
                hdCelestialPaint.color = argbScaled(255, 0x12042B, alphaScale)
                for (gi in 0 until 4) {
                    val gy = sy + sr * (0.14f + gi * 0.21f)
                    val gh = sr * (0.045f + gi * 0.028f)
                    canvas.drawRect(cx - sr - 4f, gy, cx + sr + 4f, gy + gh, hdCelestialPaint)
                }
            }

            20 -> { // Floating Sky Citadel — radiant golden-white sun with twin halo rings
                drawCelestialShafts(canvas, w, groundY, cx, cy, 0xFFFFFF, 34, alphaScale)
                hdCelestialPaint.color = argbScaled(48, 0xFFFFFF, alphaScale)
                canvas.drawCircle(cx, cy, r * 2.8f, hdCelestialPaint)
                hdCelestialStrokePaint.color = argbScaled(155, 0xFFE484, alphaScale)
                hdCelestialStrokePaint.strokeWidth = 3f
                canvas.drawCircle(cx, cy, r * 1.9f, hdCelestialStrokePaint)
                hdCelestialStrokePaint.color = argbScaled(180, 0xFFFFFF, alphaScale)
                hdCelestialStrokePaint.strokeWidth = 2.5f
                canvas.drawCircle(cx, cy, r * 1.42f, hdCelestialStrokePaint)
                hdCelestialPaint.color = argbScaled(235, 0xFFFFFA, alphaScale)
                canvas.drawCircle(cx, cy, r * 1.0f, hdCelestialPaint)
            }

            21 -> { // Bamboo Mist Highlands — serene pale jade-cream rising sun
                hdCelestialPaint.color = argbScaled(36, 0xC8FFC2, alphaScale)
                canvas.drawCircle(cx, cy, r * 2.5f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(70, 0xE6FFE8, alphaScale)
                canvas.drawCircle(cx, cy, r * 1.55f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(210, 0xF5FFF6, alphaScale)
                canvas.drawCircle(cx, cy, r * 0.92f, hdCelestialPaint)
            }

            22 -> { // Solar Corona — roaring active flare star with prominence loops
                val pulse = 0.90f + 0.10f * sin(clock * 4.2f)
                drawCelestialShafts(canvas, w, groundY, cx, cy, 0xFF8C1A, 38, alphaScale)
                hdCelestialPaint.color = argbScaled(60, 0xFF4500, alphaScale)
                canvas.drawCircle(cx, cy, r * 2.8f * pulse, hdCelestialPaint)
                hdCelestialStrokePaint.color = argbScaled(195, 0xFF9E2C, alphaScale)
                hdCelestialStrokePaint.strokeWidth = r * 0.16f
                hdOvalRect.set(cx - r * 1.75f, cy - r * 0.85f, cx - r * 0.45f, cy + r * 0.45f)
                canvas.drawArc(hdOvalRect, 110f, 175f, false, hdCelestialStrokePaint)
                hdOvalRect.set(cx + r * 0.45f, cy - r * 0.55f, cx + r * 1.75f, cy + r * 0.75f)
                canvas.drawArc(hdOvalRect, 290f, 175f, false, hdCelestialStrokePaint)
                hdCelestialPaint.color = argbScaled(235, 0xFFF275, alphaScale)
                canvas.drawCircle(cx, cy, r * 1.12f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(240, 0xFFFFFF, alphaScale)
                canvas.drawCircle(cx, cy, r * 0.62f, hdCelestialPaint)
            }

            23 -> { // Quantum Matrix — counter-rotating wireframe digital matrix core
                hdCelestialPaint.color = argbScaled(42, 0x38FF85, alphaScale)
                canvas.drawCircle(cx, cy, r * 2.1f, hdCelestialPaint)
                hdCelestialStrokePaint.color = argbScaled(195, 0x38FF85, alphaScale)
                hdCelestialStrokePaint.strokeWidth = 3f
                canvas.save()
                canvas.rotate(clock * 22f, cx, cy)
                canvas.drawRect(cx - r * 1.05f, cy - r * 1.05f, cx + r * 1.05f, cy + r * 1.05f, hdCelestialStrokePaint)
                canvas.restore()
                canvas.save()
                canvas.rotate(-clock * 32f + 45f, cx, cy)
                hdCelestialStrokePaint.color = argbScaled(220, 0xC8FFD8, alphaScale)
                canvas.drawRect(cx - r * 0.78f, cy - r * 0.78f, cx + r * 0.78f, cy + r * 0.78f, hdCelestialStrokePaint)
                canvas.restore()
                hdCelestialPaint.color = argbScaled(235, 0x38FF85, alphaScale)
                canvas.drawRect(cx - r * 0.30f, cy - r * 0.30f, cx + r * 0.30f, cy + r * 0.30f, hdCelestialPaint)
            }

            24 -> { // Event Horizon Singularity — black hole with tilted blazing accretion disk
                hdCelestialPaint.color = argbScaled(48, 0xFF9F2E, alphaScale)
                canvas.drawCircle(cx, cy, r * 2.4f, hdCelestialPaint)
                // Back accretion disk
                canvas.save()
                canvas.rotate(-18f, cx, cy)
                hdCelestialStrokePaint.color = argbScaled(180, 0xFF7B1F, alphaScale)
                hdCelestialStrokePaint.strokeWidth = r * 0.36f
                hdOvalRect.set(cx - r * 2.2f, cy - r * 0.44f, cx + r * 2.2f, cy + r * 0.44f)
                canvas.drawArc(hdOvalRect, 180f, 180f, false, hdCelestialStrokePaint)
                canvas.restore()
                // Photon ring + pitch-black event horizon
                hdCelestialPaint.color = argbScaled(235, 0xFFEBAA, alphaScale)
                canvas.drawCircle(cx, cy, r * 1.04f, hdCelestialPaint)
                hdCelestialPaint.color = argbScaled(255, 0x04030A, alphaScale)
                canvas.drawCircle(cx, cy, r * 0.88f, hdCelestialPaint)
                // Front blazing accretion arc
                canvas.save()
                canvas.rotate(-18f, cx, cy)
                hdCelestialStrokePaint.color = argbScaled(220, 0xFFC85C, alphaScale)
                hdCelestialStrokePaint.strokeWidth = r * 0.28f
                hdOvalRect.set(cx - r * 2.2f, cy - r * 0.44f, cx + r * 2.2f, cy + r * 0.44f)
                canvas.drawArc(hdOvalRect, 0f, 180f, false, hdCelestialStrokePaint)
                canvas.restore()
            }

            else -> { // 25: Ascended Prismatic Infinity — hue-cycling rainbow cosmic star
                val huePos = (clock * 0.45f) % PRISM_COLORS.size
                val i0 = huePos.toInt() % PRISM_COLORS.size
                val i1 = (i0 + 1) % PRISM_COLORS.size
                val frac = huePos - floor(huePos)
                val prismA = lerpArgb(PRISM_COLORS[i0], PRISM_COLORS[i1], frac)
                val prismB = lerpArgb(PRISM_COLORS[(i0 + 2) % PRISM_COLORS.size], PRISM_COLORS[(i1 + 2) % PRISM_COLORS.size], frac)

                drawCelestialShafts(canvas, w, groundY, cx, cy, prismA, 34, alphaScale)
                hdCelestialPaint.color = argbScaled(52, prismA, alphaScale)
                canvas.drawCircle(cx, cy, r * 2.7f, hdCelestialPaint)
                canvas.save()
                canvas.rotate(sin(clock * 0.7f) * 18f - 16f, cx, cy)
                hdCelestialStrokePaint.color = argbScaled(195, prismB, alphaScale)
                hdCelestialStrokePaint.strokeWidth = r * 0.16f
                hdOvalRect.set(cx - r * 2.0f, cy - r * 0.52f, cx + r * 2.0f, cy + r * 0.52f)
                canvas.drawOval(hdOvalRect, hdCelestialStrokePaint)
                canvas.restore()
                drawStarGlint(canvas, cx, cy, r * 2.0f, r * 0.22f, argbScaled(200, prismA, alphaScale))
                hdCelestialPaint.color = argbScaled(240, 0xFFFFFF, alphaScale)
                canvas.drawCircle(cx, cy, r * 0.76f, hdCelestialPaint)
            }
        }
    }

    private fun drawBiomeSkyClouds(
        canvas: Canvas,
        w: Float,
        groundY: Float,
        biomeIndex: Int,
        alphaScale: Float,
    ) {
        val cloudRgb = when (biomeIndex) {
            0 -> 0xFFFFFF    // Sunny Meadow: crisp white clouds
            1 -> 0xFFD2A6    // Autumn: warm peach clouds
            2 -> 0x4A181D    // Magma: dark volcanic ash plumes
            3 -> 0x9B6BFF    // Astral Void: violet nebula wisps
            4 -> 0x52FFBE    // Aurora: emerald-cyan aurora mist
            5 -> 0xFFE6EE    // Sakura: blush spring clouds
            6 -> 0x6EF5E8    // Atlantis: aqua current ribbons
            7 -> 0xFFE29E    // Pharaoh Sands: golden sand-haze streaks
            8 -> 0xB8FFCC    // Rainforest: humid emerald mist
            9 -> 0xE6F8FF    // Glacier: crisp icy cirrus
            10 -> 0x00F5FF   // Cyberpunk: neon cyan smog
            11 -> 0x5CFFD6   // Mushroom Cavern: glowing teal mist
            12 -> 0xE8D2B5   // Steampunk: warm sepia steam puffs
            13 -> 0xFFD6EA   // Candy Kingdom: pink cotton-candy clouds
            14 -> 0xA8C4B8   // Haunted Manor: pale midnight fog
            15 -> 0x9EBD42   // Toxic Wasteland: olive toxic smog
            16 -> 0x9EC8FF   // Geode Cavern: crystalline mist
            17 -> 0xE89B76   // Mars Colony: dusty rust haze
            18 -> 0x3C4B61   // Stormy Thunder: dark slate thunderclouds
            19 -> 0xFF2E93   // Synthwave: magenta horizon wisps
            20 -> 0xFFFFFF   // Sky Citadel: bright sunlit clouds
            21 -> 0xDDFCE0   // Bamboo Mist: soft jade mountain mist
            22 -> 0xFF7B24   // Solar Corona: fiery plasma wisps
            23 -> 0x38FF85   // Quantum Matrix: subtle green scan-mist
            24 -> 0xFFB86B   // Event Horizon: faint golden dust wisps
            else -> 0xB5E8FF // Prismatic Infinity: celestial prism mist
        }
        val baseAlpha = when (biomeIndex) {
            0, 5, 13, 20 -> 58
            2, 18 -> 48
            3, 4, 10, 11, 16, 19, 23, 24, 25 -> 24
            else -> 36
        }
        hdCloudPaint.color = argbScaled(baseAlpha, cloudRgb, alphaScale)
        val wispy = biomeIndex in setOf(3, 4, 6, 7, 9, 10, 17, 19, 21, 22, 23, 24, 25)
        for (ci in 0 until 3) {
            val cW = w * (if (wispy) 0.30f else 0.23f + (ci % 2) * 0.07f)
            val cH = cW * (if (wispy) 0.11f else 0.23f)
            val cSpeed = 13f + ci * 4.5f
            val cx = w + cW - ((ambientClockSeconds * cSpeed + ci * w * 0.48f) % (w + cW * 2f))
            val cy = groundY * (0.14f + ci * 0.08f)
            hdOvalRect.set(cx - cW * 0.5f, cy - cH * 0.5f, cx + cW * 0.5f, cy + cH * 0.5f)
            canvas.drawRoundRect(hdOvalRect, cH * 0.5f, cH * 0.5f, hdCloudPaint)
            if (!wispy) {
                hdOvalRect.set(cx - cW * 0.28f, cy - cH * 0.85f, cx + cW * 0.24f, cy + cH * 0.18f)
                canvas.drawRoundRect(hdOvalRect, cH * 0.5f, cH * 0.5f, hdCloudPaint)
            }
        }
    }

    companion object {
        private val PRISM_COLORS = intArrayOf(
            0xFF75C3, 0xFFE882, 0x52FFBE, 0x5CE1FF, 0xA882FF, 0xFF9152,
        )
        private const val SHAKE_DURATION = 0.22f
        private const val GROUND_SQUASH_DURATION = 0.36f
        private const val GROUND_CRACK_DURATION = 1.8f
        private const val GIANT_FLAP_PULSE_DURATION = 0.32f
        private const val HYPER_FLAP_SPARK_DURATION = 0.18f
        private const val MOON_FLAP_PULSE_DURATION = 0.44f
    }
}
