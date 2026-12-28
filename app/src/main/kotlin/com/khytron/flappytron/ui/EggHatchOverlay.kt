package com.khytron.flappytron.ui

import android.graphics.BitmapFactory
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khytron.flappytron.data.BirdSkinSpec
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val EGG_PATTERN = arrayOf(
    "....#####....",
    "..##PPPPP##..",
    ".#PPPPSSPPP#.",
    ".#PPPPPSSPP#.",
    "#PPSSPPPPPPP#",
    "#PPSSPPSSPPP#",
    "#PPPPPPSSPPP#",
    "#PPPPPPPPPPP#",
    "#PPPSSPPPPPP#",
    "#PPPSSPPSSPP#",
    ".#PPPPPPPPPP#",
    ".#PPPPPPPPPP#",
    "..##PPPPPP##.",
    "....######...",
)

// Logical 26x28 pixelated crack stages (2x sub-pixel grid of the 13x14 egg).
// Every stage strictly EXTENDS the previous stage so the crack grows naturally!
// Format: Triple(sx, sy, type) where 0 = dark fracture edge, 1 = rarity glow, 2 = white-hot core.
private val CRACK_STAGE_1_PIXELS: List<Triple<Int, Int, Int>> = listOf(
    Triple(16, 4, 0), Triple(15, 5, 0), Triple(14, 6, 0), Triple(14, 7, 0),
    Triple(13, 8, 0), Triple(12, 9, 0),
    Triple(15, 6, 1), Triple(13, 7, 1),
    // Small upper fork
    Triple(15, 7, 0), Triple(16, 8, 0), Triple(17, 8, 0),
    Triple(12, 8, 0), Triple(11, 9, 0),
)

private val CRACK_STAGE_2_PIXELS: List<Triple<Int, Int, Int>> = listOf(
    // Glowing widening core inside Stage 1
    Triple(14, 6, 1), Triple(13, 8, 1), Triple(12, 9, 1),
    Triple(14, 8, 0), Triple(13, 9, 1), Triple(12, 10, 1),
    // Downward stem to egg center
    Triple(11, 10, 0), Triple(11, 11, 0), Triple(12, 11, 1), Triple(13, 11, 0),
    Triple(12, 12, 1), Triple(11, 12, 0), Triple(13, 12, 0),
    Triple(12, 13, 1), Triple(11, 13, 0), Triple(13, 13, 0),
    Triple(11, 14, 1), Triple(10, 14, 0), Triple(12, 14, 0),
    Triple(10, 15, 0), Triple(11, 15, 0),
    // Branch left across mid-shell
    Triple(10, 11, 0), Triple(9, 12, 1), Triple(9, 11, 0), Triple(9, 13, 0),
    Triple(8, 13, 1), Triple(8, 12, 0), Triple(7, 13, 0),
    Triple(6, 12, 0), Triple(5, 13, 0), Triple(6, 13, 1),
    // Branch right across mid-shell
    Triple(14, 12, 1), Triple(14, 11, 0), Triple(14, 13, 0),
    Triple(15, 12, 1), Triple(16, 11, 0), Triple(16, 12, 1), Triple(16, 13, 0),
    Triple(17, 12, 0), Triple(18, 12, 0), Triple(18, 13, 0), Triple(19, 13, 0),
)

