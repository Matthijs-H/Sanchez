package com.hilgers.domain.episode

import org.koin.core.annotation.Factory

@Factory
class LoadEpisodesUseCase(private val repository: EpisodeRepository) {
    suspend operator fun invoke() = repository.loadEpisodes()
}
