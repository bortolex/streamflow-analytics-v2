package com.streamflow.analytics.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import com.streamflow.analytics.domain.DeviceInfoProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject

class DeviceInfoProviderImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : DeviceInfoProvider {

    override val appVersion: String by lazy {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "unknown"
        }.getOrDefault("unknown")
    }
    override val osVersion: String = Build.VERSION.RELEASE
    override val deviceModel: String = "${Build.MANUFACTURER} ${Build.MODEL}"
    override val locale: String = Locale.getDefault().toLanguageTag()
    override val networkType: String
        get() {
            val cm = context.getSystemService(ConnectivityManager::class.java)
            val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return "none"
            return when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "wifi"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "cellular"
                else -> "other"
            }
        }
}
