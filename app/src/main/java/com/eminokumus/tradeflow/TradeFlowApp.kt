package com.eminokumus.tradeflow

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application entry point.
 *
 * [@HiltAndroidApp] triggers Hilt's code generation, creating the app-wide
 * [SingletonComponent] that hosts every `@Singleton` dependency (Room DB, OkHttp,
 * Retrofit, repositories, the network event bus). It must be declared via
 * `android:name` in the manifest for injection to work anywhere else.
 */
@HiltAndroidApp
class TradeFlowApp : Application()