private val CRACK_STAGE_3_PIXELS: List<Triple<Int, Int, Int>> = listOf(
    // Full shell breach to left rim!
    Triple(4, 13, 1), Triple(4, 12, 0), Triple(4, 14, 0),
    Triple(3, 14, 2), Triple(3, 13, 0), Triple(3, 15, 0),
    Triple(2, 14, 2), Triple(1, 13, 1), Triple(1, 14, 0),
    // Full shell breach to right rim!
    Triple(19, 12, 1), Triple(20, 12, 1), Triple(20, 11, 0), Triple(20, 13, 0),
    Triple(21, 13, 2), Triple(21, 12, 0), Triple(21, 14, 0),
    Triple(22, 13, 2), Triple(23, 13, 1), Triple(24, 14, 2),
    // Blazing white-hot horizontal zigzag core!
    Triple(5, 13, 2), Triple(6, 13, 2), Triple(7, 13, 2), Triple(8, 13, 2), Triple(9, 12, 2),
    Triple(10, 12, 2), Triple(11, 12, 2), Triple(12, 12, 2), Triple(13, 12, 2),
    Triple(14, 12, 2), Triple(15, 12, 2), Triple(16, 12, 2), Triple(17, 12, 2), Triple(18, 12, 2),
    // Vertical lightning core glowing hot
    Triple(13, 7, 2), Triple(13, 8, 2), Triple(12, 9, 2), Triple(12, 10, 2), Triple(12, 11, 2),
    Triple(12, 13, 2), Triple(11, 14, 2),
    // Deep lower cracking branches
    Triple(12, 15, 1), Triple(11, 16, 0), Triple(12, 16, 2), Triple(13, 16, 0),
    Triple(13, 17, 1), Triple(14, 17, 0), Triple(12, 18, 0), Triple(13, 18, 1),
    Triple(13, 19, 0), Triple(14, 20, 0), Triple(14, 21, 0),
    Triple(10, 16, 0), Triple(9, 17, 1), Triple(9, 16, 0), Triple(8, 18, 0), Triple(7, 19, 0),
)

@Composable
internal fun rememberSkinFrameBitmaps(skinId: String): List<ImageBitmap> {
    val context = LocalContext.current
    return remember(context, skinId) {
        val opts = BitmapFactory.Options().apply { inScaled = false }
        val (r1, r2, r3) = BirdSkinResources.frameResIds(skinId)
        listOf(
            BitmapFactory.decodeResource(context.resources, r1, opts).asImageBitmap(),
            BitmapFactory.decodeResource(context.resources, r2, opts).asImageBitmap(),
            BitmapFactory.decodeResource(context.resources, r3, opts).asImageBitmap(),
        )
    }
}

private fun DrawScope.drawPixelSparkle(
    cx: Float,
    cy: Float,
    unit: Float,
    color: Color,
) {
    // Crisp 5-square pixel plus-twinkle!
    drawRect(color, Offset(cx - unit * 0.5f, cy - unit * 1.5f), Size(unit, unit * 3f))
    drawRect(color, Offset(cx - unit * 1.5f, cy - unit * 0.5f), Size(unit * 3f, unit))
    drawRect(Color.White.copy(alpha = color.alpha), Offset(cx - unit * 0.5f, cy - unit * 0.5f), Size(unit, unit))
}

