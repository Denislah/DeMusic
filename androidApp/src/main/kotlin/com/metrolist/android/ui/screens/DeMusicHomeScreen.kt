@file:OptIn(ExperimentalFoundationApi::class)

package com.metrolist.android.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.android.ui.demusic.Cover
import com.metrolist.android.ui.demusic.DAILY_GOAL_MINUTES
import com.metrolist.android.ui.demusic.DeMusicColors
import com.metrolist.android.ui.demusic.DeMusicHeader
import com.metrolist.android.ui.demusic.ListeningStats
import com.metrolist.android.ui.demusic.ProgressRing
import com.metrolist.android.ui.demusic.RoundAction
import com.metrolist.android.ui.demusic.SectionHeader
import com.metrolist.android.ui.demusic.SegmentedTabs
import com.metrolist.android.ui.demusic.TrackRow
import com.metrolist.android.ui.demusic.ambientBackground
import com.metrolist.android.ui.demusic.glassPanel
import com.metrolist.android.ui.theme.LocalArtworkTint
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.dm_discover
import com.metrolist.shared.generated.resources.dm_familiar
import com.metrolist.shared.generated.resources.dm_good_afternoon
import com.metrolist.shared.generated.resources.dm_good_evening
import com.metrolist.shared.generated.resources.dm_good_morning
import com.metrolist.shared.generated.resources.dm_made_for_you
import com.metrolist.shared.generated.resources.dm_mix
import com.metrolist.shared.generated.resources.dm_new
import com.metrolist.shared.generated.resources.dm_start_streak
import com.metrolist.shared.generated.resources.dm_streak
import com.metrolist.shared.generated.resources.dm_today_goal
import com.metrolist.shared.generated.resources.history
import com.metrolist.shared.generated.resources.pinned
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.see_all
import com.metrolist.shared.generated.resources.shuffle
import com.metrolist.shared.generated.resources.try_again
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.ArtistItem
import com.metrolist.shared.model.BrowseItem
import com.metrolist.shared.model.Chip
import com.metrolist.shared.model.EpisodeItem
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.PodcastItem
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.ui.icons.DeMusicIcons
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.screens.HomeShelf
import com.metrolist.shared.ui.screens.HomeShelfStyle
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val Edge = 20.dp
private const val PINNED_LIMIT = 6
private const val MIX_SIZE = 5

class DeMusicHomeActions(
    val onItemClick: (YTItem) -> Unit,
    val onItemLongClick: (YTItem) -> Unit,
    val onPlaySongs: (List<SongItem>) -> Unit,
    val onShuffle: () -> Unit,
    val onHistory: () -> Unit,
    val onStats: () -> Unit,
    val onChip: (Chip?) -> Unit,
    val onSeeAll: (HomeShelf) -> Unit,
    val onLoadMore: () -> Unit,
    val onRetry: () -> Unit,
)

