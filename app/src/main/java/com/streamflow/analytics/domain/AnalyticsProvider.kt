package com.streamflow.analytics.domain

interface AnalyticsProvider {
    fun accepts(event: AnalyticsEvent): Boolean = true
    suspend fun track(event: EnrichedAnalyticsEvent)
    suspend fun identify(userId: String?) {}
    suspend fun flush() {}
}
