package com.metrolist.android.ui.demusic

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** DeMusic's neutral night palette. Colour only comes from the cover light and the accent. */
object DeMusicColors {
    val Background = Color(0xFF080A12)
    val Surface = Color(0xFF0E111B)
    val SurfaceRaised = Color(0xFF161A27)
    val SurfaceHigh = Color(0xFF1E2333)
    val Panel = Color(0x12FFFFFF)
    val PanelStrong = Color(0x1FFFFFFF)
    val Text = Color(0xFFF4F6FB)
    val TextSecondary = Color(0xFFA7AEC1)
    val TextTertiary = Color(0xFF6F768B)
    val OnAccent = Color(0xFF06101F)
    val Outline = Color(0xFF59617A)
    val OutlineVariant = Color(0xFF2A3042)
}

enum class DeMusicAccent(
    val color: Color,
) {
    BLUE(Color(0xFF6EA8FF)),
    VIOLET(Color(0xFFA98BFF)),
    GREEN(Color(0xFF45DB8B)),
    PINK(Color(0xFFFF7FB4)),
    AMBER(Color(0xFFFFB35C)),
}

private val Hairline = Brush.verticalGradient(listOf(Color(0x24FFFFFF), Color(0x08FFFFFF)))

/** A translucent panel with a lit top edge. It only draws fills, so long lists stay smooth. */
fun Modifier.glassPanel(
    shape: Shape,
    fill: Color = DeMusicColors.Panel,
): Modifier = clip(shape).background(fill).border(1.dp, Hairline, shape)

/** Page background lit by the cover colour. The colour is read while drawing, never in composition. */
fun Modifier.ambientBackground(tint: State<Color>): Modifier =
    drawBehind {
        drawRect(DeMusicColors.Background)
        drawRect(
            Brush.radialGradient(
                colors = listOf(tint.value.copy(alpha = 0.55f), Color.Transparent),
                center = Offset(size.width * 0.15f, 0f),
                radius = size.width * 1.25f,
            ),
        )
    }
