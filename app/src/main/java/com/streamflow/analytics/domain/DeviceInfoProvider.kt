package com.streamflow.analytics.domain

interface DeviceInfoProvider {
    val appVersion: String
    val osVersion: String
    val deviceModel: String
    val locale: String
    val networkType: String
}
