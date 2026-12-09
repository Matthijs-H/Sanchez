package com.hilgers.domain.character

import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Factory

@Factory
class GetCharacterUseCase(private val repository: CharacterRepository) {
    operator fun invoke(id: String): Flow<Character> = repository.getCharacter(id)
}
