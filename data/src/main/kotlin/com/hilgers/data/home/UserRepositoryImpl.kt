package com.hilgers.data.home

import com.hilgers.domain.user.User
import com.hilgers.domain.user.UserRepository
import org.koin.core.annotation.Single

@Single(binds = [UserRepository::class])
internal class UserRepositoryImpl(
    private val dataSource: HomeUserDataSource,
) : UserRepository {
    override suspend fun getUser(): User =
        User(username = dataSource.loadUser().username)
}
