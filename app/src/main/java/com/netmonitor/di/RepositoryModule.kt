package com.netmonitor.di

import com.netmonitor.data.repository.LimitRepositoryImpl
import com.netmonitor.data.repository.SpeedRepositoryImpl
import com.netmonitor.data.repository.UsageRepositoryImpl
import com.netmonitor.domain.repository.LimitRepository
import com.netmonitor.domain.repository.SpeedRepository
import com.netmonitor.domain.repository.UsageRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindSpeedRepository(impl: SpeedRepositoryImpl): SpeedRepository

    @Binds
    @Singleton
    abstract fun bindUsageRepository(impl: UsageRepositoryImpl): UsageRepository

    @Binds
    @Singleton
    abstract fun bindLimitRepository(impl: LimitRepositoryImpl): LimitRepository
}
