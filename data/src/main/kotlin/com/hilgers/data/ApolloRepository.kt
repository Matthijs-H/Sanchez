package com.hilgers.data

import com.apollographql.apollo.api.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull

abstract class ApolloRepository<Data : Query.Data, Model : Any>(
    val apolloWrapper: ApolloWrapper,
) {
    fun subscribeToCacheAndMapToDomain(query: Query<Data>, emptyData: Data? = null): Flow<Model> = apolloWrapper.subscribeToCache(
        query = query,
        returnOnEmpty = { emptyData?.mapToDomain() },
        mapper = { it.mapToDomain() },
    ).filterNotNull().distinctUntilChanged()

    suspend fun downloadAndMapToDomain(query: Query<Data>): Model =
        apolloWrapper.downloadAndStore(query, { it.mapToDomain() })

    protected suspend fun removeFromCache(query: Query<Data>, data: Data) {
        apolloWrapper.removeFromCache(query, data)
    }

    abstract fun Data.mapToDomain(): Model
}
