package com.streamflow.analytics.domain

interface Clock {
    fun nowMs(): Long
}
