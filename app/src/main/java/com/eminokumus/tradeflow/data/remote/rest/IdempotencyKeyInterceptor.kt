package com.eminokumus.tradeflow.data.remote.rest

import okhttp3.Interceptor
import okhttp3.Response
import java.util.UUID
import javax.inject.Inject

/** Adds a unique `Idempotency-Key` header to every POST. */
class IdempotencyKeyInterceptor @Inject constructor() : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val shouldAdd = request.method.equals("POST", ignoreCase = true) &&
            request.header(HEADER) == null
        val finalRequest = if (shouldAdd) {
            request.newBuilder()
                .header(HEADER, UUID.randomUUID().toString())
                .build()
        } else {
            request
        }
        return chain.proceed(finalRequest)
    }

    companion object {
        const val HEADER = "Idempotency-Key"
    }
}
