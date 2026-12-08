package com.hilgers.domain.episode

import kotlinx.coroutines.flow.Flow

interface EpisodeRepository {
    fun watchEpisodes(): Flow<List<Episode>>

    suspend fun loadEpisodes()

    suspend fun clearEpisodes()
}
