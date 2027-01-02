/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.theme

import android.graphics.Bitmap
import kotlinx.coroutines.flow.collectLatest
import com.metrolist.android.ui.demusic.DeMusicColors
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.State
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.Animatable
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.colorResource
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.WindowCompat
import com.metrolist.android.extensions.findActivity
import com.metrolist.android.utils.isAndroidTv
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.components.FocusOutlineProvider
import com.metrolist.shared.ui.haptics.MetrolistHapticsProvider
import com.metrolist.shared.ui.theme.AppMotionProvider
import com.metrolist.shared.ui.theme.DefaultThemeColor
import com.metrolist.shared.ui.theme.LocalPlayerDarkThemeColorScheme
import com.metrolist.shared.ui.theme.MetrolistShapes
import com.metrolist.shared.ui.theme.ThemeColorExtractor
import com.metrolist.shared.ui.theme.animateColorScheme
import com.metrolist.shared.ui.theme.orIfIllegible
import com.metrolist.shared.ui.theme.pureBlack
import com.metrolist.shared.ui.theme.rememberAppMotionScheme
import com.metrolist.shared.ui.theme.rememberDynamicColorScheme
import com.metrolist.shared.ui.theme.shouldUseSystemDynamicColors
import com.metrolist.shared.ui.theme.themeColorScheme
import timber.log.Timber

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MetrolistTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    pureBlack: Boolean = false,
    themeColor: Color = DefaultThemeColor,
    themeColorFromArtwork: Boolean = false,
    dynamicColor: Boolean = false,
    artwork: State<Color?>? = null,
    content: @Composable () -> Unit,
) {
    // DeMusic has a single dark look, whatever the system theme is.
    @Suppress("NAME_SHADOWING")
    val darkTheme = true
    val context = LocalContext.current
    SystemBarIconContrast(darkTheme)
    val isTv = remember(context) { context.isAndroidTv() }

    val generated = rememberAppColorScheme(darkTheme, themeColor, themeColorFromArtwork, dynamicColor)
    // Surfaces stay neutral: only the background light follows the cover, so a new song leaves the colour scheme alone.
    val baseColorScheme = remember(generated, themeColor) { generated.deMusicColors(themeColor) }
    val playerDarkColorScheme =
        if (darkTheme) baseColorScheme else rememberAppColorScheme(true, themeColor, themeColorFromArtwork, dynamicColor)

    val colorScheme =
        remember(baseColorScheme, pureBlack, darkTheme) {
            if (darkTheme && pureBlack) {
                baseColorScheme.pureBlack()
            } else {
                baseColorScheme
            }
        }

    val motionScheme = rememberAppMotionScheme()
    val animatedColorScheme = animateColorScheme(colorScheme, motionScheme)
    val background = colorScheme.surface.toArgb()
    DisposableEffect(context, background) {
        context.findActivity()?.window?.setBackgroundDrawable(background.toDrawable())
        onDispose { }
    }

    val artworkTint = rememberArtworkTint(artwork)
    CompositionLocalProvider(
        LocalPlayerDarkThemeColorScheme provides playerDarkColorScheme,
        LocalArtworkTint provides artworkTint,
    ) {
        MaterialExpressiveTheme(
            colorScheme = animatedColorScheme,
            typography = getAppTypography(),
            shapes = MetrolistShapes,
            motionScheme = motionScheme,
        ) {
            CompositionLocalProvider(LocalIsTv provides isTv) {
                AppMotionProvider {
                    MetrolistHapticsProvider {
                        FocusOutlineProvider(enabled = isTv, content = content)
                    }
                }
            }
        }
    }
}

/** Reads the cover colour outside composition, so a song change recomposes nothing. */
@Composable
private fun rememberArtworkTint(artwork: State<Color?>?): State<Color> {
    val tint = remember { Animatable(DeMusicBrandTint) }
    LaunchedEffect(artwork) {
        snapshotFlow { artwork?.value ?: DeMusicBrandTint }.collectLatest { tint.animateTo(it, tween(ARTWORK_FADE_MS)) }
    }
    return tint.asState()
}

private fun ColorScheme.deMusicColors(accent: Color): ColorScheme =
    copy(
        primary = accent,
        onPrimary = DeMusicColors.OnAccent,
        primaryContainer = lerp(DeMusicColors.SurfaceHigh, accent, 0.28f),
        onPrimaryContainer = DeMusicColors.Text,
        secondary = lerp(accent, Color.White, 0.35f),
        onSecondary = DeMusicColors.OnAccent,
        secondaryContainer = lerp(DeMusicColors.SurfaceHigh, accent, 0.2f),
        onSecondaryContainer = DeMusicColors.Text,
        background = DeMusicColors.Background,
        onBackground = DeMusicColors.Text,
        surface = DeMusicColors.Background,
        onSurface = DeMusicColors.Text,
        surfaceVariant = DeMusicColors.SurfaceHigh,
        onSurfaceVariant = DeMusicColors.TextSecondary,
        surfaceTint = accent,
        surfaceDim = DeMusicColors.Background,
        surfaceBright = DeMusicColors.SurfaceHigh,
        surfaceContainerLowest = DeMusicColors.Background,
        surfaceContainerLow = DeMusicColors.Surface,
        surfaceContainer = DeMusicColors.Surface,
        surfaceContainerHigh = DeMusicColors.SurfaceRaised,
        surfaceContainerHighest = DeMusicColors.SurfaceHigh,
        outline = DeMusicColors.Outline,
        outlineVariant = DeMusicColors.OutlineVariant,
    )

private const val ARTWORK_FADE_MS = 900

@Composable
private fun rememberAppColorScheme(
    darkTheme: Boolean,
    themeColor: Color,
    themeColorFromArtwork: Boolean,
    dynamicColor: Boolean,
): ColorScheme {
    val context = LocalContext.current
    val contrast = Settings.shared.contrastLevel
    if (!dynamicColor || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return rememberDynamicColorScheme(themeColor, darkTheme, themeColorFromArtwork, contrast)
    }
    val paletteStyle = Settings.shared.themePaletteStyle
    val configuration = LocalConfiguration.current
    val wallpaperSeed = colorResource(android.R.color.system_accent1_500)
    return remember(context, configuration, darkTheme, contrast, paletteStyle, wallpaperSeed) {
        val generated = { themeColorScheme(wallpaperSeed, darkTheme, paletteStyle, contrast.toDouble()) }
        // The system's own colors only have the contrast chosen in the system.
        if (contrast == Settings.shared.systemAccessibility.contrast && shouldUseSystemDynamicColors(paletteStyle, wallpaperSeed)) {
            systemDynamicColorScheme(context, darkTheme).orIfIllegible(darkTheme) {
                Timber.w("System dynamic colors are illegible on %s; generating from the wallpaper seed", Build.MANUFACTURER)
                generated()
            }
        } else {
            generated()
        }
    }
}

/** Kept out of [MetrolistTheme], because opening the player or an artist changes these values and would recompose the whole app. */
@Composable
private fun SystemBarIconContrast(darkTheme: Boolean) {
    val context = LocalContext.current
    val view = LocalView.current
    val lightStatusBars = SystemBarAppearance.playerLightStatusBars ?: (!darkTheme && SystemBarAppearance.imageOwners == 0)
    SideEffect {
        context.findActivity()?.window?.let { window ->
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = lightStatusBars
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
}

fun Bitmap.extractThemeColor(): Color = ThemeColorExtractor().extractSeedColor(this)

internal object SystemBarAppearance {
    var imageOwners by mutableIntStateOf(0)
    var playerLightStatusBars by mutableStateOf<Boolean?>(null)
}
