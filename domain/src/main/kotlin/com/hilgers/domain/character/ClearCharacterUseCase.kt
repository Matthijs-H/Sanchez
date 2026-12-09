package com.hilgers.domain.character

import org.koin.core.annotation.Factory

@Factory
class ClearCharacterUseCase(private val repository: CharacterRepository) {
    suspend operator fun invoke(id: String) = repository.clearCharacter(id)
}
