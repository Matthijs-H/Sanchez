package com.hilgers.domain.user

import org.koin.core.annotation.Factory

@Factory
class GetUserUseCase(private val repository: UserRepository) {
    suspend operator fun invoke(): User = repository.getUser()
}
