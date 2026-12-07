package com.hilgers.data.home

import com.hilgers.domain.user.User
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class VariantUserDataSourceTest {
    @Test
    fun loadsUserForThisBuildType() = runBlocking {
        // Arrange
        val repository = UserRepositoryImpl(VariantHomeUserDataSource())

        // Act
        val result = repository.getUser()

        // Assert
        assertEquals(User(username = "Release"), result)
    }
}
