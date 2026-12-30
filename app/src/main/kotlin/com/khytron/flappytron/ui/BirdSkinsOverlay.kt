package com.khytron.flappytron.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khytron.flappytron.R
import com.khytron.flappytron.data.BirdSkinCatalog
import com.khytron.flappytron.data.BirdSkinSpec

@Composable
internal fun BirdSkinsOverlay(
    normalPb: Int,
    hardPb: Int,
    initialHardTab: Boolean,
    selectedSkinId: String,
    hatchedSkinIds: Set<String>,
    devUnlockAll: Boolean = false,
    pixelFont: FontFamily,
    onSelectSkin: (BirdSkinSpec) -> Unit,
    onHatchEgg: (BirdSkinSpec) -> Unit,
    onClose: () -> Unit,
) {
    var showHardTab by remember { mutableStateOf(initialHardTab) }
    val activeSkins = if (showHardTab) BirdSkinCatalog.hardSkins else BirdSkinCatalog.normalSkins
    val activePb = if (showHardTab) hardPb else normalPb
    val totalSkins = BirdSkinCatalog.allSkins.size
    val totalUnlocked = if (devUnlockAll) totalSkins else BirdSkinCatalog.unlockedSkinsForPbs(normalPb, hardPb).size

    val normalPending = if (devUnlockAll) {
        0
    } else {
        BirdSkinCatalog.normalSkins.count {
            it.requiredPb > 0 && normalPb >= it.requiredPb && it.id !in hatchedSkinIds
        }
    }
    val hardPending = if (devUnlockAll) {
        0
    } else {
        BirdSkinCatalog.hardSkins.count {
            it.requiredPb > 0 && hardPb >= it.requiredPb && it.id !in hatchedSkinIds
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xA6162E32))
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        RetroPixelPanel(
            modifier = Modifier
                .padding(horizontal = 18.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .background(if (showHardTab) ArcadeCoral else ArcadePurple, RoundedCornerShape(4.dp))
                    .border(2.dp, PanelBorder, RoundedCornerShape(4.dp))
                    .padding(horizontal = 14.dp, vertical = 5.dp),
            ) {
                Text(
                    text = "BIRD SKINS  ($totalUnlocked/$totalSkins)",
                    fontFamily = pixelFont,
                    fontSize = 20.sp,
                    color = Color.White,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // NORMAL / HARD tab switcher matching Leaderboard design
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                WardrobeTabButton(
                    label = "NORMAL",
                    selected = !showHardTab,
                    selectedColor = ArcadeGreen,
                    pendingEggs = normalPending,
                    pixelFont = pixelFont,
                    onClick = { showHardTab = false },
                    modifier = Modifier.weight(1f),
                )
                WardrobeTabButton(
                    label = "HARD",
                    selected = showHardTab,
                    selectedColor = ArcadeCoral,
                    pendingEggs = hardPending,
                    pixelFont = pixelFont,
                    onClick = { showHardTab = true },
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (showHardTab) {
                    "Hard PB: $hardPb  -  Unlock eggs at Hard 20 to 1000!"
                } else {
                    "Normal PB: $normalPb  -  Unlock eggs at PB 20 to 1000!"
                },
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = FlappyDarkText,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 390.dp)
                    .background(PanelInset, RoundedCornerShape(8.dp))
                    .border(2.dp, PanelBevelBottom, RoundedCornerShape(8.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                activeSkins.chunked(3).forEach { rowSkins ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowSkins.forEach { spec ->
                            val isUnlocked = devUnlockAll || activePb >= spec.requiredPb
                            val isHatched = devUnlockAll || spec.requiredPb == 0 || spec.id in hatchedSkinIds
                            val isEquipped = spec.id == selectedSkinId
                            SkinWardrobeCard(
                                spec = spec,
                                isUnlocked = isUnlocked,
                                isHatched = isHatched,
                                isEquipped = isEquipped,
                                pixelFont = pixelFont,
                                onClick = {
                                    when {
                                        !isUnlocked -> Unit
                                        !isHatched -> onHatchEgg(spec)
                                        else -> onSelectSkin(spec)
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(3 - rowSkins.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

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

@Composable
private fun WardrobeTabButton(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    pendingEggs: Int,
    pixelFont: FontFamily,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) selectedColor else PanelInset)
            .border(2.dp, if (selected) PanelBorder else PanelBevelBottom, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = label,
                fontFamily = pixelFont,
                fontSize = 15.sp,
                color = if (selected) Color.White else FlappyDarkText,
            )
            if (pendingEggs > 0) {
                Box(
                    modifier = Modifier
                        .background(ArcadeGold, RoundedCornerShape(8.dp))
                        .border(1.5.dp, PanelBorder, RoundedCornerShape(8.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                ) {
                    Text(
                        text = "$pendingEggs",
                        fontFamily = pixelFont,
                        fontSize = 11.sp,
                        color = OnBrightBadgeText,
                    )
                }
            }
        }
    }
}

@Composable
private fun SkinWardrobeCard(
    spec: BirdSkinSpec,
    isUnlocked: Boolean,
    isHatched: Boolean,
    isEquipped: Boolean,
    pixelFont: FontFamily,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val frames = rememberSkinFrameBitmaps(spec.id)
    val accent = Color(spec.rarity.accentColor)
    val borderCol = when {
        isEquipped -> ArcadeGreen
        isUnlocked && !isHatched -> ArcadeGold
        isUnlocked -> accent
        else -> PanelBevelBottom
    }
    val cardBg = when {
        isEquipped -> SelfHighlightRow
        isUnlocked -> PanelParchment
        else -> LockedCardBg
    }

    val inf = rememberInfiniteTransition(label = "eggBounce")
    val eggTilt by inf.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "eggTilt",
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(cardBg)
            .border(if (isEquipped || (isUnlocked && !isHatched)) 3.dp else 2.dp, borderCol, RoundedCornerShape(8.dp))
            .clickable(enabled = isUnlocked, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.size(54.dp),
            contentAlignment = Alignment.Center,
        ) {
            when {
                isUnlocked && !isHatched -> {
                    Canvas(
                        modifier = Modifier
                            .size(46.dp)
                            .graphicsLayer { rotationZ = eggTilt },
                    ) {
                        drawPixelEgg(
                            primary = Color(spec.eggShellPrimary),
                            secondary = Color(spec.eggShellSecondary),
                            spot = Color(spec.eggSpotColor),
                            crackStage = 0,
                            glowColor = Color(spec.rarity.glowColor),
                        )
                    }
                }

                isUnlocked -> {
                    Image(
                        bitmap = frames[1],
                        contentDescription = spec.name,
                        contentScale = ContentScale.Fit,
                        filterQuality = FilterQuality.None,
                        modifier = Modifier.size(52.dp),
                    )
                }

                else -> {
                    Image(
                        bitmap = frames[1],
                        contentDescription = "Locked skin",
                        contentScale = ContentScale.Fit,
                        filterQuality = FilterQuality.None,
                        colorFilter = ColorFilter.tint(Color(0xFF473F35)),
                        modifier = Modifier
                            .size(48.dp)
                            .alpha(0.55f),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = when {
                    isUnlocked && isHatched -> spec.name
                    spec.isHardMode -> "HARD ${spec.requiredPb}"
                    else -> "PB ${spec.requiredPb}"
                },
                fontFamily = pixelFont,
                fontSize = 11.sp,
                lineHeight = 13.sp,
                color = FlappyDarkText,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        val pillText = when {
            isEquipped -> "EQUIPPED"
            isUnlocked && !isHatched -> "HATCH!"
            isUnlocked -> "EQUIP"
            else -> "LOCKED"
        }
        val pillBg = when {
            isEquipped -> ArcadeGreen
            isUnlocked && !isHatched -> ArcadeGold
            isUnlocked -> ArcadeAmber
            else -> MutedBadgeBg
        }
        val pillFg = if (isUnlocked && !isHatched) OnBrightBadgeText else Color.White

        Box(
            modifier = Modifier
                .background(pillBg, RoundedCornerShape(4.dp))
                .border(1.5.dp, PanelBorder, RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp),
        ) {
            Text(
                text = pillText,
                fontFamily = pixelFont,
                fontSize = 10.sp,
                color = pillFg,
            )
        }
    }
}

@Preview(name = "Wardrobe - Normal Tab", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun BirdSkinsWardrobeNormalPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF4EC0CA)),
    ) {
        BirdSkinsOverlay(
            normalPb = 200,
            hardPb = 50,
            initialHardTab = false,
            selectedSkinId = "magma_phoenix",
            hatchedSkinIds = setOf(
                "classic",
                "bluejay",
                "emerald_falcon",
                "royal_emperor",
                "magma_phoenix",
            ),
            pixelFont = FontFamily(Font(R.font.bit5x3)),
            onSelectSkin = {},
            onHatchEgg = {},
            onClose = {},
        )
    }
}

@Preview(name = "Wardrobe - Hard Tab", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun BirdSkinsWardrobeHardPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF4EC0CA)),
    ) {
        BirdSkinsOverlay(
            normalPb = 200,
            hardPb = 150,
            initialHardTab = true,
            selectedSkinId = "hard_shogun",
            hatchedSkinIds = setOf(
                "classic",
                "hard_vanguard",
                "hard_viper",
                "hard_shogun",
            ),
            pixelFont = FontFamily(Font(R.font.bit5x3)),
            onSelectSkin = {},
            onHatchEgg = {},
            onClose = {},
        )
    }
}
