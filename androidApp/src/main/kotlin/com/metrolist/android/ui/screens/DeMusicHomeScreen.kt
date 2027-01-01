package com.metrolist.android.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.metrolist.android.ui.theme.LocalArtworkTint
import com.metrolist.shared.model.SongItem

private val DeMusicAccent = Color(0xFFA98BFF)
private val DeMusicMuted = Color(0xFFC4C0D8)
private val DeMusicText = Color(0xFFF7F5FF)
private val Glass = Color(0x1FFFFFFF)
private val GlassEdge = Color(0x33FFFFFF)

/** DeMusic home UI. Music data and playback remain connected to MetroList's Android engine. */
@Composable
fun DeMusicHomeScreen(
    songs: List<SongItem>,
    isLoading: Boolean,
    onSongClick: (SongItem) -> Unit,
    onShuffle: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val tint = LocalArtworkTint.current
    val top by animateColorAsState(lerp(Color(0xFF0B0A1A), tint, 0.55f), tween(700), label = "homeTop")
    val bottom = MaterialTheme.colorScheme.surface
    LazyColumn(
        modifier =
            modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(0f to bottom, 0.28f to top, 1f to bottom)),
        contentPadding =
            PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = contentPadding.calculateTopPadding() + 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 26.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                "Rasakan musiknya, nikmati momennya.",
                color = DeMusicMuted,
                fontSize = 13.sp,
            )
        }
        item {
            HeroCard(songs.firstOrNull(), tint, onShuffle)
        }

        if (songs.isEmpty()) {
            item {
                DeMusicPanel {
                    Text(
                        if (isLoading) "Sedang memuat musikmu…" else "Lagu yang kamu putar akan muncul di sini.",
                        color = DeMusicMuted,
                        modifier = Modifier.padding(18.dp),
                    )
                }
            }
        } else {
            item { SectionTitle("Baru diputar") }
            item {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    songs.take(12).forEach { song ->
                        Column(
                            Modifier
                                .width(124.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Glass)
                                .border(1.dp, GlassEdge, RoundedCornerShape(18.dp))
                                .clickable { onSongClick(song) }
                                .padding(6.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Box {
                                AsyncImage(
                                    model = song.thumbnail,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(112.dp).clip(RoundedCornerShape(13.dp)),
                                )
                                PlayDot(Modifier.align(Alignment.BottomEnd).padding(6.dp))
                            }
                            Text(song.title, color = DeMusicText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(song.artists.joinToString { it.name }, color = DeMusicMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            item { SectionTitle("Rekomendasi untukmu") }
            // Start after the cards above, unless there are too few songs for that.
            items(if (songs.size > 16) songs.drop(12).take(20) else songs, key = { it.id }) { song ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Glass)
                        .border(1.dp, GlassEdge, RoundedCornerShape(16.dp))
                        .clickable { onSongClick(song) }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AsyncImage(
                        model = song.thumbnail,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(52.dp).clip(RoundedCornerShape(11.dp)),
                    )
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(song.title, color = DeMusicText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(song.artists.joinToString { it.name }, color = DeMusicMuted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    PlayDot()
                }
            }
        }
    }
}

@Composable
private fun HeroCard(
    song: SongItem?,
    tint: Color,
    onPlay: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(lerp(Color(0xFF15122E), tint, 0.6f))
            .border(1.dp, GlassEdge, RoundedCornerShape(26.dp)),
    ) {
        if (song != null) {
            AsyncImage(
                model = song.thumbnail,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight().fillMaxWidth(0.62f),
            )
        }
        // Fades the cover into the card so the text stays readable.
        Box(
            Modifier.matchParentSize().background(
                Brush.horizontalGradient(
                    0.38f to lerp(Color(0xFF15122E), tint, 0.6f),
                    0.85f to Color.Transparent,
                ),
            ),
        )
        Column(
            Modifier.align(Alignment.CenterStart).padding(20.dp).fillMaxWidth(0.6f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Good Vibes\nOnly", color = Color.White, fontSize = 25.sp, lineHeight = 29.sp, fontWeight = FontWeight.Bold)
            Text("Lagu pilihan untuk momen terbaikmu.", color = Color(0xFFEDEAFF), fontSize = 12.sp, lineHeight = 16.sp)
            Text(
                "▶  Putar sekarang",
                color = Color(0xFF241B52),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier =
                    Modifier
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable(onClick = onPlay)
                        .padding(horizontal = 16.dp, vertical = 9.dp),
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, color = DeMusicText, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
}

@Composable
private fun PlayDot(modifier: Modifier = Modifier) {
    Box(
        modifier.size(30.dp).clip(CircleShape).background(Color.White),
        contentAlignment = Alignment.Center,
    ) {
        Text("▶", color = Color(0xFF241B52), fontSize = 11.sp)
    }
}

@Composable
private fun DeMusicPanel(content: @Composable () -> Unit) {
    Box(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Glass)
            .border(1.dp, GlassEdge, RoundedCornerShape(20.dp)),
    ) {
        content()
    }
}
