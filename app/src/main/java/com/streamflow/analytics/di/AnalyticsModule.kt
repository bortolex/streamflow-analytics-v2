package com.streamflow.analytics.di

import com.streamflow.analytics.data.AnalyticsTrackerImpl
import com.streamflow.analytics.data.ClockImpl
import com.streamflow.analytics.data.DeviceInfoProviderImpl
import com.streamflow.analytics.data.LoggingAnalyticsProvider
import com.streamflow.analytics.data.SessionProviderImpl
import com.streamflow.analytics.data.UserProviderImpl
import com.streamflow.analytics.domain.Analytics
import com.streamflow.analytics.domain.Clock
import com.streamflow.analytics.domain.DeviceInfoProvider
import com.streamflow.analytics.domain.SessionProvider
import com.streamflow.analytics.domain.UserProvider
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AnalyticsModule {

    @Binds @Singleton
    abstract fun bindSessionProvider(impl: SessionProviderImpl): SessionProvider

    @Binds @Singleton
    abstract fun bindUserProvider(impl: UserProviderImpl): UserProvider

    @Binds
    abstract fun bindDeviceInfoProvider(impl: DeviceInfoProviderImpl): DeviceInfoProvider

    @Binds
    abstract fun bindClock(impl: ClockImpl): Clock

    companion object {
        @Provides @Singleton
        fun provideAnalytics(
            loggingProvider: LoggingAnalyticsProvider,
            sessionProvider: SessionProvider,
            userProvider: UserProvider,
            deviceInfoProvider: DeviceInfoProvider,
            clock: Clock
        ): Analytics = AnalyticsTrackerImpl(
            providers = listOf(loggingProvider),
            sessionProvider = sessionProvider,
            userProvider = userProvider,
            deviceInfoProvider = deviceInfoProvider,
            clock = clock,
            ioDispatcher = Dispatchers.IO
        )
    }
}
