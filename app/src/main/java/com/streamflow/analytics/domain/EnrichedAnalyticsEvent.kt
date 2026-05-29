package com.streamflow.analytics.domain

data class EnrichedAnalyticsEvent(
    val event: AnalyticsEvent,
    val userId: String?,
    val sessionId: String,
    val timestampMs: Long,
    val appVersion: String,
    val osVersion: String,
    val deviceModel: String,
    val locale: String,
    val networkType: String,
    val extras: Map<String, Any?>
)
