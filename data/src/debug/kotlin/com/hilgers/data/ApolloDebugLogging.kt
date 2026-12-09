package com.hilgers.data

import android.util.Log
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.api.Query
import com.apollographql.apollo.api.http.ByteStringHttpBody
import com.apollographql.apollo.api.http.HttpRequest
import com.apollographql.apollo.api.http.HttpResponse
import com.apollographql.apollo.network.http.HttpInterceptor
import com.apollographql.apollo.network.http.HttpInterceptorChain
import com.apollographql.cache.normalized.cacheInfo
import java.util.logging.Logger
import okio.Buffer

internal fun ApolloClient.Builder.withApolloDebugLogging(): ApolloClient.Builder =
    addHttpInterceptor(ApolloDebugLoggingInterceptor)

private const val TAG = "ApolloGraphQL"
private val cacheLogger = Logger.getLogger(TAG)

internal fun logApolloCacheResult(source: String, response: ApolloResponse<*>) {
    val exception = response.exception ?: response.cacheInfo?.cacheMissException
    cacheLogger.info(
        "Cache $source ${response.operation.name()} data=${response.data.hashCode()}, errors=${response.errors}, exception=$exception",
    )
}

internal fun logApolloCacheRemoval(query: Query<*>) {
    cacheLogger.info("Cache clear ${query.name()}")
}

private object ApolloDebugLoggingInterceptor : HttpInterceptor {
    override suspend fun intercept(
        request: HttpRequest,
        chain: HttpInterceptorChain,
    ): HttpResponse {
        Log.d(TAG, "-------------------------------")
        val loggedRequest = request.body?.let { body ->
            val buffer = Buffer()
            body.writeTo(buffer)
            val bytes = buffer.readByteString()
            Log.d(TAG, "Request: ${bytes.utf8()}")
            request.newBuilder()
                .body(ByteStringHttpBody(body.contentType, bytes))
                .build()
        } ?: request

        val response = chain.proceed(loggedRequest)
        Log.d(TAG, "HTTP ${response.statusCode}:")
        response.body?.let { Log.d(TAG, "Response: ${it.peek().readUtf8()}") }
        Log.d(TAG, "-------------------------------")
        return response
    }
}