internal fun DrawScope.drawPixelEgg(
    primary: Color,
    secondary: Color,
    spot: Color,
    crackStage: Int,
    glowColor: Color,
    splitOffsetPx: Float = 0f,
    overchargeWhite: Float = 0f,
) {
    val cols = 13
    val rows = 14
    val px = size.minDimension / 14f
    val subPx = px * 0.5f
    val ox = (size.width - cols * px) * 0.5f
    val oy = (size.height - rows * px) * 0.5f
    val outline = Color(0xFF2F241C)
    val deepCrack = Color(0xFF1A1110)

    // 1. Crisp pixel egg shell (jagged pixel zigzag split on hatch!)
    for (y in 0 until rows) {
        val row = EGG_PATTERN[y]
        for (x in 0 until cols) {
            val ch = row[x]
            if (ch == '.') continue
            val jaggedSeam = 6 + ((x * 5 + 2) % 3) - 1
            val isTopHalf = y <= jaggedSeam
            val yShift = if (splitOffsetPx > 0f) {
                if (isTopHalf) -splitOffsetPx else splitOffsetPx * 0.74f
            } else {
                0f
            }
            val xShift = if (splitOffsetPx > 0f) {
                if (isTopHalf) -splitOffsetPx * 0.16f else splitOffsetPx * 0.14f
            } else {
                0f
            }
            var color = when (ch) {
                '#' -> outline
                'S' -> spot
                else -> when {
                    x in 3..4 && y in 2..5 -> Color(
                        red = (primary.red + 0.22f).coerceAtMost(1f),
                        green = (primary.green + 0.22f).coerceAtMost(1f),
                        blue = (primary.blue + 0.22f).coerceAtMost(1f),
                    )
                    x >= 9 || y >= 11 -> secondary
                    else -> primary
                }
            }
            if (overchargeWhite > 0f && ch != '#') {
                val t = overchargeWhite.coerceIn(0f, 1f)
                color = Color(
                    red = color.red + (1f - color.red) * t,
                    green = color.green + (1f - color.green) * t,
                    blue = color.blue + (1f - color.blue) * t,
                    alpha = color.alpha,
                )
            }
            drawRect(
                color = color,
                topLeft = Offset(ox + x * px + xShift, oy + y * px + yShift),
                size = Size(px + 0.6f, px + 0.6f),
            )
        }
    }

    // 2. 100% CRISP PIXELATED progressive cracking (zero smooth vector strokes!)
    if (splitOffsetPx <= 0f && crackStage >= 1) {
        fun drawCrackList(list: List<Triple<Int, Int, Int>>, boostGlow: Boolean) {
            for ((sx, sy, kind) in list) {
                val c = when (kind) {
                    2 -> Color.White
                    1 -> if (boostGlow) Color.White else glowColor
                    else -> deepCrack
                }
                drawRect(
                    color = c,
                    topLeft = Offset(ox + sx * subPx, oy + sy * subPx),
                    size = Size(subPx + 0.6f, subPx + 0.6f),
                )
            }
        }
        drawCrackList(CRACK_STAGE_1_PIXELS, boostGlow = crackStage >= 3)
        if (crackStage >= 2) drawCrackList(CRACK_STAGE_2_PIXELS, boostGlow = false)
        if (crackStage >= 3) drawCrackList(CRACK_STAGE_3_PIXELS, boostGlow = false)
    }
}

/**
 * Interactive HIGH-DOPAMINE Clash-of-Clans-style Pixel Egg Hatching animation!
 * 4 snappy taps escalate crisp pixelated cracks, bouncy hops, screen micro-shake,
 * shell chips, Stage 3 anticipation tremble, overcharge flash, pixel shockwave ring,
 * dual-wave confetti burst, jagged split shells, and celebratory twinkling sparkles!
 */