/** DeMusic's home: greeting, listening streak, pinned tiles, a daily mix and the YouTube Music shelves. */
@Composable
fun DeMusicHomeScreen(
    shelves: List<HomeShelf>,
    chips: List<Chip>,
    selectedChip: Chip?,
    stats: ListeningStats,
    isLoading: Boolean,
    currentSongId: String?,
    listState: LazyListState,
    actions: DeMusicHomeActions,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val unique = remember(shelves) { shelves.filter { it.items.isNotEmpty() }.distinctBy { it.key } }
    val pinnedShelf =
        unique.firstOrNull { it.key.contains("speed_dial") } ?: unique.firstOrNull { it.key.contains("keep_listening") }
    val pinned = pinnedShelf?.items?.take(PINNED_LIMIT).orEmpty()
    val mixes = remember(unique, stats.recent) { dailyMixes(unique, stats.recent.map { it.songId }.toSet()) }
    var mix by rememberSaveable { mutableIntStateOf(1) }

    val nearEnd by remember(listState) {
        derivedStateOf {
            val info = listState.layoutInfo
            (info.visibleItemsInfo.lastOrNull()?.index ?: 0) >= info.totalItemsCount - 3
        }
    }
    LaunchedEffect(nearEnd, unique.size) { if (nearEnd && unique.isNotEmpty()) actions.onLoadMore() }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize().ambientBackground(LocalArtworkTint.current),
        contentPadding =
            PaddingValues(
                top = contentPadding.calculateTopPadding() + 12.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "header") { Greeting(actions) }
        item(key = "streak") { StreakCard(stats, actions.onStats) }
        if (chips.isNotEmpty()) item(key = "chips") { ChipRow(chips, selectedChip, actions.onChip) }

        if (unique.isEmpty()) {
            if (isLoading) {
                items(4, key = { "placeholder$it" }) {
                    Box(Modifier.padding(horizontal = Edge).fillMaxWidth().height(96.dp).glassPanel(RoundedCornerShape(22.dp)))
                }
            } else {
                item(key = "retry") {
                    Text(
                        stringResource(Res.string.try_again),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier =
                            Modifier.padding(horizontal = Edge).glassPanel(CircleShape)
                                .clickable(role = Role.Button, onClick = actions.onRetry).padding(20.dp, 12.dp),
                    )
                }
            }
        }

        if (pinned.isNotEmpty()) {
            item(key = "pinnedTitle") { SectionHeader(stringResource(Res.string.pinned), Modifier.padding(horizontal = Edge)) }
            item(key = "pinned") { PinnedGrid(pinned, currentSongId, actions) }
        }

        val songs = mixes[mix]
        if (mixes.any { it.isNotEmpty() }) {
            item(key = "madeTitle") {
                SectionHeader(stringResource(Res.string.dm_made_for_you), Modifier.padding(start = Edge, end = Edge, top = 8.dp))
            }
            item(key = "tabs") {
                SegmentedTabs(
                    labels =
                        listOf(
                            stringResource(Res.string.dm_familiar),
                            stringResource(Res.string.dm_mix),
                            stringResource(Res.string.dm_new),
                        ),
                    selected = mix,
                    modifier = Modifier.padding(horizontal = Edge),
                    onSelect = { mix = it },
                )
            }
            if (songs.isNotEmpty()) item(key = "mix") { MixCard(songs, currentSongId, actions) }
        }

        unique.filter { it !== pinnedShelf }.forEach { shelf ->
            item(key = "title-${shelf.key}", contentType = "title") {
                val discover = shelf.style == HomeShelfStyle.SIMILAR_TO
                SectionHeader(
                    title = shelf.title,
                    label = shelf.label ?: if (discover) stringResource(Res.string.dm_discover) else null,
                    action = if (shelf.style == HomeShelfStyle.MOOD_AND_GENRES) null else stringResource(Res.string.see_all),
                    onAction = { actions.onSeeAll(shelf) },
                    modifier = Modifier.padding(start = Edge, end = Edge - 10.dp, top = 8.dp),
                )
            }
            item(key = "row-${shelf.key}", contentType = shelf.style) {
                if (shelf.style == HomeShelfStyle.MOOD_AND_GENRES) {
                    MoodRow(shelf.items, actions.onItemClick)
                } else {
                    ShelfRow(shelf.items, currentSongId, actions)
                }
            }
        }
    }
}

/** Familiar, mixed and unheard songs drawn from the loaded shelves. */
private fun dailyMixes(
    shelves: List<HomeShelf>,
    heard: Set<String>,
): List<List<SongItem>> {
    fun songs(filter: (HomeShelf) -> Boolean) =
        shelves.filter(filter).flatMap { it.items }.filterIsInstance<SongItem>().distinctBy { it.id }
    val all = songs { true }
    val familiar = (songs { it.key.contains("keep_listening") || it.key.contains("forgotten") } + all.filter { it.id in heard })
    val mixed = songs { it.key.contains("quick_picks") }.ifEmpty { all }
    return listOf(familiar.distinctBy { it.id }, mixed, all.filterNot { it.id in heard })
}

@Composable
private fun Greeting(actions: DeMusicHomeActions) {
    val date = remember { SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date()) }
    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val greeting =
        stringResource(
            when {
                hour < 11 -> Res.string.dm_good_morning
                hour < 18 -> Res.string.dm_good_afternoon
                else -> Res.string.dm_good_evening
            },
        )
    DeMusicHeader(date, greeting, Modifier.padding(horizontal = Edge)) {
        RoundAction(MetrolistIcons.Outlined.History, stringResource(Res.string.history), onClick = actions.onHistory)
        RoundAction(MetrolistIcons.Filled.Shuffle, stringResource(Res.string.shuffle), onClick = actions.onShuffle)
    }
}

