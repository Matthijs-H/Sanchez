package com.hilgers.data.home

import com.hilgers.domain.user.User
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.jeasy.random.EasyRandom
import org.jeasy.random.EasyRandomParameters
import org.junit.Assert.assertEquals
import org.junit.Test

private const val TEST_SEED = 42L

class UserRepositoryImplTest {
    @Test
    fun mapsDataSourceDtoToDomainUser() = runBlocking {
        // Arrange
        val fixture = EasyRandom(EasyRandomParameters().seed(TEST_SEED))
        val dto = HomeUserDto(username = "user-${fixture.nextInt(10_000)}")
        val dataSource = mockk<HomeUserDataSource>()
        coEvery { dataSource.loadUser() } returns dto
        val repository = UserRepositoryImpl(dataSource)

        // Act
        val result = repository.getUser()

        // Assert
        assertEquals(User(username = dto.username), result)
    }
}
