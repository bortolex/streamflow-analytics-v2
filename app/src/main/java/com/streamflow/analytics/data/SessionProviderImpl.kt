package com.streamflow.analytics.data

import com.streamflow.analytics.domain.SessionProvider
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionProviderImpl @Inject constructor() : SessionProvider {
    private val sessionId = UUID.randomUUID().toString()
    override fun currentSessionId(): String = sessionId
}
