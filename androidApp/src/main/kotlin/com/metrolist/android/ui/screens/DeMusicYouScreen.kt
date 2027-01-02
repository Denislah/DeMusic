package com.metrolist.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.metrolist.android.LocalPlayerConnection
import com.metrolist.android.data.HistoryEntry
import com.metrolist.android.ui.demusic.Cover
import com.metrolist.android.ui.demusic.DAILY_GOAL_MINUTES
import com.metrolist.android.ui.demusic.DeMusicAccent
import com.metrolist.android.ui.demusic.DeMusicColors
import com.metrolist.android.ui.demusic.DeMusicHeader
import com.metrolist.android.ui.demusic.ListeningViewModel
import com.metrolist.android.ui.demusic.ProgressRing
import com.metrolist.android.ui.demusic.SectionHeader
import com.metrolist.android.ui.demusic.TrackRow
import com.metrolist.android.ui.demusic.WeekBars
import com.metrolist.android.ui.demusic.ambientBackground
import com.metrolist.android.ui.demusic.glassPanel
import com.metrolist.android.ui.theme.LocalArtworkTint
import com.metrolist.android.ui.utils.playSong
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.dm_accent
import com.metrolist.shared.generated.resources.dm_listener
import com.metrolist.shared.generated.resources.dm_listening_today
import com.metrolist.shared.generated.resources.dm_minutes
import com.metrolist.shared.generated.resources.dm_peak_hour
import com.metrolist.shared.generated.resources.dm_start_streak
import com.metrolist.shared.generated.resources.dm_streak
import com.metrolist.shared.generated.resources.dm_today_goal
import com.metrolist.shared.generated.resources.dm_top_song
import com.metrolist.shared.generated.resources.dm_you
import com.metrolist.shared.generated.resources.dm_your_space
import com.metrolist.shared.generated.resources.dm_your_week
import com.metrolist.shared.generated.resources.history
import com.metrolist.shared.generated.resources.listen_together
import com.metrolist.shared.generated.resources.recap
import com.metrolist.shared.generated.resources.recently_played
import com.metrolist.shared.generated.resources.recognize_music
import com.metrolist.shared.generated.resources.see_all
import com.metrolist.shared.generated.resources.settings
import com.metrolist.shared.generated.resources.statistics
import com.metrolist.shared.model.ArtistTiny
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.icons.DeMusicIcons
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.parseThemeSeedColor
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import java.util.Locale

private val Edge = 20.dp
private const val RECENT_ROWS = 5

class DeMusicYouActions(
    val onHistory: () -> Unit,
    val onStatistics: () -> Unit,
    val onRecap: () -> Unit,
    val onListenTogether: () -> Unit,
    val onRecognize: () -> Unit,
    val onSettings: () -> Unit,
)

