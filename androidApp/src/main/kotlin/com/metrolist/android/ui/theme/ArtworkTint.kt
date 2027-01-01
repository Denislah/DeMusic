package com.metrolist.android.ui.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

/** Colour taken from the playing song's cover. DeMusic's purple is used when nothing is playing. */
val LocalArtworkTint = compositionLocalOf { Color(0xFF5B3FD6) }
