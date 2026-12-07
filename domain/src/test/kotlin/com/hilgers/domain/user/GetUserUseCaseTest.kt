package com.hilgers.domain.user

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class GetUserUseCaseTest {
    @Test
    fun loadsDomainUserFromRepository() = runBlocking {
        // Arrange
        val repository = mockk<UserRepository>()
        val user = User(username = "Alex")
        coEvery { repository.getUser() } returns user
        val useCase = GetUserUseCase(repository)

        // Act
        val result = useCase()

        // Assert
        assertEquals(user, result)
        coVerify(exactly = 1) { repository.getUser() }
    }
}
