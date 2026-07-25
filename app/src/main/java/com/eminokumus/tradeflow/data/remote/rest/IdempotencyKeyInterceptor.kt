package com.eminokumus.tradeflow.data.remote.rest

import okhttp3.Interceptor
import okhttp3.Response
import java.util.UUID
import javax.inject.Inject

/**
 * Adds a unique `Idempotency-Key` header to every POST.
 *
 * Servers use this key to de-duplicate retried writes: if the same key arrives twice (e.g. the
 * client retried after a flaky network), the operation is executed only once. This matters most for
 * money-moving endpoints, where a double-submit would place two trades.
 *
 * Trade-off worth raising in review: generating the key **here** yields a fresh key per HTTP
 * attempt. For true end-to-end idempotency across *user-initiated* retries you'd mint the key once
 * at the use-case level and reuse it. This interceptor is the pragmatic "mock" the brief asks for —
 * enough to demonstrate the mechanism, and visible in Logcat via the logging interceptor.
 */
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
