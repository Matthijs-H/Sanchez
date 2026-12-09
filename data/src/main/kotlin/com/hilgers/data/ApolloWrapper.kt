package com.hilgers.data

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Query
import com.apollographql.apollo.exception.CacheMissException
import com.apollographql.cache.normalized.FetchPolicy
import com.apollographql.cache.normalized.apolloStore
import com.apollographql.cache.normalized.cacheInfo
import com.apollographql.cache.normalized.doNotStore
import com.apollographql.cache.normalized.fetchPolicy
import com.apollographql.cache.normalized.removeOperation
import com.apollographql.cache.normalized.watch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.koin.core.annotation.Single

@Single
class ApolloWrapper(private val client: ApolloClient) {
    val writeMutex = Mutex()

    suspend fun <Data : Query.Data, Result> downloadAndStore(
        query: Query<Data>,
        mapper: (Data) -> Result,
    ): Result {
        val data = downloadAndDoNotStore(query)
        val result = mapper(data)
        writeSafely(query, data)
        return result
    }

    suspend fun <Data : Query.Data> downloadAndDoNotStore(query: Query<Data>): Data {
        val query = client.query(query)
            .fetchPolicy(FetchPolicy.NetworkOnly)
            .doNotStore(true)
        val response = query.execute()
        return response.dataAssertNoErrors
    }

    suspend fun <Data : Query.Data> readFromCache(query: Query<Data>): Data? {
        val response = client.query(query).fetchPolicy(FetchPolicy.CacheOnly).execute()
        logApolloCacheResult("read", response)
        return if (response.exception is CacheMissException || response.cacheInfo?.cacheMissException != null) {
            null
        } else {
            response.dataAssertNoErrors
        }
    }

    fun <Data : Query.Data, Result> subscribeToCache(
        query: Query<Data>,
        returnOnEmpty: () -> Result,
        mapper: (Data) -> Result,
    ): Flow<Result> = client.query(query)
        .fetchPolicy(FetchPolicy.CacheOnly)
        .watch()
        .onEach { logApolloCacheResult("subscribe", it) }
        .map { it.data?.let(mapper) ?: returnOnEmpty() }

    suspend fun <Data : Query.Data> writeToCache(query: Query<Data>, data: Data) =
        writeSafely(query, data)

    suspend fun <Data : Query.Data> removeFromCache(query: Query<Data>, data: Data) {
        writeMutex.withLock {
            withContext(Dispatchers.IO) {
                client.apolloStore.removeOperation(query, data, publish = true)
            }
        }
        logApolloCacheRemoval(query)
    }

    private suspend fun <Data : Query.Data> writeSafely(query: Query<Data>, data: Data) =
        writeMutex.withLock {
            withContext(Dispatchers.IO) {
                client.apolloStore.writeOperation(query, data, publish = true)
            }
        }
}