@Composable
private fun StreakCard(
    stats: ListeningStats,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .padding(horizontal = Edge)
            .fillMaxWidth()
            .glassPanel(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProgressRing(stats.todayMinutes.toFloat() / DAILY_GOAL_MINUTES, Modifier.size(58.dp)) {
            Icon(DeMusicIcons.Fire, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
        }
        Column(Modifier.weight(1f).padding(start = 16.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                if (stats.streakDays > 0) {
                    pluralStringResource(Res.plurals.dm_streak, stats.streakDays, stats.streakDays)
                } else {
                    stringResource(Res.string.dm_start_streak)
                },
                color = DeMusicColors.Text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                stringResource(Res.string.dm_today_goal, stats.todayMinutes, DAILY_GOAL_MINUTES),
                color = DeMusicColors.TextSecondary,
                fontSize = 13.sp,
            )
        }
        Icon(MetrolistIcons.Outlined.ChevronRight, null, tint = DeMusicColors.TextTertiary)
    }
}

@Composable
private fun ChipRow(
    chips: List<Chip>,
    selected: Chip?,
    onChip: (Chip?) -> Unit,
) {
    LazyRow(contentPadding = PaddingValues(horizontal = Edge), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(chips) { chip ->
            val active = chip == selected
            Text(
                chip.title,
                color = if (active) DeMusicColors.OnAccent else DeMusicColors.Text,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier =
                    Modifier
                        .glassPanel(CircleShape, if (active) MaterialTheme.colorScheme.primary else DeMusicColors.Panel)
                        .clickable { onChip(chip) }
                        .padding(16.dp, 9.dp),
            )
        }
    }
}

@Composable
private fun PinnedGrid(
    items: List<YTItem>,
    currentSongId: String?,
    actions: DeMusicHomeActions,
) {
    Column(Modifier.padding(horizontal = Edge), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { item ->
                    Row(
                        Modifier
                            .weight(1f)
                            .height(60.dp)
                            .glassPanel(
                                RoundedCornerShape(16.dp),
                                if (item.id == currentSongId) DeMusicColors.PanelStrong else DeMusicColors.Panel,
                            ).combinedClickable(
                                onClick = { actions.onItemClick(item) },
                                onLongClick = { actions.onItemLongClick(item) },
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Cover(item.thumbnail, Modifier.size(60.dp), corner = 0.dp)
                        Text(
                            item.title,
                            color = if (item.id == currentSongId) MaterialTheme.colorScheme.primary else DeMusicColors.Text,
                            fontSize = 13.sp,
                            lineHeight = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp),
                        )
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MixCard(
    songs: List<SongItem>,
    currentSongId: String?,
    actions: DeMusicHomeActions,
) {
    Column(
        Modifier.padding(horizontal = Edge).fillMaxWidth().glassPanel(RoundedCornerShape(28.dp)).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        val lead = songs.first()
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1.6f)
                .clip(RoundedCornerShape(20.dp))
                .combinedClickable(onClick = { actions.onPlaySongs(songs) }, onLongClick = { actions.onItemLongClick(lead) }),
        ) {
            Cover(lead.thumbnail, Modifier.fillMaxSize(), corner = 20.dp)
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0.35f to Color.Transparent, 1f to Color(0xE6000000))))
            Row(Modifier.align(Alignment.BottomStart).padding(16.dp), verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(lead.title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(lead.subtitle(), color = Color(0xCCFFFFFF), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Box(
                    Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(MetrolistIcons.Filled.PlayArrow, stringResource(Res.string.play), tint = DeMusicColors.OnAccent, modifier = Modifier.size(28.dp))
                }
            }
        }
        songs.drop(1).take(MIX_SIZE - 1).forEach { song ->
            TrackRow(
                title = song.title,
                subtitle = song.subtitle(),
                artwork = song.thumbnail,
                highlighted = song.id == currentSongId,
                onLongClick = { actions.onItemLongClick(song) },
                onClick = { actions.onItemClick(song) },
            )
        }
    }
}

@Composable
private fun ShelfRow(
    items: List<YTItem>,
    currentSongId: String?,
    actions: DeMusicHomeActions,
) {
    LazyRow(contentPadding = PaddingValues(horizontal = Edge), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        items(items) { item ->
            val round = item is ArtistItem
            Column(
                Modifier
                    .width(148.dp)
                    .combinedClickable(onClick = { actions.onItemClick(item) }, onLongClick = { actions.onItemLongClick(item) }),
                horizontalAlignment = if (round) Alignment.CenterHorizontally else Alignment.Start,
            ) {
                Cover(item.thumbnail, Modifier.size(148.dp), corner = if (round) 74.dp else 20.dp)
                Text(
                    item.title,
                    color = if (item.id == currentSongId) MaterialTheme.colorScheme.primary else DeMusicColors.Text,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 8.dp),
                )
                Text(item.subtitle(), color = DeMusicColors.TextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun MoodRow(
    items: List<YTItem>,
    onClick: (YTItem) -> Unit,
) {
    LazyRow(contentPadding = PaddingValues(horizontal = Edge), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(items.chunked(2)) { pair ->
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { mood ->
                    Box(
                        Modifier.width(156.dp).height(58.dp).glassPanel(RoundedCornerShape(16.dp)).clickable { onClick(mood) },
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(mood.title, color = DeMusicColors.Text, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 2, modifier = Modifier.padding(horizontal = 14.dp))
                    }
                }
            }
        }
    }
}

private fun YTItem.subtitle(): String =
    when (this) {
        is SongItem -> artists.joinToString { it.name }
        is AlbumItem -> artists.joinToString { it.name }
        is PlaylistItem -> author.orEmpty()
        is PodcastItem -> author.orEmpty()
        is EpisodeItem -> author?.name.orEmpty()
        is BrowseItem -> subtitle.orEmpty()
        is ArtistItem -> ""
    }
