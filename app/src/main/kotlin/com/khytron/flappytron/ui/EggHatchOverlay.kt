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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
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

// Jagged lightning-bolt crack polylines in 13x14 egg-grid coordinates
private val CRACK_STAGE_1_MAIN = listOf(
    8.7f to 2.0f, 7.6f to 3.2f, 8.1f to 4.1f, 6.8f to 5.1f, 7.2f to 5.8f,
)
private val CRACK_STAGE_1_BRANCH = listOf(
    7.6f to 3.2f, 6.3f to 3.5f, 5.7f to 4.1f,
)
private val CRACK_STAGE_2_CENTER = listOf(
    7.2f to 5.8f, 5.6f to 6.9f, 6.5f to 8.0f, 5.5f to 9.3f,
)
private val CRACK_STAGE_2_LEFT = listOf(
    5.6f to 6.9f, 4.1f to 6.3f, 2.9f to 7.1f, 1.8f to 6.6f,
)
private val CRACK_STAGE_2_RIGHT = listOf(
    8.1f to 4.1f, 9.6f to 4.9f, 10.8f to 4.5f,
)
private val CRACK_STAGE_3_RIGHT_SEAM = listOf(
    7.2f to 5.8f, 8.8f to 6.4f, 10.1f to 5.8f, 11.4f to 6.6f, 12.1f to 6.3f,
)
private val CRACK_STAGE_3_LEFT_EDGE = listOf(
    1.8f to 6.6f, 0.9f to 7.2f,
)
private val CRACK_STAGE_3_LOWER_R = listOf(
    6.5f to 8.0f, 8.1f to 8.9f, 7.6f to 10.1f, 8.7f to 11.0f,
)
private val CRACK_STAGE_3_LOWER_L = listOf(
    5.5f to 9.3f, 4.1f to 9.9f, 3.3f to 10.9f,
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

private fun DrawScope.drawCrackPolyline(
    points: List<Pair<Float, Float>>,
    ox: Float,
    oy: Float,
    px: Float,
    darkColor: Color,
    coreColor: Color?,
    outerWidth: Float,
    coreWidth: Float,
    glowHaloColor: Color? = null,
) {
    if (points.size < 2) return
    val path = Path().apply {
        moveTo(ox + points[0].first * px, oy + points[0].second * px)
        for (i in 1 until points.size) {
            lineTo(ox + points[i].first * px, oy + points[i].second * px)
        }
    }
    if (glowHaloColor != null) {
        drawPath(
            path = path,
            color = glowHaloColor,
            style = Stroke(width = outerWidth * 2.1f, cap = StrokeCap.Round, join = StrokeJoin.Miter),
        )
    }
    drawPath(
        path = path,
        color = darkColor,
        style = Stroke(width = outerWidth, cap = StrokeCap.Square, join = StrokeJoin.Miter),
    )
    if (coreColor != null) {
        drawPath(
            path = path,
            color = coreColor,
            style = Stroke(width = coreWidth, cap = StrokeCap.Round, join = StrokeJoin.Miter),
        )
    }
}

private fun DrawScope.drawCrackLightShaft(
    originX: Float,
    originY: Float,
    angleDeg: Float,
    length: Float,
    spreadDeg: Float,
    color: Color,
) {
    // Tapered diamond-needle beam: flares gently from the crack then tapers to a crisp glowing tip!
    val midLen = length * 0.48f
    val aCenter = angleDeg * (PI / 180.0)
    val a1 = (angleDeg - spreadDeg * 0.5f) * (PI / 180.0)
    val a2 = (angleDeg + spreadDeg * 0.5f) * (PI / 180.0)
    val path = Path().apply {
        moveTo(originX, originY)
        lineTo(originX + (cos(a1) * midLen).toFloat(), originY + (sin(a1) * midLen).toFloat())
        lineTo(originX + (cos(aCenter) * length).toFloat(), originY + (sin(aCenter) * length).toFloat())
        lineTo(originX + (cos(a2) * midLen).toFloat(), originY + (sin(a2) * midLen).toFloat())
        close()
    }
    drawPath(path, color = color)
}

internal fun DrawScope.drawPixelEgg(
    primary: Color,
    secondary: Color,
    spot: Color,
    crackStage: Int,
    glowColor: Color,
    splitOffsetPx: Float = 0f,
) {
    val cols = 13
    val rows = 14
    val px = size.minDimension / 14f
    val ox = (size.width - cols * px) * 0.5f
    val oy = (size.height - rows * px) * 0.5f
    val outline = Color(0xFF2F241C)
    val deepCrack = Color(0xFF1A1110)

    // Piercing light shafts leaking OUT from behind/through the cracks on Stages 2..3!
    if (crackStage >= 2 && splitOffsetPx <= 0f) {
        val shaftAlpha = if (crackStage >= 3) 0.42f else 0.20f
        val shaftLen = if (crackStage >= 3) px * 10.5f else px * 6.5f
        val shafts = if (crackStage >= 3) {
            listOf(
                Triple(7.8f, 3.6f, -38f),
                Triple(10.8f, 5.9f, -8f),
                Triple(2.4f, 6.8f, 174f),
                Triple(8.0f, 9.6f, 44f),
                Triple(4.4f, 9.8f, 132f),
            )
        } else {
            listOf(
                Triple(7.8f, 3.6f, -38f),
                Triple(3.0f, 6.9f, 172f),
            )
        }
        for ((gx, gy, deg) in shafts) {
            drawCrackLightShaft(
                originX = ox + gx * px,
                originY = oy + gy * px,
                angleDeg = deg,
                length = shaftLen,
                spreadDeg = if (crackStage >= 3) 14f else 10f,
                color = glowColor.copy(alpha = shaftAlpha),
            )
            if (crackStage >= 3) {
                drawCrackLightShaft(
                    originX = ox + gx * px,
                    originY = oy + gy * px,
                    angleDeg = deg,
                    length = shaftLen * 0.72f,
                    spreadDeg = 6f,
                    color = Color.White.copy(alpha = 0.55f),
                )
            }
        }
    }

    // Draw pixel egg body (with jagged zigzag fracture split when bursting open!)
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
                if (isTopHalf) -splitOffsetPx * 0.14f else splitOffsetPx * 0.12f
            } else {
                0f
            }
            val color = when (ch) {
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
            drawRect(
                color = color,
                topLeft = Offset(ox + x * px + xShift, oy + y * px + yShift),
                size = Size(px + 0.6f, px + 0.6f),
            )
        }
    }

    // Fine jagged lightning-bolt fractures with dark carved rim + glowing inner energy core!
    if (crackStage >= 1 && splitOffsetPx <= 0f) {
        val stage1Core = when (crackStage) {
            1 -> glowColor.copy(alpha = 0.45f)
            2 -> glowColor
            else -> Color.White
        }
        val stage1Halo = if (crackStage >= 3) glowColor.copy(alpha = 0.45f) else null
        drawCrackPolyline(
            CRACK_STAGE_1_MAIN, ox, oy, px,
            darkColor = deepCrack,
            coreColor = stage1Core,
            outerWidth = px * (if (crackStage >= 3) 0.50f else 0.38f),
            coreWidth = px * (if (crackStage >= 3) 0.24f else 0.14f),
            glowHaloColor = stage1Halo,
        )
        drawCrackPolyline(
            CRACK_STAGE_1_BRANCH, ox, oy, px,
            darkColor = deepCrack,
            coreColor = if (crackStage >= 2) stage1Core else null,
            outerWidth = px * 0.30f,
            coreWidth = px * 0.12f,
        )
    }

    if (crackStage >= 2 && splitOffsetPx <= 0f) {
        val core2 = if (crackStage >= 3) Color.White else glowColor
        val halo2 = glowColor.copy(alpha = if (crackStage >= 3) 0.48f else 0.24f)
        drawCrackPolyline(
            CRACK_STAGE_2_CENTER, ox, oy, px,
            darkColor = deepCrack,
            coreColor = core2,
            outerWidth = px * (if (crackStage >= 3) 0.52f else 0.42f),
            coreWidth = px * (if (crackStage >= 3) 0.26f else 0.18f),
            glowHaloColor = halo2,
        )
        drawCrackPolyline(
            CRACK_STAGE_2_LEFT, ox, oy, px,
            darkColor = deepCrack,
            coreColor = core2,
            outerWidth = px * 0.40f,
            coreWidth = px * (if (crackStage >= 3) 0.22f else 0.15f),
            glowHaloColor = halo2,
        )
        drawCrackPolyline(
            CRACK_STAGE_2_RIGHT, ox, oy, px,
            darkColor = deepCrack,
            coreColor = glowColor,
            outerWidth = px * 0.34f,
            coreWidth = px * 0.14f,
        )
    }

    if (crackStage >= 3 && splitOffsetPx <= 0f) {
        val halo3 = glowColor.copy(alpha = 0.55f)
        drawCrackPolyline(
            CRACK_STAGE_3_RIGHT_SEAM, ox, oy, px,
            darkColor = deepCrack,
            coreColor = Color.White,
            outerWidth = px * 0.52f,
            coreWidth = px * 0.26f,
            glowHaloColor = halo3,
        )
        drawCrackPolyline(
            CRACK_STAGE_3_LEFT_EDGE, ox, oy, px,
            darkColor = deepCrack,
            coreColor = Color.White,
            outerWidth = px * 0.44f,
            coreWidth = px * 0.22f,
            glowHaloColor = halo3,
        )
        drawCrackPolyline(
            CRACK_STAGE_3_LOWER_R, ox, oy, px,
            darkColor = deepCrack,
            coreColor = glowColor,
            outerWidth = px * 0.38f,
            coreWidth = px * 0.18f,
            glowHaloColor = glowColor.copy(alpha = 0.35f),
        )
        drawCrackPolyline(
            CRACK_STAGE_3_LOWER_L, ox, oy, px,
            darkColor = deepCrack,
            coreColor = glowColor,
            outerWidth = px * 0.34f,
            coreWidth = px * 0.16f,
        )
        // Bright molten core hotspot at the central fissure junction!
        drawCircle(
            color = glowColor.copy(alpha = 0.50f),
            radius = px * 1.45f,
            center = Offset(ox + 6.4f * px, oy + 6.2f * px),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.90f),
            radius = px * 0.55f,
            center = Offset(ox + 6.4f * px, oy + 6.2f * px),
        )
    }
}

