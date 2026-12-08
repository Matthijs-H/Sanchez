package com.hilgers.data

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.api.Query
import com.apollographql.apollo.exception.CacheMissException
import com.apollographql.cache.normalized.FetchPolicy
import com.apollographql.cache.normalized.apolloStore
import com.apollographql.cache.normalized.cacheInfo
import com.apollographql.cache.normalized.doNotStore
import com.apollographql.cache.normalized.fetchPolicy
import com.apollographql.cache.normalized.watch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.koin.core.annotation.Single

@Single
class ApolloWrapper(private val client: ApolloClient) {
    private val writeMutex = Mutex()

    suspend fun <Data : Query.Data, Result> query(
        query: Query<Data>,
        mapper: (Data) -> Result,
    ): Result = writeMutex.withLock {
        val data = client.query(query)
            .fetchPolicy(FetchPolicy.NetworkOnly)
            .doNotStore(true)
            .execute().dataAssertNoErrors
        val result = mapper(data)
        writeToCache(query, data)
        result
    }

    fun <Data : Query.Data, Result> watchCache(
        query: Query<Data>,
        returnOnEmpty: () -> Result,
        mapper: (Data) -> Result,
    ): Flow<Result> = client.query(query)
        .fetchPolicy(FetchPolicy.CacheOnly)
        .watch()
        .map { it.data?.let(mapper) ?: returnOnEmpty() }

    suspend fun <Data : Query.Data> writeToCache(query: Query<Data>, data: Data) =
        writeMutex.withLock {
            withContext(Dispatchers.IO) {
                client.apolloStore.writeOperation(query, data, publish = true)
            }
        }

}
