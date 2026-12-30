package com.khytron.flappytron.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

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
    primaryText = Color(0xFFF2F6FF),
    placeholderText = Color(0x8899AACB),
    panelSurface = Color(0xFF1D2438),
    panelInset = Color(0xFF131829),
    panelBevelBottom = Color(0xFF2D3959),
    panelBorder = Color(0xFF0A0E1A),
    panelDropShadow = Color(0x8805070E),
    buttonTop = Color(0xFF2C3654),
    buttonBottom = Color(0xFF212942),
    buttonBevel = Color(0xFF141A2E),
    selfHighlightRow = Color(0xFF2B3552),
    lockedCardBg = Color(0xFF171D2E),
    mutedBadgeBg = Color(0xFF3E4B6B),
    modalScrim = Color(0xB8080C18),
    useDarkInputBox = true,
)

val CyberUiPalette = UiThemePalette(
    primaryText = Color(0xFFF8F2FF),
    placeholderText = Color(0x88B99CE0),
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

internal val FlappyDarkText: Color
    @Composable @ReadOnlyComposable get() = LocalUiThemePalette.current.primaryText

internal val FlappyPlaceholderText: Color
    @Composable @ReadOnlyComposable get() = LocalUiThemePalette.current.placeholderText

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
