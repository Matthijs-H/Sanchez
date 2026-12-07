package com.hilgers.data

import com.apollographql.apollo.ApolloClient
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Factory
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.Module

@Module
@ComponentScan
class DataModule {
    @Factory
    fun apolloClient(@InjectedParam serverUrl: String): ApolloClient =
        ApolloClient.Builder()
            .serverUrl(serverUrl)
            .build()
}
