package com.khytron.flappytron.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

enum class GraphicsQuality(val id: String, val label: String, val description: String) {
    LOW("low", "LOW", "Smoother 60 FPS & lower battery use on older phones"),
    MEDIUM("medium", "MED", "Balanced classic visuals (Default)"),
    HIGH("high", "HIGH", "4x HD detailed ground & pipes, sky lighting & shadows");

    companion object {
        fun fromId(id: String): GraphicsQuality =
            entries.firstOrNull { it.id == id } ?: MEDIUM
    }
}

enum class AppUiTheme(val id: String, val label: String) {
    CLASSIC("classic", "CLASSIC"),
    DARK("dark", "DARK"),
    CYBER("cyber", "CYBER");

    val palette: UiThemePalette
        get() = when (this) {
            CLASSIC -> ClassicUiPalette
            DARK -> DarkUiPalette
            CYBER -> CyberUiPalette
        }

    companion object {
        fun fromId(id: String): AppUiTheme =
            entries.firstOrNull { it.id == id } ?: CLASSIC
    }
}

data class UiThemePalette(
    val primaryText: Color,
    val placeholderText: Color,
    val greenText: Color,
    val amberText: Color,
    val purpleText: Color,
    val panelSurface: Color,
    val panelInset: Color,
    val panelBevelBottom: Color,
    val panelBorder: Color,
    val panelDropShadow: Color,
    val buttonTop: Color,
    val buttonBottom: Color,
    val buttonBevel: Color,
    val selfHighlightRow: Color,
    val lockedCardBg: Color,
    val mutedBadgeBg: Color,
    val modalScrim: Color,
    val useDarkInputBox: Boolean,
)

val ClassicUiPalette = UiThemePalette(
    primaryText = Color(0xFF2F241C),
    placeholderText = Color(0x887A7A7A),
    greenText = Color(0xFF1F9D38),
    amberText = Color(0xFFE59226),
    purpleText = Color(0xFF7B4AC7),
    panelSurface = Color(0xFFF5E8C3),
    panelInset = Color(0xFFE7D4A3),
    panelBevelBottom = Color(0xFFCBB47E),
    panelBorder = Color(0xFF3D2A1A),
    panelDropShadow = Color(0x551F140A),
    buttonTop = Color(0xFFFFFFFF),
    buttonBottom = Color(0xFFF0EFEA),
    buttonBevel = Color(0xFFD6BE8F),
    selfHighlightRow = Color(0xFFFFF4C2),
    lockedCardBg = Color(0xFFD0C5AA),
    mutedBadgeBg = Color(0xFF7A7368),
    modalScrim = Color(0x99162E32),
    useDarkInputBox = false,
)

val DarkUiPalette = UiThemePalette(
    primaryText = Color(0xFFFFFFFF),
    placeholderText = Color(0xFFB4C3DE),
    greenText = Color(0xFF4ADE80),
    amberText = Color(0xFFFFCA4F),
    purpleText = Color(0xFFC084FC),
    panelSurface = Color(0xFF1A2030),
    panelInset = Color(0xFF101522),
    panelBevelBottom = Color(0xFF33415C),
    panelBorder = Color(0xFF6B80AD),
    panelDropShadow = Color(0x9905070E),
    buttonTop = Color(0xFF2E3A54),
    buttonBottom = Color(0xFF222B40),
    buttonBevel = Color(0xFF141B2B),
    selfHighlightRow = Color(0xFF2A3856),
    lockedCardBg = Color(0xFF141A28),
    mutedBadgeBg = Color(0xFF475569),
    modalScrim = Color(0xBA080C18),
    useDarkInputBox = true,
)

val CyberUiPalette = UiThemePalette(
    primaryText = Color(0xFFF8F2FF),
    placeholderText = Color(0xFFB99CE0),
    greenText = Color(0xFF4ADE80),
    amberText = Color(0xFFFFD166),
    purpleText = Color(0xFFD8B4FE),
    panelSurface = Color(0xFF1F1438),
    panelInset = Color(0xFF130B26),
    panelBevelBottom = Color(0xFF422873),
    panelBorder = Color(0xFF0C061A),
    panelDropShadow = Color(0x88070212),
    buttonTop = Color(0xFF35215E),
    buttonBottom = Color(0xFF271747),
    buttonBevel = Color(0xFF160C2B),
    selfHighlightRow = Color(0xFF3A2269),
    lockedCardBg = Color(0xFF190F2E),
    mutedBadgeBg = Color(0xFF4D3478),
    modalScrim = Color(0xBA090517),
    useDarkInputBox = true,
)

val LocalUiThemePalette = compositionLocalOf { ClassicUiPalette }

// Dark ink for text drawn on bright fixed badges (gold/silver/bronze) regardless of theme
internal val OnBrightBadgeText = Color(0xFF1F160E)

// Fixed deep shadow ink so floating arcade text stays crisp in Dark/Cyber themes too
internal val TextShadowInk = Color(0xFF1A1412)

internal val FlappyDarkText: Color
    @Composable @ReadOnlyComposable get() = LocalUiThemePalette.current.primaryText

internal val FlappyPlaceholderText: Color
    @Composable @ReadOnlyComposable get() = LocalUiThemePalette.current.placeholderText

internal val AccentGreenText: Color
    @Composable @ReadOnlyComposable get() = LocalUiThemePalette.current.greenText

internal val AccentAmberText: Color
    @Composable @ReadOnlyComposable get() = LocalUiThemePalette.current.amberText

internal val AccentPurpleText: Color
    @Composable @ReadOnlyComposable get() = LocalUiThemePalette.current.purpleText

internal val PanelParchment: Color
    @Composable @ReadOnlyComposable get() = LocalUiThemePalette.current.panelSurface

internal val PanelInset: Color
    @Composable @ReadOnlyComposable get() = LocalUiThemePalette.current.panelInset

internal val PanelBevelBottom: Color
    @Composable @ReadOnlyComposable get() = LocalUiThemePalette.current.panelBevelBottom

internal val PanelBorder: Color
    @Composable @ReadOnlyComposable get() = LocalUiThemePalette.current.panelBorder

internal val PanelDropShadow: Color
    @Composable @ReadOnlyComposable get() = LocalUiThemePalette.current.panelDropShadow

internal val ButtonWhiteTop: Color
    @Composable @ReadOnlyComposable get() = LocalUiThemePalette.current.buttonTop

internal val ButtonWhiteBottom: Color
    @Composable @ReadOnlyComposable get() = LocalUiThemePalette.current.buttonBottom

internal val ButtonBevelTan: Color
    @Composable @ReadOnlyComposable get() = LocalUiThemePalette.current.buttonBevel

internal val SelfHighlightRow: Color
    @Composable @ReadOnlyComposable get() = LocalUiThemePalette.current.selfHighlightRow

internal val LockedCardBg: Color
    @Composable @ReadOnlyComposable get() = LocalUiThemePalette.current.lockedCardBg

internal val MutedBadgeBg: Color
    @Composable @ReadOnlyComposable get() = LocalUiThemePalette.current.mutedBadgeBg

internal val ModalScrim: Color
    @Composable @ReadOnlyComposable get() = LocalUiThemePalette.current.modalScrim

internal val UseDarkInputBox: Boolean
    @Composable @ReadOnlyComposable get() = LocalUiThemePalette.current.useDarkInputBox
