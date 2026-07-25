package com.eminokumus.tradeflow.core.di

import javax.inject.Qualifier

/**
 * Qualifies the (mock) order-execution endpoint URL, sourced from `BuildConfig.EXECUTION_URL`.
 *
 * A typed [@Qualifier] rather than a stringly-typed `@Named("...")`: the compiler catches typos and
 * the injection site reads as intent (`@ExecutionUrl url: String`), not a magic string.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ExecutionUrl
