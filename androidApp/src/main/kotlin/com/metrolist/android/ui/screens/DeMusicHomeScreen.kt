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

private val DeMusicNight = Color(0xFF061326)
private val DeMusicIce = Color(0xFF9CCBFF)
private val DeMusicGlass = Color(0xB31A3554)
private val DeMusicEdge = Color(0x668FC5FF)

/** DeMusic's independent home composition. Playback and song data remain owned by the existing app layer. */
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
            .background(DeMusicNight),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = contentPadding.calculateTopPadding() + 18.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("DEMUSIC", color = DeMusicIce, fontSize = 12.sp, letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Your sound.\nYour space.",
                    color = Color(0xFFF2F7FF),
                    fontSize = 34.sp,
                    lineHeight = 39.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text("A little more feeling in every frequency.", color = Color(0xFF9BAFC8), fontSize = 14.sp)
            }
        }
        item {
            DeMusicGlassPanel(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                content = {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("MAKE IT YOUR MOMENT", color = DeMusicIce, fontSize = 10.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
                            Text("Press play.\nLet everything flow.", color = Color.White, fontSize = 21.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold)
                            Text("Shuffle your music collection", color = Color(0xFFB4C7DD), fontSize = 12.sp)
                        }
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(Color(0xFFB8DCFF), Color(0xFF668FC7))))
                                .clickable(onClick = onShuffle),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("▶", color = Color(0xFF07172C), fontSize = 24.sp)
                        }
                    }
                },
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Recently in your orbit", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    Text("${songs.size} tracks", color = Color(0xFF91A9C5), fontSize = 12.sp)
                }
                if (songs.isEmpty()) {
                    DeMusicGlassPanel(Modifier.fillMaxWidth(), RoundedCornerShape(22.dp)) {
                        Text(
                            if (isLoading) "Gathering your music…" else "Your music will appear here when it is ready.",
                            color = Color(0xFFB8CBE0),
                            modifier = Modifier.padding(20.dp),
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        songs.take(12).forEach { song ->
                            Column(
                                modifier = Modifier.width(142.dp).clickable { onSongClick(song) },
                                verticalArrangement = Arrangement.spacedBy(7.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 142.dp, height = 142.dp)
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(DeMusicGlass)
                                        .border(1.dp, DeMusicEdge, RoundedCornerShape(22.dp)),
                                ) {
                                    AsyncImage(
                                        model = song.thumbnail,
                                        contentDescription = song.title,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    Box(
                                        Modifier.align(Alignment.BottomEnd).padding(8.dp)
                                            .size(34.dp).clip(CircleShape)
                                            .background(Color(0xCC0A1B31)),
                                        contentAlignment = Alignment.Center,
                                    ) { Text("▶", color = Color.White, fontSize = 13.sp) }
                                }
                                Text(song.title, color = Color(0xFFF1F6FF), fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(song.artists.joinToString { it.name }, color = Color(0xFF8FA6C1), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
        if (songs.isNotEmpty()) {
            item {
                Text("A closer listen", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            }
            items(songs.take(20), key = { it.id }) { song ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(DeMusicGlass)
                        .border(1.dp, Color(0x332E5D87), RoundedCornerShape(20.dp))
                        .clickable { onSongClick(song) }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AsyncImage(
                        model = song.thumbnail,
                        contentDescription = null,
                        modifier = Modifier.size(54.dp).clip(RoundedCornerShape(14.dp)),
                    )
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(song.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(song.artists.joinToString { it.name }, color = Color(0xFF91A9C5), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text("⋯", color = DeMusicIce, fontSize = 25.sp)
                }
            }
        }
    }
}

@Composable
private fun DeMusicGlassPanel(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xCC274665), Color(0x99152D49), Color(0xCC10243C)),
                ),
            )
            .border(1.dp, DeMusicEdge, shape),
    ) {
        Box(
            Modifier.fillMaxWidth().height(1.dp)
                .background(Brush.horizontalGradient(listOf(Color.Transparent, Color(0x99D8ECFF), Color.Transparent))),
        )
        content()
    }
}
