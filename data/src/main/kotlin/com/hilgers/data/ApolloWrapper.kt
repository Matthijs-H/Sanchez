package com.hilgers.data

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Query
import org.koin.core.annotation.Single

@Single
class ApolloWrapper(private val client: ApolloClient) {
    suspend fun <Data : Query.Data, Result> query(
        query: Query<Data>,
        mapper: (Data) -> Result,
    ): Result {
        val response = client.query(query).execute()
        response.exception?.let { throw it }
        return mapper(response.dataAssertNoErrors)
    }
}
