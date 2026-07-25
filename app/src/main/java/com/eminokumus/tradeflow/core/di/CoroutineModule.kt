package com.eminokumus.tradeflow.core.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

/**
 * Provides an application-lifetime [CoroutineScope] for work that must outlive any single ViewModel —
 * here, the shared WebSocket price stream (`shareIn`).
 *
 * - [SupervisorJob] so one failing child can't tear down the whole scope.
 * - [Dispatchers.Default] because the shared pipeline's work is CPU-bound (accumulating/mapping
 *   snapshots); the socket I/O itself runs on OkHttp's own threads.
 */
@Module
@InstallIn(SingletonComponent::class)
object CoroutineModule {

    @Provides
    @Singleton
    @ApplicationScope
    fun provideApplicationScope(): CoroutineScope =
        CoroutineScope(SupervisorJob() + Dispatchers.Default)
}
