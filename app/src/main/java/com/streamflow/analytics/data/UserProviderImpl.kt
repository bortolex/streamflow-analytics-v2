package com.streamflow.analytics.data

import com.streamflow.analytics.domain.UserProvider
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserProviderImpl @Inject constructor() : UserProvider {
    private var userId: String? = null
    override fun currentUserId(): String? = userId
    fun setUserId(id: String?) { userId = id }
}
