package com.hilgers.domain.character

import org.koin.core.annotation.Factory

@Factory
class LoadCharacterUseCase(private val repository: CharacterRepository) {
    suspend operator fun invoke(id: String) = repository.loadCharacter(id)
}