@Composable
internal fun EggHatchOverlay(
    skin: BirdSkinSpec,
    remainingCount: Int,
    pixelFont: FontFamily,
    onCrackSound: (Float) -> Unit,
    onHatchSound: () -> Unit,
    onEquipAndContinue: () -> Unit,
    onKeepCurrentAndContinue: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val frames = rememberSkinFrameBitmaps(skin.id)
    val accent = Color(skin.rarity.accentColor)
    val glow = Color(skin.rarity.glowColor)
    val eggPrimary = Color(skin.eggShellPrimary)
    val eggSecondary = Color(skin.eggShellSecondary)
    val eggSpot = Color(skin.eggSpotColor)

    var tapCount by remember(skin.id) { mutableIntStateOf(0) }
    var hatched by remember(skin.id) { mutableStateOf(false) }
    var bursting by remember(skin.id) { mutableStateOf(false) }
    var revealButtonsReady by remember(skin.id) { mutableStateOf(false) }
    var wingFrame by remember(skin.id) { mutableIntStateOf(0) }
    var chipSeed by remember(skin.id) { mutableIntStateOf(0) }
    var animClock by remember(skin.id) { mutableFloatStateOf(0f) }

    val dropScale = remember(skin.id) { Animatable(0.15f) }
    val hopY = remember(skin.id) { Animatable(0f) }
    val wobbleDeg = remember(skin.id) { Animatable(0f) }
    val squashX = remember(skin.id) { Animatable(1f) }
    val squashY = remember(skin.id) { Animatable(1f) }
    val overcharge = remember(skin.id) { Animatable(0f) }
    val shakeStrength = remember(skin.id) { Animatable(0f) }
    val chipProgress = remember(skin.id) { Animatable(1f) }
    val flashAlpha = remember(skin.id) { Animatable(0f) }
    val flashColor = remember(skin.id) { mutableStateOf(Color.White) }
    val burstProgress = remember(skin.id) { Animatable(0f) }
    val revealScale = remember(skin.id) { Animatable(0.18f) }

    val inf = rememberInfiniteTransition(label = "eggRays")
    val rayAngle by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(7200, easing = LinearEasing)),
        label = "raySpin",
    )
    val idlePulse by inf.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
        label = "idlePulse",
    )

    // Continuous smooth animation clock for Stage 3 tremble & orbiting celebration sparkles
    LaunchedEffect(skin.id) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    animClock += ((now - lastNanos) / 1_000_000_000f).coerceAtMost(0.05f)
                }
                lastNanos = now
            }
        }
    }

    // Punchy drop-in spring on every new egg
    LaunchedEffect(skin.id) {
        dropScale.animateTo(1f, spring(dampingRatio = 0.40f, stiffness = 380f))
    }

    // Delay reveal button clicks so rapid Tap-4 cracking taps can't accidentally dismiss!
    LaunchedEffect(hatched, skin.id) {
        if (hatched) {
            revealButtonsReady = false
            delay(550L)
            revealButtonsReady = true
        }
    }

    // Flap revealed bird lively
    LaunchedEffect(hatched, skin.id) {
        if (hatched) {
            while (true) {
                delay(115L)
                wingFrame = (wingFrame + 1) % 3
            }
        }
    }

    fun handleEggTap() {
        if (hatched || bursting) return
        val nextTap = tapCount + 1
        tapCount = nextTap

        if (nextTap < 4) {
            val pitch = when (nextTap) {
                1 -> 0.94f
                2 -> 1.08f
                else -> 1.24f
            }
            onCrackSound(pitch)
            chipSeed = nextTap
            scope.launch {
                val strength = 12f + nextTap * 5.5f
                val shakeAmt = 5f + nextTap * 4.5f
                squashX.snapTo(1.28f)
                squashY.snapTo(0.74f)
                hopY.snapTo(-30f - nextTap * 10f)
                chipProgress.snapTo(0f)
                shakeStrength.snapTo(shakeAmt)
                flashColor.value = glow
                flashAlpha.snapTo(0.22f + nextTap * 0.05f)
                launch { flashAlpha.animateTo(0f, tween(170)) }
                launch { shakeStrength.animateTo(0f, tween(240)) }
                launch { chipProgress.animateTo(1f, tween(400)) }
                launch { hopY.animateTo(0f, spring(dampingRatio = 0.36f, stiffness = 460f)) }
                launch { squashX.animateTo(1f, spring(dampingRatio = 0.34f, stiffness = 580f)) }
                launch { squashY.animateTo(1f, spring(dampingRatio = 0.34f, stiffness = 580f)) }
                wobbleDeg.animateTo(strength, tween(42))
                wobbleDeg.animateTo(-strength, tween(58))
                wobbleDeg.animateTo(strength * 0.55f, tween(52))
                wobbleDeg.animateTo(0f, tween(60))
            }
        } else {
            // MASSIVE DOPAMINE OVERCHARGE -> EXPLOSION!
            bursting = true
            onCrackSound(1.36f)
            scope.launch {
                shakeStrength.snapTo(12f)
                launch { overcharge.animateTo(0.85f, tween(210)) }
                launch { squashX.animateTo(1.22f, tween(210)) }
                launch { squashY.animateTo(1.22f, tween(210)) }
                repeat(5) { i ->
                    val s = if (i % 2 == 0) 18f else -18f
                    wobbleDeg.animateTo(s, tween(36))
                }
                wobbleDeg.snapTo(0f)
                overcharge.snapTo(0f)
                squashX.snapTo(1f)
                squashY.snapTo(1f)
                flashColor.value = Color.White
                flashAlpha.snapTo(0.98f)
                shakeStrength.snapTo(24f)
                hatched = true
                bursting = false
                onHatchSound()
                launch { shakeStrength.animateTo(0f, tween(420)) }
                launch { flashAlpha.animateTo(0f, tween(520)) }
                launch { burstProgress.animateTo(1f, tween(760)) }
                launch { revealScale.animateTo(1f, spring(dampingRatio = 0.38f, stiffness = 290f)) }
            }
        }
    }

    val shakeX = if (shakeStrength.value > 0.1f) sin(animClock * 92f) * shakeStrength.value else 0f
    val shakeY = if (shakeStrength.value > 0.1f) cos(animClock * 116f) * shakeStrength.value * 0.7f else 0f
    val stage3Tremble = if (!hatched && !bursting && tapCount == 3) sin(animClock * 48f) * 6.5f else 0f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEB0B0E1D))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                if (!hatched) handleEggTap()
            }
            .graphicsLayer {
                translationX = shakeX
                translationY = shakeY
            }
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        // Rotating dramatic spotlight sunbeams + shell chips + pixel shockwave + confetti + sparkles!
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, size.height * 0.45f)
            val rayLen = size.maxDimension * 0.95f
            val rayCount = if (hatched || tapCount >= 3) 14 else 8
            val rayAlpha = when {
                hatched -> 0.25f
                tapCount >= 3 -> 0.21f
                tapCount >= 2 -> 0.14f
                else -> 0.09f
            }
            rotate(rayAngle, pivot = center) {
                for (i in 0 until rayCount) {
                    val a1 = (i * 360f / rayCount) * (PI / 180.0)
                    val a2 = a1 + (13.0 * PI / 180.0)
                    val path = Path().apply {
                        moveTo(center.x, center.y)
                        lineTo(center.x + (cos(a1) * rayLen).toFloat(), center.y + (sin(a1) * rayLen).toFloat())
                        lineTo(center.x + (cos(a2) * rayLen).toFloat(), center.y + (sin(a2) * rayLen).toFloat())
                        close()
                    }
                    drawPath(path, color = (if (i % 2 == 0) accent else glow).copy(alpha = rayAlpha))
                }
            }

            // Soft radial inner-power halo behind egg on Stages 2-3 (no hard square box!)
            if (!hatched && tapCount >= 2) {
                val gAlpha = if (tapCount >= 3) 0.42f else 0.22f
                val gRadius = if (tapCount >= 3) 205f else 155f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glow.copy(alpha = gAlpha), Color.Transparent),
                        center = center,
                        radius = gRadius,
                    ),
                    radius = gRadius,
                    center = center,
                )
            }

            // Stage 3 pulsing pixel sparkles beckoning that FINAL TAP!
            if (!hatched && tapCount >= 3) {
                for (i in 0 until 6) {
                    val ang = animClock * 2.2f + i * (2f * PI.toFloat() / 6f)
                    val dist = 148f + sin(animClock * 9f + i) * 18f
                    val px = center.x + cos(ang) * dist
                    val py = center.y + sin(ang) * dist
                    drawPixelSparkle(px, py, 9f, if (i % 2 == 0) glow else Color.White)
                }
            }

            // Flying outlined pixel eggshell chips + glow sparks on taps 1..3!
            val cp = chipProgress.value
            if (!hatched && cp in 0.005f..0.98f) {
                val cAlpha = (1f - cp).coerceIn(0f, 1f)
                val chipCount = 10 + chipSeed * 2
                for (k in 0 until chipCount) {
                    val ang = k * (2.0 * PI / chipCount) + chipSeed * 0.55
                    val dist = 68f + cp * (170f + (k % 3) * 42f)
                    val cx = center.x + (cos(ang) * dist).toFloat()
                    val cy = center.y + (sin(ang) * dist).toFloat() + cp * cp * 140f
                    val sz = (16f * (1f - cp * 0.35f))
                    val c = when (k % 3) {
                        0 -> eggPrimary
                        1 -> eggSpot
                        else -> glow
                    }
                    drawRect(
                        color = Color(0xFF2F241C).copy(alpha = cAlpha),
                        topLeft = Offset(cx - sz * 0.5f - 2.5f, cy - sz * 0.5f - 2.5f),
                        size = Size(sz + 5f, sz + 5f),
                    )
                    drawRect(
                        color = c.copy(alpha = cAlpha),
                        topLeft = Offset(cx - sz * 0.5f, cy - sz * 0.5f),
                        size = Size(sz, sz),
                    )
                }
            }

            // Hatch burst: crisp expanding PIXEL shockwave ring + dual-wave confetti starburst!
            val bp = burstProgress.value
            if (hatched && bp in 0.01f..0.99f) {
                val ringAlpha = (1f - bp).coerceIn(0f, 1f)
                val ringRad = 70f + bp * 430f
                val ringBlocks = 24
                for (i in 0 until ringBlocks) {
                    val ang = i * (2.0 * PI / ringBlocks) + bp * 0.25
                    val rx = center.x + (cos(ang) * ringRad).toFloat()
                    val ry = center.y + (sin(ang) * ringRad).toFloat()
                    val rsz = 20f * (1f - bp * 0.45f)
                    drawRect(
                        color = (if (i % 2 == 0) Color.White else glow).copy(alpha = ringAlpha),
                        topLeft = Offset(rx - rsz * 0.5f, ry - rsz * 0.5f),
                        size = Size(rsz, rsz),
                    )
                }

                // Dual-wave 28 pixel starbursts & confetti chunks!
                val count = 28
                for (i in 0 until count) {
                    val ang = i * (2.0 * PI / count) + 0.14
                    val wave = if (i % 2 == 0) 1.0f else 0.68f
                    val dist = 56f + bp * wave * (340f + (i % 4) * 75f)
                    val px = center.x + (cos(ang) * dist).toFloat()
                    val py = center.y + (sin(ang) * dist).toFloat() + bp * bp * (if (i % 2 == 0) 90f else 40f)
                    val sz = (26f * (1f - bp * 0.42f))
                    val c = when (i % 4) {
                        0 -> Color.White
                        1 -> accent
                        2 -> glow
                        else -> eggPrimary
                    }
                    drawRect(
                        color = c.copy(alpha = ringAlpha),
                        topLeft = Offset(px - sz * 0.5f, py - sz * 0.5f),
                        size = Size(sz, sz),
                    )
                }
            }

            // Continuous celebratory twinkling pixel sparkles orbiting the revealed bird!
            if (hatched) {
                for (i in 0 until 8) {
                    val ang = animClock * 1.15f + i * (2f * PI.toFloat() / 8f)
                    val rad = 165f + sin(animClock * 4.5f + i * 1.3f) * 24f
                    val sx = center.x + cos(ang) * rad
                    val sy = center.y + sin(ang) * rad * 0.85f
                    val twinkle = (0.35f + 0.65f * ((sin(animClock * 7.5f + i * 2.1f) + 1f) * 0.5f))
                    val col = (if (i % 2 == 0) glow else Color.White).copy(alpha = twinkle)
                    drawPixelSparkle(sx, sy, if (i % 2 == 0) 10f else 7f, col)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top Milestone + Rarity pill
            val badgeText = if (skin.isHardMode) {
                "HARD PB ${skin.requiredPb}  -  ${skin.rarity.label}"
            } else {
                "PB ${skin.requiredPb} MILESTONE  -  ${skin.rarity.label}"
            }
            Box(
                modifier = Modifier
                    .background(accent, RoundedCornerShape(6.dp))
                    .border(3.dp, PanelBorder, RoundedCornerShape(6.dp))
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            ) {
                Text(
                    text = badgeText,
                    fontFamily = pixelFont,
                    fontSize = 16.sp,
                    color = Color(0xFF14121D),
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Central Egg OR Revealed Flapping Bird!
            Box(
                modifier = Modifier.size(230.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (!hatched) {
                    Canvas(
                        modifier = Modifier
                            .size(192.dp)
                            .graphicsLayer {
                                val s = dropScale.value * idlePulse
                                translationY = hopY.value
                                scaleX = s * squashX.value
                                scaleY = s * squashY.value
                                rotationZ = wobbleDeg.value + stage3Tremble
                            },
                    ) {
                        drawPixelEgg(
                            primary = eggPrimary,
                            secondary = eggSecondary,
                            spot = eggSpot,
                            crackStage = tapCount.coerceIn(0, 3),
                            glowColor = glow,
                            overchargeWhite = overcharge.value,
                        )
                    }
                } else {
                    // Flying jagged-split eggshell halves fading out!
                    if (burstProgress.value < 0.99f) {
                        Canvas(
                            modifier = Modifier
                                .size(182.dp)
                                .alpha((1f - burstProgress.value).coerceIn(0f, 1f)),
                        ) {
                            drawPixelEgg(
                                primary = eggPrimary,
                                secondary = eggSecondary,
                                spot = eggSpot,
                                crackStage = 3,
                                glowColor = glow,
                                splitOffsetPx = burstProgress.value * 125f,
                            )
                        }
                    }

                    // Clean floating flapping bird reveal (no distracting border circle!)
                    val bobY = sin(animClock * 5.2f) * 8f
                    Image(
                        bitmap = frames[wingFrame],
                        contentDescription = skin.name,
                        contentScale = ContentScale.Fit,
                        filterQuality = FilterQuality.None,
                        modifier = Modifier
                            .size(176.dp)
                            .scale(revealScale.value)
                            .graphicsLayer { translationY = bobY },
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (!hatched) {
                val prompt = when (tapCount) {
                    0 -> "TAP THE EGG TO HATCH!"
                    1 -> "IT'S CRACKING... TAP AGAIN!"
                    2 -> "ALMOST OPEN... TAP AGAIN!"
                    else -> "ONE MORE TAP!!"
                }
                Text(
                    text = prompt,
                    fontFamily = pixelFont,
                    fontSize = 24.sp,
                    color = ArcadeGold,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$tapCount / 4 TAPS",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.85f),
                )
            } else {
                RetroPixelPanel(
                    modifier = Modifier
                        .widthIn(max = 350.dp)
                        .fillMaxWidth()
                        .scale(revealScale.value),
                ) {
                    Text(
                        text = skin.name,
                        fontFamily = pixelFont,
                        fontSize = 28.sp,
                        color = FlappyDarkText,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (skin.isHardMode) {
                            "Hard Mode ${skin.rarity.label.lowercase()} skin unlocked!"
                        } else {
                            "New ${skin.rarity.label.lowercase()} skin unlocked!"
                        },
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (skin.isHardMode) ArcadeCoral else ArcadeAmber,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        RetroAccentButton(
                            label = if (remainingCount > 1) "NEXT EGG" else "LATER",
                            pixelFont = pixelFont,
                            backgroundColor = PanelBevelBottom,
                            textColor = FlappyDarkText,
                            onClick = { if (revealButtonsReady) onKeepCurrentAndContinue() },
                            modifier = Modifier.weight(1f),
                        )
                        RetroAccentButton(
                            label = "EQUIP NOW",
                            pixelFont = pixelFont,
                            backgroundColor = ArcadeGreen,
                            onClick = { if (revealButtonsReady) onEquipAndContinue() },
                            modifier = Modifier.weight(1.3f),
                        )
                    }
                }
            }
        }

        // Bright tap / hatch flash overlay
        if (flashAlpha.value > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(flashColor.value.copy(alpha = flashAlpha.value)),
            )
        }
    }
}
