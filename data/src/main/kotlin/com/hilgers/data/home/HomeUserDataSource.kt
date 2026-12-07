package com.hilgers.data.home

internal interface HomeUserDataSource {
    suspend fun loadUser(): HomeUserDto
}
