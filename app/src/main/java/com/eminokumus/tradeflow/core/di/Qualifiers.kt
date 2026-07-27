package com.eminokumus.tradeflow.core.di

import javax.inject.Qualifier

/** Qualifies the (mock) order-execution endpoint URL, sourced from `BuildConfig.EXECUTION_URL`. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ExecutionUrl

/** Qualifies the application-lifetime [kotlinx.coroutines.CoroutineScope] for work that must outlive any single ViewModel. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope
