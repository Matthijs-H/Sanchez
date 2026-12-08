package com.hilgers.data.episode

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.http.HttpResponse
import com.apollographql.apollo.network.http.HttpEngine
import com.apollographql.cache.normalized.memory.MemoryCacheFactory
import com.hilgers.data.ApolloWrapper
import com.hilgers.data.graphql.cache.Cache.cache
import com.hilgers.domain.episode.Episode
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.time.LocalDate
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Test

class EpisodeRepositoryImplTest {
    @Test
    fun anExistingCollectorReceivesLoadedEpisodesAndThenAnEmptyListOnClear() = runBlocking {
        // Arrange
        val engine = mockk<HttpEngine>(relaxUnitFun = true)
        coEvery { engine.execute(any()) } returns HttpResponse.Builder(200)
            .body(Buffer().writeUtf8(EPISODES_RESPONSE))
            .build()
        val client = ApolloClient.Builder()
            .serverUrl("https://example.test/graphql")
            .httpEngine(engine)
            .cache(MemoryCacheFactory())
            .build()
        val repository = EpisodeRepositoryImpl(ApolloWrapper(client), StringToDateMapper())
        val emissions = Channel<List<Episode>>(Channel.UNLIMITED)
        val collection = launch {
            repository.watchEpisodes().collect { emissions.send(it) }
        }

        try {
            // Act
            val initial = withTimeout(5_000) { emissions.receive() }
            repository.loadEpisodes()
            val loaded = withTimeout(5_000) { emissions.receive() }
            repository.clearEpisodes()
            val cleared = withTimeout(5_000) { emissions.receive() }

            // Assert
            assertEquals(emptyList<Episode>(), initial)
            assertEquals(listOf(Episode("1", "Pilot", LocalDate.of(2013, 12, 2), "S01E01")), loaded)
            assertEquals(emptyList<Episode>(), cleared)
            coVerify(exactly = 1) { engine.execute(any()) }
        } finally {
            collection.cancel()
            client.close()
        }
    }

    private companion object {
        val EPISODES_RESPONSE = """
            {
              "data": {
                "episodes": {
                  "__typename": "Episodes",
                  "results": [{
                    "__typename": "Episode",
                    "id": "1",
                    "name": "Pilot",
                    "airDate": "December 2, 2013",
                    "episode": "S01E01"
                  }]
                }
              }
            }
        """.trimIndent()
    }
}
