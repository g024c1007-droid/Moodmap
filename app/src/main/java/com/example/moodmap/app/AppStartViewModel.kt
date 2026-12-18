package com.example.moodmap.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moodmap.data.repository.AppSettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class AppStartViewModel @Inject constructor(
    appSettingsRepository: AppSettingsRepository,
) : ViewModel() {
    val onboardingCompleted: StateFlow<Boolean> =
        appSettingsRepository.onboardingCompleted.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = false,
        )
}
