package com.streamflow.analytics.domain

interface UserProvider {
    fun currentUserId(): String?
}
