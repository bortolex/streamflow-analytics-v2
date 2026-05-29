package com.streamflow.analytics.domain

import com.streamflow.analytics.core.ContentSource
import com.streamflow.analytics.core.PlaybackQuality
import com.streamflow.analytics.core.Screen
import com.streamflow.analytics.core.VideoId

sealed class AnalyticsEvent(val name: String) {
    data class ScreenViewed(val screen: Screen) : AnalyticsEvent("screen_viewed")
    data class PlayButtonClicked(val videoId: VideoId, val source: ContentSource) : AnalyticsEvent("play_button_clicked")
    data class VideoPlayStarted(val videoId: VideoId, val source: ContentSource, val quality: PlaybackQuality) : AnalyticsEvent("video_play_started")
}
