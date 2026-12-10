package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.SurfacePreset

@Immutable
data class AlFatwaPalette(
    val canvas: Color,
    val sidebar: Color,
    val rail: Color,
    val card: Color,
    val selectedPill: Color,
    val subtleChip: Color,
    val hairline: Color,
    val hairlineStrong: Color,
    val coral: Color,
    val coralPressed: Color,
    val coralGlow: Color,
    val sage: Color,
    val sageDeep: Color,
    val emeraldAction: Color,
    val emeraldLightGlow: Color,
    val emeraldGlow: Color,
    val sageGradientTop: Color,
    val sageGradientMid: Color,
    val bronzeGold: Color,
    val warmGoldGlow: Color,
    val quoteSurface: Color,
    val luminousHighlight: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val errorSurface: Color,
    val errorInk: Color
)

val LocalAlFatwaPalette = staticCompositionLocalOf {
    AlFatwaPalette(
        canvas = PaperCanvas,
        sidebar = SidebarSurface,
        rail = RailSurface,
        card = CrispWhiteCanvas,
        selectedPill = SelectedPillSurface,
        subtleChip = SubtleChipSurface,
        hairline = HairlineBorder,
        hairlineStrong = HairlineBorderStrong,
        coral = CoralPrimary,
        coralPressed = CoralPrimaryPressed,
        coralGlow = CoralGlow,
        sage = SageAccent,
        sageDeep = SageAccentDeep,
        emeraldAction = EmeraldAction,
        emeraldLightGlow = EmeraldLightGlow,
        emeraldGlow = EmeraldSoftGlow,
        sageGradientTop = SageGradientTop,
        sageGradientMid = SageGradientMid,
        bronzeGold = BronzeGold,
        warmGoldGlow = WarmGoldGlow,
        quoteSurface = QuoteCardSurface,
        luminousHighlight = LuminousHighlight,
        inkPrimary = InkPrimary,
        inkSecondary = InkSecondary,
        inkMuted = InkMuted,
        errorSurface = ErrorSurface,
        errorInk = ErrorInk
    )
}

@Composable
fun AlFatwaTheme(
    surfacePreset: SurfacePreset = SurfacePreset.WARM_PAPER,
    content: @Composable () -> Unit
) {
    val canvasColor = when (surfacePreset) {
        SurfacePreset.WARM_PAPER -> PaperCanvas
        SurfacePreset.SOFT_SAGE -> SoftSageCanvas
        SurfacePreset.CRISP_WHITE -> CrispWhiteCanvas
    }

    val palette = AlFatwaPalette(
        canvas = canvasColor,
        sidebar = when (surfacePreset) {
            SurfacePreset.WARM_PAPER -> SidebarSurface
            SurfacePreset.SOFT_SAGE -> Color(0xFFDEF0E4)
            SurfacePreset.CRISP_WHITE -> Color(0xFFF6FBF8)
        },
        rail = when (surfacePreset) {
            SurfacePreset.CRISP_WHITE -> CrispWhiteCanvas
            else -> RailSurface
        },
        card = CrispWhiteCanvas,
        selectedPill = SelectedPillSurface,
        subtleChip = SubtleChipSurface,
        hairline = HairlineBorder,
        hairlineStrong = HairlineBorderStrong,
        coral = CoralPrimary,
        coralPressed = CoralPrimaryPressed,
        coralGlow = CoralGlow,
        sage = SageAccent,
        sageDeep = SageAccentDeep,
        emeraldAction = EmeraldAction,
        emeraldLightGlow = EmeraldLightGlow,
        emeraldGlow = EmeraldSoftGlow,
        sageGradientTop = SageGradientTop,
        sageGradientMid = SageGradientMid,
        bronzeGold = BronzeGold,
        warmGoldGlow = WarmGoldGlow,
        quoteSurface = QuoteCardSurface,
        luminousHighlight = LuminousHighlight,
        inkPrimary = InkPrimary,
        inkSecondary = InkSecondary,
        inkMuted = InkMuted,
        errorSurface = ErrorSurface,
        errorInk = ErrorInk
    )

    val colorScheme = lightColorScheme(
        primary = palette.coral,
        onPrimary = Color.White,
        secondary = palette.sage,
        onSecondary = palette.inkPrimary,
        tertiary = palette.bronzeGold,
        background = palette.canvas,
        onBackground = palette.inkPrimary,
        surface = palette.card,
        onSurface = palette.inkPrimary,
        surfaceVariant = palette.subtleChip,
        onSurfaceVariant = palette.inkSecondary,
        outline = palette.hairline,
        outlineVariant = palette.hairlineStrong,
        error = palette.errorInk,
        errorContainer = palette.errorSurface
    )

    CompositionLocalProvider(LocalAlFatwaPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AlFatwaTypography,
            content = content
        )
    }
}
