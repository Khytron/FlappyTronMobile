package com.khytron.flappytron.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khytron.flappytron.game.FlappyGameEngine
import com.khytron.flappytron.game.GameModifier
import java.util.Locale
import kotlin.math.abs

@Composable
internal fun PixelDebugIconButton(
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor = PanelBorder
    val shellColor = ArcadeCoral
    val spotColor = ArcadeGold
    RetroSquareIconButton(
        size = size,
        contentDescription = "Dev Debug",
        onClick = onClick,
        modifier = modifier,
    ) {
        val u = this.size.minDimension / 10f
        // Antennae
        drawRect(borderColor, topLeft = Offset(2.8f * u, 0.8f * u), size = Size(1.0f * u, 1.4f * u))
        drawRect(borderColor, topLeft = Offset(6.2f * u, 0.8f * u), size = Size(1.0f * u, 1.4f * u))
        // Head
        drawRect(borderColor, topLeft = Offset(3.2f * u, 2.0f * u), size = Size(3.6f * u, 1.4f * u))
        // Six legs (3 left, 3 right)
        drawRect(borderColor, topLeft = Offset(0.9f * u, 3.8f * u), size = Size(1.6f * u, 0.9f * u))
        drawRect(borderColor, topLeft = Offset(7.5f * u, 3.8f * u), size = Size(1.6f * u, 0.9f * u))
        drawRect(borderColor, topLeft = Offset(0.6f * u, 5.5f * u), size = Size(1.9f * u, 0.9f * u))
        drawRect(borderColor, topLeft = Offset(7.5f * u, 5.5f * u), size = Size(1.9f * u, 0.9f * u))
        drawRect(borderColor, topLeft = Offset(1.0f * u, 7.2f * u), size = Size(1.5f * u, 0.9f * u))
        drawRect(borderColor, topLeft = Offset(7.5f * u, 7.2f * u), size = Size(1.5f * u, 0.9f * u))
        // Shell body
        drawRect(borderColor, topLeft = Offset(2.2f * u, 3.2f * u), size = Size(5.6f * u, 5.6f * u))
        drawRect(shellColor, topLeft = Offset(2.8f * u, 3.8f * u), size = Size(4.4f * u, 4.4f * u))
        // Center seam & wing spots
        drawRect(borderColor, topLeft = Offset(4.6f * u, 3.4f * u), size = Size(0.8f * u, 5.2f * u))
        drawRect(spotColor, topLeft = Offset(3.2f * u, 4.6f * u), size = Size(1.0f * u, 1.0f * u))
        drawRect(spotColor, topLeft = Offset(5.8f * u, 4.6f * u), size = Size(1.0f * u, 1.0f * u))
        drawRect(spotColor, topLeft = Offset(3.2f * u, 6.4f * u), size = Size(1.0f * u, 1.0f * u))
        drawRect(spotColor, topLeft = Offset(5.8f * u, 6.4f * u), size = Size(1.0f * u, 1.0f * u))
    }
}

