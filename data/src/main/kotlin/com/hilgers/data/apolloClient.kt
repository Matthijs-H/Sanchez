package com.hilgers.data

import com.apollographql.apollo.ApolloClient
import com.apollographql.cache.normalized.sql.SqlNormalizedCacheFactory
import com.hilgers.data.graphql.cache.Cache.cache
import org.koin.core.annotation.Single

@Single
fun apolloClient(): ApolloClient =
    ApolloClient.Builder()
        .serverUrl("https://rickandmortyapi.com/graphql")
        .cache(SqlNormalizedCacheFactory("sanchez-apollo.db"))
        .withApolloDebugLogging()
        .build()
