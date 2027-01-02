package com.metrolist.android.ui.demusic

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metrolist.android.data.HistoryEntry
import com.metrolist.android.data.PlayHistoryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

const val DAILY_GOAL_MINUTES = 30
private const val STREAK_DAY_MINUTES = 10
private const val HISTORY_LIMIT = 4000
private const val WEEK = 7
private const val PEAK_WINDOW_DAYS = 28

@Immutable
data class ListeningStats(
    val todayMinutes: Int = 0,
    val streakDays: Int = 0,
    val weekMinutes: List<Int> = List(WEEK) { 0 },
    val weekLabels: List<String> = emptyList(),
    val peakHour: Int? = null,
    val topSong: HistoryEntry? = null,
    val recent: List<HistoryEntry> = emptyList(),
) {
    val weekTotal: Int get() = weekMinutes.sum()
}

class ListeningViewModel(
    private val repository: PlayHistoryRepository,
) : ViewModel() {
    private val mutableStats = MutableStateFlow(ListeningStats())
    val stats = mutableStats.asStateFlow()

    fun refresh() {
        viewModelScope.launch {
            val history = repository.getRecentHistory(HISTORY_LIMIT)
            mutableStats.value = withContext(Dispatchers.Default) { listeningStats(history, System.currentTimeMillis()) }
        }
    }
}

private fun listeningStats(
    history: List<HistoryEntry>,
    now: Long,
): ListeningStats {
    val calendar = Calendar.getInstance()

    // Days counted back from today in local time: 0 is today.
    fun startOfDay(daysAgo: Int): Long {
        calendar.timeInMillis = now
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        calendar.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return calendar.timeInMillis
    }
    val oldest = history.minOfOrNull { it.playedAt } ?: now
    val dayStarts = mutableListOf(startOfDay(0))
    while (dayStarts.last() > oldest) dayStarts += startOfDay(dayStarts.size)

    val millis = LongArray(dayStarts.size)
    val hours = LongArray(24)
    val weekSongs = HashMap<String, Long>()
    val weekStart = startOfDay(WEEK - 1)
    val peakStart = startOfDay(PEAK_WINDOW_DAYS - 1)
    for (entry in history) {
        val played = entry.playTimeMs ?: continue
        val day = dayStarts.indexOfFirst { entry.playedAt >= it }
        if (day >= 0) millis[day] += played
        if (entry.playedAt >= peakStart) {
            calendar.timeInMillis = entry.playedAt
            hours[calendar.get(Calendar.HOUR_OF_DAY)] += played
        }
        if (entry.playedAt >= weekStart) weekSongs[entry.songId] = (weekSongs[entry.songId] ?: 0L) + played
    }

    fun minutes(day: Int) = ((millis.getOrNull(day) ?: 0L) / 60_000L).toInt()

    // Today still counts towards the streak while it is short of the minimum.
    var day = if (minutes(0) >= STREAK_DAY_MINUTES) 0 else 1
    var streak = 0
    while (minutes(day) >= STREAK_DAY_MINUTES) {
        streak++
        day++
    }
    val weekday = SimpleDateFormat("EEEEE", Locale.getDefault())
    val topId = weekSongs.maxByOrNull { it.value }?.key
    return ListeningStats(
        todayMinutes = minutes(0),
        streakDays = streak,
        weekMinutes = (WEEK - 1 downTo 0).map(::minutes),
        weekLabels = (WEEK - 1 downTo 0).map { weekday.format(Date(startOfDay(it))) },
        peakHour = hours.indices.maxByOrNull { hours[it] }?.takeIf { hours[it] > 0L },
        topSong = history.firstOrNull { it.songId == topId },
        recent = history.distinctBy { it.songId }.take(20),
    )
}
