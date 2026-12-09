package com.hilgers.data.episode

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.http.HttpResponse
import com.apollographql.apollo.network.http.HttpEngine
import com.apollographql.cache.normalized.memory.MemoryCacheFactory
import com.hilgers.data.ApolloWrapper
import com.hilgers.data.StringToDateMapper
import com.hilgers.data.graphql.GetPageOfEpisodesQuery
import com.hilgers.data.graphql.cache.Cache.cache
import com.hilgers.domain.episode.Episode
import com.hilgers.domain.episode.LoadFirstEpisodesIfMissingUseCase
import com.hilgers.domain.pagination.Page
import com.hilgers.domain.pagination.PageInfo
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.time.LocalDate
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CharacterRepositoryImplTest {
    @Test
    fun episodePagesAppendToTheFirstCacheEntryAndConcurrentLoadsAdvanceOnce() = runBlocking {
        // Arrange
        val firstPageInfo = PageInfo(count = 51, pages = 3, next = 2, prev = null)
        val secondPageInfo = PageInfo(count = 51, pages = 3, next = 3, prev = 1)
        val thirdPageInfo = PageInfo(count = 51, pages = 3, next = null, prev = 2)
        val engine = mockk<HttpEngine>(relaxUnitFun = true)
        coEvery { engine.execute(any()) } returnsMany listOf(
            episodeResponse("1", "Pilot", "December 2, 2013", "S01E01", firstPageInfo),
            episodeResponse("1", "Pilot (updated)", "December 2, 2013", "S01E01", secondPageInfo),
            episodeResponse("41", "The Old Man and the Seat", "November 17, 2019", "S04E02", thirdPageInfo),
            HttpResponse.Builder(500).build(),
            episodeResponse("1", "Pilot", "December 2, 2013", "S01E01", firstPageInfo),
            episodeResponse("1", "Pilot", "December 2, 2013", "S01E01", firstPageInfo),
        )
        val client = ApolloClient.Builder()
            .serverUrl("https://example.test/graphql")
            .httpEngine(engine)
            .cache(MemoryCacheFactory())
            .build()
        val apolloWrapper = ApolloWrapper(client)
        val repository = EpisodeRepositoryImpl(apolloWrapper, StringToDateMapper())
        val emissions = Channel<Page<Episode>>(Channel.UNLIMITED)
        val collection = launch {
            repository.watchEpisodes().collect { emissions.send(it) }
        }

        try {
            // Act
            val observedEmpty = withTimeout(5_000) { emissions.receive() }
            coVerify(exactly = 0) { engine.execute(any()) }
            val loadFirst = LoadFirstEpisodesIfMissingUseCase(repository)
            withTimeout(5_000) {
                val one = async { loadFirst() }
                val two = async { loadFirst() }
                one.await()
                two.await()
            }
            val observedFirst = withTimeout(5_000) { emissions.receive() }
            val newRepository = EpisodeRepositoryImpl(ApolloWrapper(client), StringToDateMapper())
            withTimeout(5_000) { LoadFirstEpisodesIfMissingUseCase(newRepository)() }
            val cachedFirst = withTimeout(5_000) { newRepository.watchEpisodes().first() }
            coVerify(exactly = 1) { engine.execute(any()) }
            withTimeout(5_000) {
                val one = async { newRepository.loadMoreEpisodes().collect {} }
                val two = async { newRepository.loadMoreEpisodes().collect {} }
                one.await()
                two.await()
            }
            val loaded = withTimeout(5_000) { emissions.receiveAsFlow().first { !it.info.hasMore } }
            val exhausted = withTimeout(5_000) { newRepository.loadMoreEpisodes().toList() }
            val failedRefresh = withTimeout(5_000) { runCatching { repository.refreshEpisodes() } }
            val afterFailedRefresh = withTimeout(5_000) { repository.watchEpisodes().first() }
            val refreshed = withTimeout(5_000) {
                repository.refreshEpisodes()
                emissions.receive()
            }
            withTimeout(5_000) { repository.clearEpisodes() }
            val cleared = withTimeout(5_000) { emissions.receive() }
            val cacheAfterClear = apolloWrapper.readFromCache(GetPageOfEpisodesQuery(1))
            val reloaded = withTimeout(5_000) {
                repository.loadMoreEpisodes().collect {}
                emissions.receive()
            }

            // Assert
            val empty = Page(emptyList<Episode>(), PageInfo(count = 0, pages = 0, next = null, prev = null))
            assertEquals(empty, observedEmpty)
            assertEquals(observedFirst, cachedFirst)
            assertEquals(
                Page(listOf(Episode("1", "Pilot", LocalDate.of(2013, 12, 2), "S01E01", listOf("101"))), firstPageInfo),
                observedFirst,
            )
            assertTrue(observedFirst.info.hasMore)
            assertEquals(
                listOf(
                    "1",
                    "41",
                ),
                loaded.items.map(Episode::id),
            )
            assertEquals("Pilot (updated)", loaded.items.first().name)
            assertEquals(thirdPageInfo.copy(prev = null), loaded.info)
            assertFalse(loaded.info.hasMore)
            assertEquals(listOf(true, false), exhausted)
            assertTrue(failedRefresh.isFailure)
            assertEquals(loaded, afterFailedRefresh)
            assertEquals(observedFirst, refreshed)
            assertEquals(empty, cleared)
            assertNull(cacheAfterClear)
            assertEquals(observedFirst, reloaded)
            coVerify(exactly = 6) { engine.execute(any()) }
        } finally {
            collection.cancel()
            client.close()
        }
    }

    private fun episodeResponse(id: String, name: String, airDate: String, code: String, info: PageInfo): HttpResponse =
        HttpResponse.Builder(200).body(Buffer().writeUtf8("""
            {
              "data": {
                "episodes": {
                  "__typename": "Episodes",
                  "info": {
                    "__typename": "Info",
                    "count": ${info.count},
                    "pages": ${info.pages},
                    "next": ${info.next},
                    "prev": ${info.prev}
                  },
                  "results": [{
                    "__typename": "Episode",
                    "id": "$id",
                    "name": "$name",
                    "airDate": "$airDate",
                    "episode": "$code",
                    "characters": [{"__typename": "Character", "id": "101"}]
                  }]
                }
              }
            }
        """.trimIndent())).build()
}
