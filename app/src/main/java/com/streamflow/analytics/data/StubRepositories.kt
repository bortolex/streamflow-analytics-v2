package com.streamflow.analytics.data

import com.streamflow.analytics.core.PlaybackQuality
import com.streamflow.analytics.core.VideoId
import com.streamflow.analytics.domain.ContinueWatchingRepository
import com.streamflow.analytics.domain.PlaybackInfo
import com.streamflow.analytics.domain.Subscription
import com.streamflow.analytics.domain.SubscriptionRepository
import com.streamflow.analytics.domain.VideoRepository
import javax.inject.Inject

class StubSubscriptionRepository @Inject constructor() : SubscriptionRepository {
    override suspend fun current() = Subscription(isActive = true)
}

class StubVideoRepository @Inject constructor() : VideoRepository {
    override suspend fun resolvePlayback(videoId: VideoId) = PlaybackInfo(
        streamUrl = "https://stream.example.com/${videoId.value}/manifest.m3u8",
        quality = PlaybackQuality.HD
    )
}

class StubContinueWatchingRepository @Inject constructor() : ContinueWatchingRepository {
    override suspend fun upsert(videoId: VideoId, positionMs: Long) = Unit
}
