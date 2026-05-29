package com.streamflow.analytics.domain

import com.streamflow.analytics.core.VideoId
import javax.inject.Inject

/**
 * Ось ПРАВИЛЬНИЙ приклад UseCase.
 *
 * Цей UseCase має бізнес-логіку:
 *  1. Перевіряє чи у користувача активна підписка
 *  2. Резолвить URL для відтворення з урахуванням якості і регіону
 *  3. Оновлює "continue watching" список
 *  4. І ВЖЕ ПІСЛЯ всього цього — трекає бізнес-подію (відтворення почалось)
 *
 * Аналітика тут — побічний ефект бізнес-логіки, а не сама бізнес-логіка.
 */
class PlayVideoUseCase @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository,
    private val videoRepository: VideoRepository,
    private val continueWatchingRepository: ContinueWatchingRepository,
    private val analytics: Analytics
) {
    suspend operator fun invoke(
        videoId: VideoId,
        source: com.streamflow.analytics.core.ContentSource
    ): PlayResult {
        // === Реальна бізнес-логіка ===
        val subscription = subscriptionRepository.current()
        if (!subscription.isActive) {
            return PlayResult.RequiresSubscription
        }

        val playbackInfo = videoRepository.resolvePlayback(videoId)
            ?: return PlayResult.NotAvailable

        continueWatchingRepository.upsert(videoId, positionMs = 0)

        // === Аналітика як побічний ефект бізнес-результату ===
        analytics.track(
            AnalyticsEvent.VideoPlayStarted(
                videoId = videoId,
                source = source,
                quality = playbackInfo.quality
            )
        )

        return PlayResult.Ready(playbackInfo)
    }
}

// Заглушки інтерфейсів для прикладу
sealed interface PlayResult {
    data object RequiresSubscription : PlayResult
    data object NotAvailable : PlayResult
    data class Ready(val info: PlaybackInfo) : PlayResult
}

interface SubscriptionRepository {
    suspend fun current(): Subscription
}
data class Subscription(val isActive: Boolean)

interface VideoRepository {
    suspend fun resolvePlayback(videoId: VideoId): PlaybackInfo?
}
data class PlaybackInfo(
    val streamUrl: String,
    val quality: com.streamflow.analytics.core.PlaybackQuality
)

interface ContinueWatchingRepository {
    suspend fun upsert(videoId: VideoId, positionMs: Long)
}
