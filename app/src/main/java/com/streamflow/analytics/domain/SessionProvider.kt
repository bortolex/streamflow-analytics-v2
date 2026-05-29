package com.streamflow.analytics.domain

interface SessionProvider {
    fun currentSessionId(): String
}
