package com.example.moodmap.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moodmap.core.time.MoodmapDateTime
import com.example.moodmap.core.util.DefaultDispatcher
import com.example.moodmap.core.util.TimeProvider
import com.example.moodmap.data.repository.MoodLogRepository
import com.example.moodmap.domain.analysis.MoodAnalytics
import com.example.moodmap.feature.log.MoodLogUiMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class HomeViewModel @Inject constructor(
    moodLogRepository: MoodLogRepository,
    private val moodAnalytics: MoodAnalytics,
    private val timeProvider: TimeProvider,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher,
) : ViewModel() {
    private val selectedTag = MutableStateFlow<String?>(null)
    private val zoneId = ZoneId.systemDefault()

    val uiState: StateFlow<HomeUiState> = combine(
        moodLogRepository.observeAllMoodLogs(),
        moodLogRepository.observeAllTags(),
        selectedTag,
    ) { logs, tags, tagFilter ->
        val filteredLogs = MoodLogUiMapper.filterLogs(logs, tagFilter)
        HomeUiState(
            dayGroups = MoodLogUiMapper.buildDayGroups(logs, tagFilter),
            weeklySummary = moodAnalytics.weeklySummary(
                logs = logs,
                today = MoodmapDateTime.localDate(timeProvider.nowEpochMillis(), zoneId),
                zoneId = zoneId,
            ),
            availableTags = MoodLogUiMapper.availableTags(logs, tags),
            selectedTag = tagFilter,
            isLoading = false,
            isEmpty = logs.isEmpty(),
            isFilterEmpty = logs.isNotEmpty() && filteredLogs.isEmpty(),
        )
    }
        .flowOn(defaultDispatcher)
        .catch {
            emit(
                HomeUiState(
                    isLoading = false,
                    errorMessage = "記録の読み込みに失敗しました",
                ),
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState(),
        )

    fun selectTag(tagName: String?) {
        selectedTag.value = tagName
    }
}
