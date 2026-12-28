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

    for (y in 0 until rows) {
        val row = EGG_PATTERN[y]
        for (x in 0 until cols) {
            val ch = row[x]
            if (ch == '.') continue
            val isTopHalf = y < 7
            val yShift = if (splitOffsetPx > 0f) {
                if (isTopHalf) -splitOffsetPx else splitOffsetPx * 0.7f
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
                topLeft = Offset(ox + x * px, oy + y * px + yShift),
                size = Size(px + 0.6f, px + 0.6f),
            )
        }
    }

    // Progressive glowing fracture cracks matching crackStage 1..3
    if (crackStage >= 1 && splitOffsetPx <= 0f) {
        val cCol = if (crackStage >= 3) glowColor else outline
        // Stage 1: upper-center zig-zag crack
        drawRect(cCol, Offset(ox + 6f * px, oy + 2f * px), Size(px * 1.1f, px * 1.1f))
        drawRect(cCol, Offset(ox + 7f * px, oy + 3f * px), Size(px * 1.1f, px * 1.1f))
        drawRect(cCol, Offset(ox + 6f * px, oy + 4f * px), Size(px * 1.1f, px * 1.1f))
    }
    if (crackStage >= 2 && splitOffsetPx <= 0f) {
        val cCol = glowColor
        // Stage 2: deep branching cracks with leaking inner light!
        drawRect(cCol, Offset(ox + 5f * px, oy + 5f * px), Size(px * 1.1f, px * 1.1f))
        drawRect(cCol, Offset(ox + 6f * px, oy + 6f * px), Size(px * 1.1f, px * 1.1f))
        drawRect(cCol, Offset(ox + 4f * px, oy + 6f * px), Size(px * 1.1f, px * 1.1f))
        drawRect(cCol, Offset(ox + 7f * px, oy + 5f * px), Size(px * 1.1f, px * 1.1f))
        drawRect(cCol, Offset(ox + 8f * px, oy + 6f * px), Size(px * 1.1f, px * 1.1f))
        drawRect(Color.White.copy(alpha = 0.85f), Offset(ox + 6f * px, oy + 4.5f * px), Size(px * 0.9f, px * 0.9f))
    }
    if (crackStage >= 3 && splitOffsetPx <= 0f) {
        // Stage 3: blazing egg-wide seam ready to burst!
        for (x in 1..11) {
            val yy = if (x % 2 == 0) 6.3f else 7.1f
            drawRect(Color.White, Offset(ox + x * px, oy + yy * px), Size(px * 1.05f, px * 1.05f))
        }
        drawRect(glowColor, Offset(ox + 5f * px, oy + 8f * px), Size(px * 1.2f, px * 1.2f))
        drawRect(glowColor, Offset(ox + 7f * px, oy + 9f * px), Size(px * 1.2f, px * 1.2f))
        drawRect(glowColor, Offset(ox + 8f * px, oy + 10f * px), Size(px * 1.1f, px * 1.1f))
    }
}

/**
 * Interactive Clash-of-Clans-style Egg Hatching animation!
 * 4 taps escalate cracks, wobble, glowing leaks, and shell chips before bursting into a
 * bright spotlight reveal of the newly unlocked bird skin flapping live.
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

    val dropScale = remember(skin.id) { Animatable(0.15f) }
    val wobbleDeg = remember(skin.id) { Animatable(0f) }
    val squashX = remember(skin.id) { Animatable(1f) }
    val squashY = remember(skin.id) { Animatable(1f) }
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
            scope.launch {
                val strength = 10f + nextTap * 5f
                squashX.snapTo(1.22f)
                squashY.snapTo(0.80f)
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
                // Quick intense jitter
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
        // Rotating dramatic spotlight sunbeams behind the egg/bird!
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
