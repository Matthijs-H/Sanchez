package com.hilgers.domain.episode

import com.hilgers.domain.pagination.Page
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Factory

@Factory
class GetEpisodesUseCase(private val repository: EpisodeRepository) {
    operator fun invoke(): Flow<Page<Episode>> = repository.watchEpisodes()
}
