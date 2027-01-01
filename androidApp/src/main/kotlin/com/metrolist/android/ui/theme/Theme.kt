/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.theme

import android.graphics.Bitmap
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
    artworkTint: Color? = null,
    content: @Composable () -> Unit,
) {
    // DeMusic has a single dark look, whatever the system theme is.
    @Suppress("NAME_SHADOWING")
    val darkTheme = true
    val context = LocalContext.current
    SystemBarIconContrast(darkTheme)
    val isTv = remember(context) { context.isAndroidTv() }

    val tint = artworkTint ?: LocalArtworkTint.current
    val baseColorScheme = rememberAppColorScheme(darkTheme, themeColor, themeColorFromArtwork, dynamicColor).copy(
    primary = Color(0xFFA98BFF),
    onPrimary = Color(0xFF1B0A45),
    primaryContainer = lerp(Color(0xFF0B0A1A), tint, 0.45f),
    onPrimaryContainer = Color(0xFFF1F3F5),
    secondary = Color(0xFFC9B8FF),
    onSecondary = Color(0xFF1B0A45),
    secondaryContainer = lerp(Color(0xFF0B0A1A), tint, 0.38f),
    onSecondaryContainer = Color(0xFFF1F3F5),
    background = lerp(Color(0xFF0B0A1A), tint, 0.22f),
    onBackground = Color(0xFFF1F3F5),
    surface = lerp(Color(0xFF0B0A1A), tint, 0.22f),
    onSurface = Color(0xFFF1F3F5),
    surfaceVariant = lerp(Color(0xFF0B0A1A), tint, 0.3f),
    onSurfaceVariant = Color(0xFFC4C0D8),
    surfaceContainerLowest = lerp(Color(0xFF0B0A1A), tint, 0.14f),
    surfaceContainerLow = lerp(Color(0xFF0B0A1A), tint, 0.24f),
    surfaceContainer = lerp(Color(0xFF0B0A1A), tint, 0.28f),
    surfaceContainerHigh = lerp(Color(0xFF0B0A1A), tint, 0.3f),
    surfaceContainerHighest = lerp(Color(0xFF0B0A1A), tint, 0.32f),
    outline = Color(0xFF8079A0),
    outlineVariant = Color(0xFF3D3860),
)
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

    CompositionLocalProvider(
        LocalPlayerDarkThemeColorScheme provides playerDarkColorScheme,
        LocalArtworkTint provides tint,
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
