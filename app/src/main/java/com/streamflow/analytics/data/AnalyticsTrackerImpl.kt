package com.streamflow.analytics.data

import com.streamflow.analytics.domain.Analytics
import com.streamflow.analytics.domain.AnalyticsEvent
import com.streamflow.analytics.domain.AnalyticsProvider
import com.streamflow.analytics.domain.Clock
import com.streamflow.analytics.domain.DeviceInfoProvider
import com.streamflow.analytics.domain.EnrichedAnalyticsEvent
import com.streamflow.analytics.domain.SessionProvider
import com.streamflow.analytics.domain.UserProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import kotlinx.coroutines.supervisorScope

/**
 * Реалізація інтерфейсу Analytics.
 *
 * Тут зібрано все що раніше було в TrackEventUseCase + AnalyticsTracker:
 *  - Enrichment подій контекстом
 *  - Fan-out до кількох провайдерів
 *  - Управління чергою і паралелізмом
 *
 * Це коректне місце для всієї цієї логіки — data шар реалізує контракт
 * з domain шару. Жодних "fake use cases" не потрібно.
 */
class AnalyticsTrackerImpl(
    private val providers: List<AnalyticsProvider>,
    private val sessionProvider: SessionProvider,
    private val userProvider: UserProvider,
    private val deviceInfoProvider: DeviceInfoProvider,
    private val clock: Clock,
    private val ioDispatcher: CoroutineDispatcher,
    private val errorLogger: (Throwable, AnalyticsProvider) -> Unit = { _, _ -> },
    bufferCapacity: Int = 256
) : Analytics {

    private val scope = CoroutineScope(SupervisorJob() + ioDispatcher)
    private val channel = Channel<EnrichedAnalyticsEvent>(capacity = bufferCapacity)

    init {
        scope.launch {
            channel.consumeAsFlow().collect { enriched -> fanOut(enriched) }
        }
    }

    override fun track(event: AnalyticsEvent, extras: Map<String, Any?>) {
        val enriched = enrich(event, extras)
        channel.trySend(enriched)
    }

    override suspend fun identify(userId: String?) = supervisorScope {
        providers.forEach { provider ->
            launch {
                runCatching { provider.identify(userId) }
                    .onFailure { errorLogger(it, provider) }
            }
        }
    }

    override suspend fun flush() = supervisorScope {
        providers.forEach { provider ->
            launch {
                runCatching { provider.flush() }
                    .onFailure { errorLogger(it, provider) }
            }
        }
    }

    /** Збагачення — приватна деталь реалізації, не потребує окремого класу. */
    private fun enrich(
        event: AnalyticsEvent,
        extras: Map<String, Any?>
    ): EnrichedAnalyticsEvent = EnrichedAnalyticsEvent(
        event = event,
        userId = userProvider.currentUserId(),
        sessionId = sessionProvider.currentSessionId(),
        timestampMs = clock.nowMs(),
        appVersion = deviceInfoProvider.appVersion,
        osVersion = deviceInfoProvider.osVersion,
        deviceModel = deviceInfoProvider.deviceModel,
        locale = deviceInfoProvider.locale,
        networkType = deviceInfoProvider.networkType,
        extras = extras
    )

    private suspend fun fanOut(enriched: EnrichedAnalyticsEvent) = supervisorScope {
        providers.filter { it.accepts(enriched.event) }.forEach { provider ->
            launch {
                runCatching { provider.track(enriched) }
                    .onFailure { errorLogger(it, provider) }
            }
        }
    }
}
