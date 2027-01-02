package com.metrolist.android.ui.theme

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** DeMusic's own blue, used for the background light while nothing is playing. */
val DeMusicBrandTint = Color(0xFF2C55C7)

/**
 * Colour of the playing cover, animated. It is a [State] so backgrounds can read it in the draw phase,
 * which keeps a song change from recomposing the app.
 */
val LocalArtworkTint = staticCompositionLocalOf<State<Color>> { mutableStateOf(DeMusicBrandTint) }
