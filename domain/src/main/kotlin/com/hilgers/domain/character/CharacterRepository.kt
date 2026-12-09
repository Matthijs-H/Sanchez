package com.hilgers.domain.character

import kotlinx.coroutines.flow.Flow

interface CharacterRepository {
    fun getCharacter(id: String): Flow<Character>

    suspend fun loadCharacter(id: String)

    suspend fun clearCharacter(id: String)
}
