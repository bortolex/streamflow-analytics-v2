package com.streamflow.analytics.di

import com.streamflow.analytics.data.StubContinueWatchingRepository
import com.streamflow.analytics.data.StubSubscriptionRepository
import com.streamflow.analytics.data.StubVideoRepository
import com.streamflow.analytics.domain.ContinueWatchingRepository
import com.streamflow.analytics.domain.SubscriptionRepository
import com.streamflow.analytics.domain.VideoRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindSubscriptionRepository(impl: StubSubscriptionRepository): SubscriptionRepository

    @Binds
    abstract fun bindVideoRepository(impl: StubVideoRepository): VideoRepository

    @Binds
    abstract fun bindContinueWatchingRepository(impl: StubContinueWatchingRepository): ContinueWatchingRepository
}