/** The listener's own page: account, listening time, streak, the week, recent plays and shortcuts. */
@Composable
fun DeMusicYouScreen(
    accountName: String,
    accountButton: @Composable (Modifier) -> Unit,
    actions: DeMusicYouActions,
    bottomInset: Dp,
    viewModel: ListeningViewModel = koinViewModel(),
) {
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refresh() }
    val playerConnection = LocalPlayerConnection.current
    val scope = rememberCoroutineScope()
    val play: (HistoryEntry) -> Unit = { playSong(it.toSongItem(), playerConnection, scope) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().ambientBackground(LocalArtworkTint.current),
        contentPadding =
            PaddingValues(
                top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 12.dp,
                bottom = bottomInset + 24.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            DeMusicHeader(
                eyebrow = accountName.ifBlank { stringResource(Res.string.dm_listener) },
                title = stringResource(Res.string.dm_you),
                modifier = Modifier.padding(horizontal = Edge),
            ) { accountButton(Modifier.size(48.dp).glassPanel(CircleShape)) }
        }

        item {
            Column(
                Modifier.padding(horizontal = Edge).fillMaxWidth().glassPanel(RoundedCornerShape(28.dp)).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                ProgressRing(stats.todayMinutes.toFloat() / DAILY_GOAL_MINUTES, Modifier.size(188.dp), stroke = 14.dp) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            stats.todayMinutes.toString(),
                            color = DeMusicColors.Text,
                            fontSize = 52.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-2).sp,
                        )
                        Text(stringResource(Res.string.dm_listening_today), color = DeMusicColors.TextSecondary, fontSize = 12.sp)
                    }
                }
                Text(
                    stringResource(Res.string.dm_today_goal, stats.todayMinutes, DAILY_GOAL_MINUTES),
                    color = DeMusicColors.TextSecondary,
                    fontSize = 13.sp,
                )
                Row(
                    Modifier.glassPanel(CircleShape, DeMusicColors.PanelStrong).padding(16.dp, 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(DeMusicIcons.Fire, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(
                        if (stats.streakDays > 0) {
                            pluralStringResource(Res.plurals.dm_streak, stats.streakDays, stats.streakDays)
                        } else {
                            stringResource(Res.string.dm_start_streak)
                        },
                        color = DeMusicColors.Text,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        item {
            Column(
                Modifier.padding(horizontal = Edge).fillMaxWidth().glassPanel(RoundedCornerShape(24.dp)).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(Res.string.dm_your_week),
                        color = DeMusicColors.Text,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    Text(stringResource(Res.string.dm_minutes, stats.weekTotal), color = DeMusicColors.TextSecondary, fontSize = 13.sp)
                }
                WeekBars(stats.weekMinutes, stats.weekLabels)
            }
        }

        val top = stats.topSong
        val peak = stats.peakHour
        if (top != null || peak != null) {
            item {
                Row(Modifier.padding(horizontal = Edge), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (peak != null) {
                        Column(
                            Modifier.weight(1f).height(112.dp).glassPanel(RoundedCornerShape(24.dp)).padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Icon(DeMusicIcons.Clock, null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text(
                                    String.format(Locale.getDefault(), "%02d:00", peak),
                                    color = DeMusicColors.Text,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(stringResource(Res.string.dm_peak_hour), color = DeMusicColors.TextSecondary, fontSize = 12.sp)
                            }
                        }
                    }
                    if (top != null) {
                        Row(
                            Modifier
                                .weight(1.4f)
                                .height(112.dp)
                                .glassPanel(RoundedCornerShape(24.dp))
                                .clickable { play(top) }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Cover(top.thumbnailUrl, Modifier.size(64.dp))
                            Column(Modifier.padding(start = 12.dp)) {
                                Text(stringResource(Res.string.dm_top_song), color = DeMusicColors.TextSecondary, fontSize = 11.sp, maxLines = 2)
                                Text(top.title, color = DeMusicColors.Text, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        item { SectionHeader(stringResource(Res.string.dm_your_space), Modifier.padding(horizontal = Edge)) }
        item {
            val tiles =
                listOf(
                    Triple(MetrolistIcons.Outlined.History, stringResource(Res.string.history), actions.onHistory),
                    Triple(MetrolistIcons.Outlined.BarChart, stringResource(Res.string.statistics), actions.onStatistics),
                    Triple(DeMusicIcons.Fire, stringResource(Res.string.recap), actions.onRecap),
                    Triple(MetrolistIcons.Outlined.Group, stringResource(Res.string.listen_together), actions.onListenTogether),
                    Triple(MetrolistIcons.Rounded.Mic, stringResource(Res.string.recognize_music), actions.onRecognize),
                    Triple(MetrolistIcons.Outlined.Settings, stringResource(Res.string.settings), actions.onSettings),
                )
            Column(Modifier.padding(horizontal = Edge), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                tiles.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { (icon, label, action) -> Shortcut(icon, label, Modifier.weight(1f), action) }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        item { AccentPicker() }

        if (stats.recent.isNotEmpty()) {
            item {
                SectionHeader(
                    stringResource(Res.string.recently_played),
                    Modifier.padding(start = Edge, end = Edge - 10.dp),
                    action = stringResource(Res.string.see_all),
                    onAction = actions.onHistory,
                )
            }
            items(stats.recent.take(RECENT_ROWS), key = { it.id }) { entry ->
                TrackRow(
                    title = entry.title,
                    subtitle = entry.artists,
                    artwork = entry.thumbnailUrl,
                    modifier = Modifier.padding(horizontal = Edge - 8.dp),
                    onClick = { play(entry) },
                )
            }
        }
    }
}

@Composable
private fun Shortcut(
    icon: ImageVector,
    label: String,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Row(
        modifier.height(64.dp).glassPanel(RoundedCornerShape(20.dp)).clickable(role = Role.Button, onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp)) }
        Text(
            label,
            color = DeMusicColors.Text,
            fontSize = 13.sp,
            lineHeight = 17.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 12.dp),
        )
    }
}

@Composable
private fun AccentPicker() {
    val stored = Settings.shared.selectedThemeColor
    val selected = if (stored != 0L) parseThemeSeedColor(stored) else DeMusicAccent.BLUE.color
    Row(
        Modifier.padding(horizontal = Edge).fillMaxWidth().glassPanel(RoundedCornerShape(24.dp)).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            stringResource(Res.string.dm_accent),
            color = DeMusicColors.Text,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
        DeMusicAccent.entries.forEach { accent ->
            val active = accent.color.toArgb() == selected.toArgb()
            Box(
                Modifier
                    .size(32.dp)
                    .border(2.dp, if (active) Color.White else Color.Transparent, CircleShape)
                    .padding(4.dp)
                    .clip(CircleShape)
                    .background(accent.color)
                    .clickable(role = Role.RadioButton) { Settings.shared.selectedThemeColor = accent.color.value.toLong() },
            )
        }
    }
}

private fun HistoryEntry.toSongItem() =
    SongItem(
        id = songId,
        title = title,
        thumbnail = thumbnailUrl,
        artists = listOf(ArtistTiny(id = null, name = artists)),
        album = null,
    )
