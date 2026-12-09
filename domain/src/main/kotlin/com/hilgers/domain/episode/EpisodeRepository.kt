package com.hilgers.domain.episode

import com.hilgers.domain.pagination.Page
import com.hilgers.domain.pagination.PageInfo
import kotlinx.coroutines.flow.Flow

interface EpisodeRepository {
    fun watchEpisodes(): Flow<Page<Episode>>

    suspend fun getCachedEpisodePageInfo(): PageInfo?

    fun loadMoreEpisodes(onlyIfEmpty: Boolean = false): Flow<Boolean>

    suspend fun refreshEpisodes()

    suspend fun clearEpisodes()
}
