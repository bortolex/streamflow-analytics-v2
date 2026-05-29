package com.streamflow.analytics.data

import android.util.Log
import com.streamflow.analytics.domain.AnalyticsEvent
import com.streamflow.analytics.domain.AnalyticsProvider
import com.streamflow.analytics.domain.EnrichedAnalyticsEvent
import javax.inject.Inject

class LoggingAnalyticsProvider @Inject constructor() : AnalyticsProvider {

    override fun accepts(event: AnalyticsEvent): Boolean = true

    override suspend fun track(event: EnrichedAnalyticsEvent) {
        Log.d(TAG, "track | ${event.event.name} | user=${event.userId} | session=${event.sessionId.take(8)} | extras=${event.extras}")
    }

    override suspend fun identify(userId: String?) {
        Log.d(TAG, "identify | userId=$userId")
    }

    override suspend fun flush() {
        Log.d(TAG, "flush")
    }

    private companion object {
        const val TAG = "Analytics"
    }
}
