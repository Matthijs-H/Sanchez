package com.hilgers.data.character

import com.hilgers.data.ApolloRepository
import com.hilgers.data.ApolloWrapper
import com.hilgers.data.graphql.GetCharacterQuery
import com.hilgers.domain.character.Character
import com.hilgers.domain.character.CharacterRepository
import org.koin.core.annotation.Single

@Single(binds = [CharacterRepository::class])
class CharacterRepositoryImpl(
    apolloWrapper: ApolloWrapper,
) : ApolloRepository<GetCharacterQuery.Data, Character>(apolloWrapper), CharacterRepository {
    override suspend fun loadCharacter(id: String) {
        downloadAndMapToDomain(GetCharacterQuery(id))
    }

    override fun getCharacter(id: String) = subscribeToCacheAndMapToDomain(GetCharacterQuery(id))

    override suspend fun clearCharacter(id: String) {
        removeFromCache(GetCharacterQuery(id), GetCharacterQuery.Data(character = null))
    }

    override fun GetCharacterQuery.Data.mapToDomain(): Character {
        val result = checkNotNull(character)
        return Character(
            id = result.id,
            name = result.name.orEmpty(),
            episodeCount = result.episode.filterNotNull().size,
            imageUrl = result.image,
            species = result.species,
            status = result.status,
            originName = result.origin?.name,
        )
    }
}
