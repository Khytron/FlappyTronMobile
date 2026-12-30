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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun PixelSettingsIconButton(
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gearColor = FlappyDarkText
    val holeColor = ButtonWhiteBottom
    RetroSquareIconButton(
        size = size,
        contentDescription = "Settings",
        onClick = onClick,
        modifier = modifier,
    ) {
        val u = this.size.minDimension / 10f
        // Crisp pixel-art gear icon (outer teeth + main ring + center hole)
        drawRect(gearColor, topLeft = Offset(4.0f * u, 0.8f * u), size = Size(2.0f * u, 1.4f * u))
        drawRect(gearColor, topLeft = Offset(4.0f * u, 7.8f * u), size = Size(2.0f * u, 1.4f * u))
        drawRect(gearColor, topLeft = Offset(0.8f * u, 4.0f * u), size = Size(1.4f * u, 2.0f * u))
        drawRect(gearColor, topLeft = Offset(7.8f * u, 4.0f * u), size = Size(1.4f * u, 2.0f * u))

        drawRect(gearColor, topLeft = Offset(1.8f * u, 1.8f * u), size = Size(1.5f * u, 1.5f * u))
        drawRect(gearColor, topLeft = Offset(6.7f * u, 1.8f * u), size = Size(1.5f * u, 1.5f * u))
        drawRect(gearColor, topLeft = Offset(1.8f * u, 6.7f * u), size = Size(1.5f * u, 1.5f * u))
        drawRect(gearColor, topLeft = Offset(6.7f * u, 6.7f * u), size = Size(1.5f * u, 1.5f * u))

        drawRect(gearColor, topLeft = Offset(2.2f * u, 2.2f * u), size = Size(5.6f * u, 5.6f * u))
        drawRect(holeColor, topLeft = Offset(3.8f * u, 3.8f * u), size = Size(2.4f * u, 2.4f * u))
    }
}

@Composable
internal fun SettingsOverlay(
    uiTheme: AppUiTheme,
    graphicsQuality: GraphicsQuality,
    mirrorModeEnabled: Boolean,
    pixelFont: FontFamily,
    onSelectTheme: (AppUiTheme) -> Unit,
    onSelectGraphicsQuality: (GraphicsQuality) -> Unit,
    onToggleMirrorMode: () -> Unit,
    onClose: () -> Unit,
) {
    val accentCyan = Color(0xFF0EA5B7)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ModalScrim)
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        RetroPixelPanel(
            modifier = Modifier
                .padding(horizontal = 22.dp)
                .widthIn(max = 390.dp)
                .fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .background(ArcadePurple, RoundedCornerShape(4.dp))
                    .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
                    .padding(horizontal = 16.dp, vertical = 5.dp),
            ) {
                Text(
                    text = "SETTINGS",
                    fontFamily = pixelFont,
                    fontSize = 22.sp,
                    color = Color.White,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Section 1: UI Theme selector (instant live preview!)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PanelInset, RoundedCornerShape(8.dp))
                    .border(2.dp, PanelBevelBottom, RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "UI THEME",
                    fontFamily = pixelFont,
                    fontSize = 16.sp,
                    color = AccentAmberText,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AppUiTheme.entries.forEach { theme ->
                        val selected = theme == uiTheme
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (selected) ArcadeGreen else PanelParchment)
                                .border(2.dp, if (selected) PanelBorder else PanelBevelBottom, RoundedCornerShape(6.dp))
                                .clickable { onSelectTheme(theme) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = theme.label,
                                fontFamily = pixelFont,
                                fontSize = 14.sp,
                                color = if (selected) Color.White else FlappyDarkText,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Section 2: Graphics Quality selector (Low / Medium / High — live preview!)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PanelInset, RoundedCornerShape(8.dp))
                    .border(2.dp, PanelBevelBottom, RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "GRAPHICS",
                    fontFamily = pixelFont,
                    fontSize = 16.sp,
                    color = AccentGreenText,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GraphicsQuality.entries.forEach { quality ->
                        val selected = quality == graphicsQuality
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (selected) ArcadeGreen else PanelParchment)
                                .border(2.dp, if (selected) PanelBorder else PanelBevelBottom, RoundedCornerShape(6.dp))
                                .clickable { onSelectGraphicsQuality(quality) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = quality.label,
                                fontFamily = pixelFont,
                                fontSize = 14.sp,
                                color = if (selected) Color.White else FlappyDarkText,
                            )
                        }
                    }
                }
                Text(
                    text = graphicsQuality.description,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    color = FlappyDarkText,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Section 3: Mirror Mode toggle (instant live preview of bird facing left!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PanelInset, RoundedCornerShape(8.dp))
                    .border(2.dp, PanelBevelBottom, RoundedCornerShape(8.dp))
                    .clickable(onClick = onToggleMirrorMode)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MIRROR MODE",
                        fontFamily = pixelFont,
                        fontSize = 16.sp,
                        color = accentCyan,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Flips gameplay left-to-right (pipes flow L -> R)",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = FlappyDarkText,
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (mirrorModeEnabled) accentCyan else MutedBadgeBg)
                        .border(2.dp, PanelBorder, RoundedCornerShape(6.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (mirrorModeEnabled) "ON" else "OFF",
                        fontFamily = pixelFont,
                        fontSize = 15.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            RetroAccentButton(
                label = "CLOSE",
                pixelFont = pixelFont,
                backgroundColor = ArcadeGreen,
                onClick = onClose,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
