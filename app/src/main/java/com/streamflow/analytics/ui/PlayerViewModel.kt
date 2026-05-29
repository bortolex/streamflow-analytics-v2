package com.streamflow.analytics.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.streamflow.analytics.core.ContentSource
import com.streamflow.analytics.core.Screen
import com.streamflow.analytics.core.VideoId
import com.streamflow.analytics.domain.Analytics
import com.streamflow.analytics.domain.AnalyticsEvent
import com.streamflow.analytics.domain.PlayResult
import com.streamflow.analytics.domain.PlayVideoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel залежить від ДВОХ речей:
 *  1. UseCase для бізнес-логіки (відтворити відео)
 *  2. Analytics для трекінгу UI-подій
 *
 * Це і є та межа яку ти інтуїтивно відчуваєш.
 *
 * Правила:
 *  - UI-події (screen view, click) -> ViewModel будує AnalyticsEvent
 *    і викликає analytics.track напряму
 *  - Бізнес-результати (плейбек реально стартував) -> цим займається UseCase
 */
@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playVideoUseCase: PlayVideoUseCase,
    private val analytics: Analytics
) : ViewModel() {

    private val _state = MutableStateFlow<PlayerUiState>(PlayerUiState.Idle)
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    init {
        // UI-подія — будуємо тут, бо ViewModel знає який це екран
        analytics.track(AnalyticsEvent.ScreenViewed(Screen.PLAYER))
    }

    fun onPlayClicked(videoId: VideoId, source: ContentSource) {
        // Трекаємо НАМІР (UI-подію)
        analytics.track(
            AnalyticsEvent.PlayButtonClicked(videoId, source)
        )

        _state.value = PlayerUiState.Loading
        viewModelScope.launch {
            // А бізнес-логіка вирішує — стартував плейбек чи ні.
            // Подію VideoPlayStarted трекає сам UseCase після успіху.
            _state.value = when (val result = playVideoUseCase(videoId, source)) {
                is PlayResult.Ready -> PlayerUiState.Playing(result.info.streamUrl)
                is PlayResult.RequiresSubscription -> PlayerUiState.RequiresSubscription
                is PlayResult.NotAvailable -> PlayerUiState.NotAvailable
            }
        }
    }
}