@Composable
internal fun DevDebugOverlay(
    speedMultiplier: Float,
    isSpeedLocked: Boolean,
    activeModifier: GameModifier,
    isModifierLocked: Boolean,
    currentBiomeIndex: Int,
    pixelFont: FontFamily,
    onSetSpeed: (Float) -> Unit,
    onToggleSpeedLock: () -> Unit,
    onSelectModifier: (GameModifier) -> Unit,
    onToggleModifierLock: () -> Unit,
    onJumpBiome: (Int) -> Unit,
    onResetNormal: () -> Unit,
    onResumeGame: () -> Unit,
) {
    val speedPresets = listOf(1.0f, 1.4f, 1.7f, 2.0f, 2.4f, 3.0f)
    val modifierRows = FlappyGameEngine.PLAYABLE_MODIFIERS.chunked(2)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ModalScrim)
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        RetroPixelPanel(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 18.dp)
                .widthIn(max = 410.dp)
                .fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .background(ArcadeCoral, RoundedCornerShape(4.dp))
                    .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
                    .padding(horizontal = 16.dp, vertical = 5.dp),
            ) {
                Text(
                    text = "DEV DEBUG",
                    fontFamily = pixelFont,
                    fontSize = 20.sp,
                    color = Color.White,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // 1. SPEED section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PanelInset, RoundedCornerShape(8.dp))
                        .border(2.dp, PanelBevelBottom, RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "SPEED",
                            fontFamily = pixelFont,
                            fontSize = 15.sp,
                            color = AccentAmberText,
                        )
                        DebugLockPill(
                            locked = isSpeedLocked,
                            pixelFont = pixelFont,
                            onClick = onToggleSpeedLock,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DebugStepButton(
                            label = "-0.1",
                            pixelFont = pixelFont,
                            onClick = { onSetSpeed(speedMultiplier - 0.1f) },
                            modifier = Modifier.widthIn(min = 66.dp),
                        )
                        Text(
                            text = String.format(Locale.US, "%.1fX", speedMultiplier),
                            fontFamily = pixelFont,
                            fontSize = 24.sp,
                            color = FlappyDarkText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                        )
                        DebugStepButton(
                            label = "+0.1",
                            pixelFont = pixelFont,
                            onClick = { onSetSpeed(speedMultiplier + 0.1f) },
                            modifier = Modifier.widthIn(min = 66.dp),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        speedPresets.forEach { preset ->
                            val selected = abs(speedMultiplier - preset) < 0.05f
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(if (selected) ArcadeAmber else PanelParchment)
                                    .border(
                                        1.5.dp,
                                        if (selected) PanelBorder else PanelBevelBottom,
                                        RoundedCornerShape(5.dp),
                                    )
                                    .clickable { onSetSpeed(preset) }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = String.format(Locale.US, "%.1f", preset),
                                    fontFamily = pixelFont,
                                    fontSize = 12.sp,
                                    color = if (selected) Color.White else FlappyDarkText,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                // 2. GAME MODE section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PanelInset, RoundedCornerShape(8.dp))
                        .border(2.dp, PanelBevelBottom, RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "GAME MODE",
                            fontFamily = pixelFont,
                            fontSize = 15.sp,
                            color = AccentPurpleText,
                        )
                        DebugLockPill(
                            locked = isModifierLocked,
                            pixelFont = pixelFont,
                            onClick = onToggleModifierLock,
                        )
                    }

                    val noneSelected = activeModifier == GameModifier.NONE
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (noneSelected) ArcadeCoral else PanelParchment)
                            .border(
                                2.dp,
                                if (noneSelected) PanelBorder else PanelBevelBottom,
                                RoundedCornerShape(6.dp),
                            )
                            .clickable { onSelectModifier(GameModifier.NONE) }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "OFF (NO MODE)",
                            fontFamily = pixelFont,
                            fontSize = 13.sp,
                            color = if (noneSelected) Color.White else FlappyDarkText,
                        )
                    }

                    val helperText = when {
                        isModifierLocked && noneSelected -> "Modes OFF & locked (no random triggers)"
                        isModifierLocked -> "Active mode locked until changed"
                        else -> "Unlocked: random modes resume on milestones"
                    }
                    Text(
                        text = helperText,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        color = FlappyDarkText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    modifierRows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            rowItems.forEach { mod ->
                                val selected = activeModifier == mod
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selected) ArcadePurple else PanelParchment)
                                        .border(
                                            1.5.dp,
                                            if (selected) PanelBorder else PanelBevelBottom,
                                            RoundedCornerShape(6.dp),
                                        )
                                        .clickable { onSelectModifier(mod) }
                                        .padding(horizontal = 6.dp, vertical = 7.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = mod.displayName,
                                        fontFamily = pixelFont,
                                        fontSize = 12.sp,
                                        color = if (selected) Color.White else FlappyDarkText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                // 3. BIOME JUMP section
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PanelInset, RoundedCornerShape(8.dp))
                        .border(2.dp, PanelBevelBottom, RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DebugStepButton(
                        label = "-1",
                        pixelFont = pixelFont,
                        onClick = { onJumpBiome(-1) },
                        modifier = Modifier.widthIn(min = 56.dp),
                    )
                    Text(
                        text = "BIOME ${currentBiomeIndex + 1} / ${FlappyGameEngine.BIOME_COUNT}",
                        fontFamily = pixelFont,
                        fontSize = 15.sp,
                        color = FlappyDarkText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                    DebugStepButton(
                        label = "+1",
                        pixelFont = pixelFont,
                        onClick = { onJumpBiome(1) },
                        modifier = Modifier.widthIn(min = 56.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                RetroAccentButton(
                    label = "RESET",
                    pixelFont = pixelFont,
                    backgroundColor = PanelBevelBottom,
                    textColor = FlappyDarkText,
                    onClick = onResetNormal,
                    modifier = Modifier.weight(0.38f),
                )
                RetroAccentButton(
                    label = "RESUME",
                    pixelFont = pixelFont,
                    backgroundColor = ArcadeGreen,
                    textColor = Color.White,
                    onClick = onResumeGame,
                    modifier = Modifier.weight(0.62f),
                )
            }
        }
    }
}

@Composable
private fun DebugLockPill(
    locked: Boolean,
    pixelFont: FontFamily,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(5.dp))
            .background(if (locked) ArcadeGreen else MutedBadgeBg)
            .border(1.5.dp, PanelBorder, RoundedCornerShape(5.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (locked) "LOCK: ON" else "LOCK: OFF",
            fontFamily = pixelFont,
            fontSize = 11.sp,
            color = Color.White,
        )
    }
}

@Composable
private fun DebugStepButton(
    label: String,
    pixelFont: FontFamily,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(PanelParchment)
            .border(2.dp, PanelBorder, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontFamily = pixelFont,
            fontSize = 15.sp,
            color = FlappyDarkText,
            textAlign = TextAlign.Center,
        )
    }
}