/**
 * Interactive Clash-of-Clans-style Egg Hatching animation!
 * 4 taps escalate jagged lightning cracks, glowing light shafts, wobble, and flying shell chips
 * before bursting into a bright spotlight reveal of the newly unlocked bird skin flapping live.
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
    var wingFrame by remember(skin.id) { mutableIntStateOf(0) }
    var chipSeed by remember(skin.id) { mutableIntStateOf(0) }

    val dropScale = remember(skin.id) { Animatable(0.15f) }
    val wobbleDeg = remember(skin.id) { Animatable(0f) }
    val squashX = remember(skin.id) { Animatable(1f) }
    val squashY = remember(skin.id) { Animatable(1f) }
    val chipProgress = remember(skin.id) { Animatable(1f) }
    val flashAlpha = remember(skin.id) { Animatable(0f) }
    val burstProgress = remember(skin.id) { Animatable(0f) }
    val revealScale = remember(skin.id) { Animatable(0.2f) }

    val inf = rememberInfiniteTransition(label = "eggRays")
    val rayAngle by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing)),
        label = "raySpin",
    )
    val idlePulse by inf.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "idlePulse",
    )

    // Drop-in spring on every new egg
    LaunchedEffect(skin.id) {
        dropScale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 360f))
    }

    // Flap revealed bird continuously
    LaunchedEffect(hatched, skin.id) {
        if (hatched) {
            while (true) {
                delay(125L)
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
                1 -> 0.92f
                2 -> 1.05f
                else -> 1.18f
            }
            onCrackSound(pitch)
            chipSeed = nextTap
            scope.launch {
                val strength = 10f + nextTap * 5f
                squashX.snapTo(1.22f)
                squashY.snapTo(0.80f)
                chipProgress.snapTo(0f)
                launch { chipProgress.animateTo(1f, tween(360)) }
                launch { squashX.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = 600f)) }
                launch { squashY.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = 600f)) }
                wobbleDeg.animateTo(strength, tween(45))
                wobbleDeg.animateTo(-strength, tween(65))
                wobbleDeg.animateTo(strength * 0.55f, tween(55))
                wobbleDeg.animateTo(0f, tween(65))
            }
        } else {
            // Final explosive CoC-style hatch!
            bursting = true
            onCrackSound(1.30f)
            scope.launch {
                repeat(4) { i ->
                    val s = if (i % 2 == 0) 16f else -16f
                    wobbleDeg.animateTo(s, tween(38))
                }
                wobbleDeg.snapTo(0f)
                flashAlpha.snapTo(0.95f)
                hatched = true
                bursting = false
                onHatchSound()
                launch { flashAlpha.animateTo(0f, tween(550)) }
                launch { burstProgress.animateTo(1f, tween(650)) }
                launch { revealScale.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 280f)) }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE60B0E1D))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                if (!hatched) handleEggTap()
            }
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        // Rotating dramatic spotlight sunbeams + flying shell chips + hatch starbursts!
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, size.height * 0.46f)
            val rayLen = size.maxDimension * 0.9f
            val rayCount = if (hatched || tapCount >= 3) 12 else 8
            val rayAlpha = when {
                hatched -> 0.24f
                tapCount >= 3 -> 0.20f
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

            // Flying pixel eggshell chips bursting off each crack tap!
            val cp = chipProgress.value
            if (!hatched && cp in 0.005f..0.98f) {
                val cAlpha = (1f - cp).coerceIn(0f, 1f)
                val chipCount = 8
                for (k in 0 until chipCount) {
                    val ang = k * (2.0 * PI / chipCount) + chipSeed * 0.45
                    val dist = 72f + cp * (145f + (k % 3) * 32f)
                    val cx = center.x + (cos(ang) * dist).toFloat()
                    val cy = center.y + (sin(ang) * dist).toFloat() + cp * cp * 115f
                    val sz = (14f * (1f - cp * 0.35f))
                    val c = if (k % 2 == 0) eggPrimary else eggSpot
                    drawRect(
                        color = Color(0xFF2F241C).copy(alpha = cAlpha),
                        topLeft = Offset(cx - sz * 0.5f - 2f, cy - sz * 0.5f - 2f),
                        size = Size(sz + 4f, sz + 4f),
                    )
                    drawRect(
                        color = c.copy(alpha = cAlpha),
                        topLeft = Offset(cx - sz * 0.5f, cy - sz * 0.5f),
                        size = Size(sz, sz),
                    )
                }
            }

            // Radial starburst pixels on hatch!
            val bp = burstProgress.value
            if (bp in 0.01f..0.99f) {
                val pAlpha = (1f - bp).coerceIn(0f, 1f)
                val count = 20
                for (i in 0 until count) {
                    val ang = i * (2.0 * PI / count) + 0.15
                    val dist = 60f + bp * (260f + (i % 3) * 90f)
                    val px = center.x + (cos(ang) * dist).toFloat()
                    val py = center.y + (sin(ang) * dist).toFloat()
                    val sz = (22f * (1f - bp * 0.45f))
                    val c = when (i % 3) {
                        0 -> Color.White
                        1 -> accent
                        else -> glow
                    }
                    drawRect(
                        color = c.copy(alpha = pAlpha),
                        topLeft = Offset(px - sz * 0.5f, py - sz * 0.5f),
                        size = Size(sz, sz),
                    )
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
            Box(
                modifier = Modifier
                    .background(accent, RoundedCornerShape(6.dp))
                    .border(3.dp, PanelBorder, RoundedCornerShape(6.dp))
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            ) {
                Text(
                    text = "PB ${skin.requiredPb} MILESTONE  -  ${skin.rarity.label}",
                    fontFamily = pixelFont,
                    fontSize = 16.sp,
                    color = Color(0xFF14121D),
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Central Egg OR Revealed Flapping Bird!
            Box(
                modifier = Modifier.size(220.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (!hatched) {
                    Canvas(
                        modifier = Modifier
                            .size(185.dp)
                            .graphicsLayer {
                                val s = dropScale.value * idlePulse
                                scaleX = s * squashX.value
                                scaleY = s * squashY.value
                                rotationZ = wobbleDeg.value
                            },
                    ) {
                        drawPixelEgg(
                            primary = eggPrimary,
                            secondary = eggSecondary,
                            spot = eggSpot,
                            crackStage = tapCount.coerceIn(0, 3),
                            glowColor = glow,
                        )
                    }
                } else {
                    // Flying split eggshell halves fading out + live flapping skin springing in!
                    if (burstProgress.value < 0.99f) {
                        Canvas(
                            modifier = Modifier
                                .size(175.dp)
                                .alpha((1f - burstProgress.value).coerceIn(0f, 1f)),
                        ) {
                            drawPixelEgg(
                                primary = eggPrimary,
                                secondary = eggSecondary,
                                spot = eggSpot,
                                crackStage = 3,
                                glowColor = glow,
                                splitOffsetPx = burstProgress.value * 110f,
                            )
                        }
                    }

                    // Radiant circle backdrop behind hatched bird
                    Box(
                        modifier = Modifier
                            .size(176.dp)
                            .scale(revealScale.value)
                            .background(glow.copy(alpha = 0.24f), RoundedCornerShape(88.dp))
                            .border(4.dp, accent, RoundedCornerShape(88.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            bitmap = frames[wingFrame],
                            contentDescription = skin.name,
                            contentScale = ContentScale.Fit,
                            filterQuality = FilterQuality.None,
                            modifier = Modifier.size(152.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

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
                        text = "New ${skin.rarity.label.lowercase()} skin unlocked!",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = ArcadeAmber,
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
                            onClick = onKeepCurrentAndContinue,
                            modifier = Modifier.weight(1f),
                        )
                        RetroAccentButton(
                            label = "EQUIP NOW",
                            pixelFont = pixelFont,
                            backgroundColor = ArcadeGreen,
                            onClick = onEquipAndContinue,
                            modifier = Modifier.weight(1.3f),
                        )
                    }
                }
            }
        }

        // Bright hatch flash overlay
        if (flashAlpha.value > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = flashAlpha.value)),
            )
        }
    }
}
