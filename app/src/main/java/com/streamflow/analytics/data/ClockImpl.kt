package com.streamflow.analytics.data

import com.streamflow.analytics.domain.Clock
import javax.inject.Inject

class ClockImpl @Inject constructor() : Clock {
    override fun nowMs(): Long = System.currentTimeMillis()
}
