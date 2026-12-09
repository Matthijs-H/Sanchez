package com.hilgers.data

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.api.Query

internal fun ApolloClient.Builder.withApolloDebugLogging(): ApolloClient.Builder = this

internal fun logApolloCacheResult(source: String, response: ApolloResponse<*>) = Unit

internal fun logApolloCacheRemoval(query: Query<*>) = Unit
