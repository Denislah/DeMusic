package com.metrolist.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.metrolist.shared.model.SongItem

private val DeMusicBackground = Color(0xFF0E1113)
private val DeMusicSurface = Color(0xFF1A1D21)
private val DeMusicSurfaceAlt = Color(0xFF1F2327)
private val DeMusicAccent = Color(0xFF2EE676)
private val DeMusicMuted = Color(0xFFABB2B9)
private val DeMusicText = Color(0xFFF5F7F8)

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
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF161A1D), DeMusicBackground, Color(0xFF0E1113)),
                ),
            ),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = contentPadding.calculateTopPadding() + 14.dp,
            bottom = contentPadding.calculateBottomPadding() + 26.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("DEMUSIC", color = DeMusicAccent, fontSize = 11.sp, letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
                    Text("Beranda", color = DeMusicText, fontSize = 29.sp, fontWeight = FontWeight.Bold)
                    Text("Temukan suasana musikmu.", color = DeMusicMuted, fontSize = 13.sp)
                }
                Box(
                    Modifier.size(44.dp).clip(CircleShape)
                        .background(Color(0xFF22262A))
                        .border(1.dp, Color(0xFF246B43), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("D", color = DeMusicAccent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF1F4D33), Color(0xFF22262A), Color(0xFF1A1D21)),
                        ),
                    )
                    .border(1.dp, Color(0x663A4248), RoundedCornerShape(26.dp))
                    .padding(19.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp),
            ) {
                Text("MIX UNTUK HARI INI", color = Color(0xFF8CF5B6), fontSize = 10.sp, letterSpacing = 1.8.sp, fontWeight = FontWeight.Bold)
                Text("Biarkan musik\nmenemani harimu.", color = Color.White, fontSize = 25.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Putar acak koleksimu", color = Color(0xFFDDE2E6), fontSize = 12.sp)
                    Spacer(Modifier.weight(1f))
                    Box(
                        Modifier.size(48.dp).clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFFB6FAD0), Color(0xFF1DB954))))
                            .clickable(onClick = onShuffle),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("▶", color = Color(0xFF1A1D21), fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Jelajahi suasana", color = DeMusicText, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                }
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    listOf("Untukmu", "Pop", "Indie", "Hip-hop", "Chill", "Rock").forEachIndexed { index, label ->
                        Box(
                            Modifier.clip(RoundedCornerShape(50))
                                .background(if (index == 0) DeMusicAccent else DeMusicSurface)
                                .border(1.dp, Color(0x333A4248), RoundedCornerShape(50))
                                .padding(horizontal = 16.dp, vertical = 9.dp),
                        ) {
                            Text(label, color = if (index == 0) Color(0xFF1A1D21) else DeMusicMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Baru diputar", color = DeMusicText, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Text("${songs.size} lagu", color = DeMusicMuted, fontSize = 11.sp)
            }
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
            item {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(13.dp),
                ) {
                    songs.take(12).forEach { song ->
                        Column(
                            Modifier.width(142.dp).clickable { onSongClick(song) },
                            verticalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            Box(
                                Modifier.size(142.dp).clip(RoundedCornerShape(19.dp))
                                    .background(DeMusicSurface)
                                    .border(1.dp, Color(0x663A4248), RoundedCornerShape(19.dp)),
                            ) {
                                AsyncImage(
                                    model = song.thumbnail,
                                    contentDescription = song.title,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Box(
                                    Modifier.align(Alignment.BottomEnd).padding(8.dp)
                                        .size(32.dp).clip(CircleShape)
                                        .background(Color(0xCC161A1D)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("▶", color = Color.White, fontSize = 12.sp)
                                }
                            }
                            Text(song.title, color = DeMusicText, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(song.artists.joinToString { it.name }, color = DeMusicMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            item {
                Text("Pilihan untuk didengarkan", color = DeMusicText, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
            }
            items(songs.take(20), key = { it.id }) { song ->
                Row(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(17.dp))
                        .background(DeMusicSurface.copy(alpha = 0.88f))
                        .border(1.dp, Color(0x333A4248), RoundedCornerShape(17.dp))
                        .clickable { onSongClick(song) }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AsyncImage(
                        model = song.thumbnail,
                        contentDescription = null,
                        modifier = Modifier.size(54.dp).clip(RoundedCornerShape(12.dp)),
                    )
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(song.title, color = DeMusicText, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(song.artists.joinToString { it.name }, color = DeMusicMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text("⋯", color = DeMusicAccent, fontSize = 24.sp)
                }
            }
        }
    }
}

@Composable
private fun DeMusicPanel(content: @Composable () -> Unit) {
    Box(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(DeMusicSurface)
            .border(1.dp, Color(0x553A4248), RoundedCornerShape(20.dp)),
    ) {
        content()
    }
}
