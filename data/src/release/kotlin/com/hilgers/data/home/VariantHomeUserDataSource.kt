package com.hilgers.data.home

import org.koin.core.annotation.Single

@Single(binds = [HomeUserDataSource::class])
internal class VariantHomeUserDataSource : HomeUserDataSource {
    override suspend fun loadUser(): HomeUserDto = HomeUserDto(username = "Release")
}
