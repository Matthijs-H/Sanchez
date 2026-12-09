package com.hilgers.data.character

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.http.HttpResponse
import com.apollographql.apollo.network.http.HttpEngine
import com.apollographql.cache.normalized.memory.MemoryCacheFactory
import com.hilgers.data.ApolloWrapper
import com.hilgers.data.graphql.cache.Cache.cache
import com.hilgers.data.graphql.GetCharacterQuery
import com.hilgers.domain.character.Character
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CharacterRepositoryImplTest {
    @Test
    fun characterObserverReceivesNewDataAfterClearingAndReloading() = runBlocking {
        // Arrange
        val engine = mockk<HttpEngine>(relaxUnitFun = true)
        coEvery { engine.execute(any()) } returnsMany listOf(
            response("Rick"),
            response(
                name = "Rick Sanchez",
                origin = """{"__typename":"Location","id":null,"name":"unknown"}""",
            ),
        )
        val client = ApolloClient.Builder()
            .serverUrl("https://example.test/graphql")
            .httpEngine(engine)
            .cache(MemoryCacheFactory())
            .build()
        val apolloWrapper = ApolloWrapper(client)
        val repository = CharacterRepositoryImpl(apolloWrapper)
        val characters = Channel<Character>(Channel.UNLIMITED)
        val observer = launch { repository.getCharacter("1").collect { characters.send(it) } }

        try {
            // Act
            val (observed, cleared) = withTimeout(5_000) {
                repository.loadCharacter("1")
                val first = characters.receive()
                repository.clearCharacter("1")
                val cleared = apolloWrapper.readFromCache(GetCharacterQuery("1"))
                repository.loadCharacter("1")
                listOf(first, characters.receive()) to cleared
            }

            // Assert
            assertEquals(listOf("Rick", "Rick Sanchez"), observed.map(Character::name))
            assertEquals(listOf("1", "1"), observed.map(Character::id))
            assertEquals(listOf(2, 2), observed.map(Character::episodeCount))
            assertEquals(listOf("Alive", "Alive"), observed.map(Character::status))
            assertNull(observed.first().originName)
            assertEquals("unknown", observed.last().originName)
            assertNull(cleared)
            coVerify(exactly = 2) { engine.execute(any()) }
        } finally {
            observer.cancel()
            client.close()
        }
    }

    private fun response(name: String, origin: String = "null"): HttpResponse = HttpResponse.Builder(200)
        .body(
            Buffer().writeUtf8(
                """
                {
                  "data": {
                    "character": {
                      "__typename": "Character",
                      "id": "1",
                      "name": "$name",
                      "image": null,
                      "species": "Human",
                      "status": "Alive",
                      "episode": [{"__typename": "Episode", "id": "1"}, null, {"__typename": "Episode", "id": "2"}],
                      "origin": $origin
                    }
                  }
                }
                """.trimIndent(),
            ),
        )
        .build()
}
