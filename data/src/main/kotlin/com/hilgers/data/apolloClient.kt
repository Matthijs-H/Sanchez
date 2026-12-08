package com.hilgers.data

import com.apollographql.apollo.ApolloClient
import org.koin.core.annotation.Single

@Single
fun apolloClient(): ApolloClient =
    ApolloClient.Builder()
        .serverUrl("https://rickandmortyapi.com/graphql")
        .build()