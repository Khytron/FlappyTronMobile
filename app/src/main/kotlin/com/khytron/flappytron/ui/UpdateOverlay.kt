package com.khytron.flappytron.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khytron.flappytron.data.AppUpdateInfo
import java.io.File
import java.util.Locale
import kotlin.math.roundToInt

internal sealed interface UpdateDialogPhase {
    data object Available : UpdateDialogPhase
    data class Downloading(
        val progress: Float,
        val downloadedBytes: Long,
        val totalBytes: Long,
    ) : UpdateDialogPhase

    data class NeedsPermission(val apkFile: File) : UpdateDialogPhase
    data class ReadyToInstall(val apkFile: File) : UpdateDialogPhase
    data class Error(val message: String) : UpdateDialogPhase
}

private fun formatMegabytes(bytes: Long): String {
    if (bytes <= 0L) return ""
    val mb = bytes.toFloat() / (1024f * 1024f)
    return String.format(Locale.US, "%.1f MB", mb)
}

@Composable
internal fun UpdateAvailableOverlay(
    currentVersion: String,
    updateInfo: AppUpdateInfo,
    dialogPhase: UpdateDialogPhase,
    pixelFont: FontFamily,
    onUpdateNow: () -> Unit,
    onOpenSettings: () -> Unit,
    onInstallDownloaded: (File) -> Unit,
    onOpenBrowser: () -> Unit,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA162E32))
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        RetroPixelPanel(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 380.dp)
                .fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .background(ArcadeGold, RoundedCornerShape(4.dp))
                    .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
                    .padding(horizontal = 14.dp, vertical = 5.dp),
            ) {
                Text(
                    text = "UPDATE AVAILABLE!",
                    fontFamily = pixelFont,
                    fontSize = 20.sp,
                    color = OnBrightBadgeText,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            val sizeText = formatMegabytes(updateInfo.apkSizeBytes)
            val versionBadge = if (sizeText.isNotEmpty()) {
                "v$currentVersion  ->  v${updateInfo.latestVersion}  ($sizeText)"
            } else {
                "v$currentVersion  ->  v${updateInfo.latestVersion}"
            }
            Text(
                text = versionBadge,
                fontFamily = pixelFont,
                fontSize = 16.sp,
                color = AccentGreenText,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Scrollable What's New box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 72.dp, max = 180.dp)
                    .background(PanelInset, RoundedCornerShape(6.dp))
                    .border(2.dp, PanelBevelBottom, RoundedCornerShape(6.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = updateInfo.releaseNotes,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = FlappyDarkText,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (dialogPhase) {
                UpdateDialogPhase.Available -> {
                    Text(
                        text = "Updates right over your app — keeps all PBs, unlocks & flashcards.",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = FlappyDarkText,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        RetroAccentButton(
                            label = "LATER",
                            pixelFont = pixelFont,
                            backgroundColor = PanelBevelBottom,
                            textColor = FlappyDarkText,
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                        )
                        RetroAccentButton(
                            label = "UPDATE NOW",
                            pixelFont = pixelFont,
                            backgroundColor = ArcadeGreen,
                            onClick = onUpdateNow,
                            modifier = Modifier.weight(1.35f),
                        )
                    }
                }

                is UpdateDialogPhase.Downloading -> {
                    val pct = (dialogPhase.progress * 100f).roundToInt().coerceIn(0, 100)
                    val dlText = formatMegabytes(dialogPhase.downloadedBytes)
                    val totText = formatMegabytes(dialogPhase.totalBytes)
                    val statusLabel = if (totText.isNotEmpty()) {
                        "DOWNLOADING $pct%  ($dlText / $totText)"
                    } else {
                        "DOWNLOADING $pct%..."
                    }
                    Text(
                        text = statusLabel,
                        fontFamily = pixelFont,
                        fontSize = 14.sp,
                        color = FlappyDarkText,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(PanelInset)
                            .border(2.5.dp, PanelBorder, RoundedCornerShape(4.dp)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(dialogPhase.progress.coerceIn(0.02f, 1f))
                                .background(ArcadeGreen),
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Please keep FlappyTron open...",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = FlappyDarkText,
                    )
                }

                is UpdateDialogPhase.NeedsPermission -> {
                    Text(
                        text = "Allow \"Install unknown apps\" once for FlappyTron, then come right back to finish updating!",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = ArcadeCoral,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        RetroAccentButton(
                            label = "LATER",
                            pixelFont = pixelFont,
                            backgroundColor = PanelBevelBottom,
                            textColor = FlappyDarkText,
                            onClick = onDismiss,
                            modifier = Modifier.weight(0.85f),
                        )
                        RetroAccentButton(
                            label = "ALLOW",
                            pixelFont = pixelFont,
                            backgroundColor = ArcadeAmber,
                            onClick = onOpenSettings,
                            modifier = Modifier.weight(1.35f),
                        )
                    }
                }

                is UpdateDialogPhase.ReadyToInstall -> {
                    Text(
                        text = "Download complete! Tap Install to update and reopen.",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = AccentGreenText,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        RetroAccentButton(
                            label = "LATER",
                            pixelFont = pixelFont,
                            backgroundColor = PanelBevelBottom,
                            textColor = FlappyDarkText,
                            onClick = onDismiss,
                            modifier = Modifier.weight(0.85f),
                        )
                        RetroAccentButton(
                            label = "INSTALL",
                            pixelFont = pixelFont,
                            backgroundColor = ArcadeGreen,
                            onClick = { onInstallDownloaded(dialogPhase.apkFile) },
                            modifier = Modifier.weight(1.35f),
                        )
                    }
                }

                is UpdateDialogPhase.Error -> {
                    Text(
                        text = dialogPhase.message,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = ArcadeCoral,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        RetroAccentButton(
                            label = "CLOSE",
                            pixelFont = pixelFont,
                            backgroundColor = PanelBevelBottom,
                            textColor = FlappyDarkText,
                            onClick = onDismiss,
                            modifier = Modifier.weight(0.9f),
                        )
                        RetroAccentButton(
                            label = "BROWSER",
                            pixelFont = pixelFont,
                            backgroundColor = ArcadeAmber,
                            onClick = onOpenBrowser,
                            modifier = Modifier.weight(1.1f),
                        )
                        RetroAccentButton(
                            label = "RETRY",
                            pixelFont = pixelFont,
                            backgroundColor = ArcadeGreen,
                            onClick = onUpdateNow,
                            modifier = Modifier.weight(1.0f),
                        )
                    }
                }
            }
        }
    }
}
