package com.hilgers.domain.episode

import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Factory

@Factory
class GetEpisodesUseCase(private val repository: EpisodeRepository) {
    operator fun invoke(): Flow<List<Episode>> = repository.watchEpisodes()
}
