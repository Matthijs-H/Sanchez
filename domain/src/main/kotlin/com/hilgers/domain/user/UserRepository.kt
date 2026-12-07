package com.hilgers.domain.user

interface UserRepository {
    suspend fun getUser(): User
}
