package com.hilgers.domain.episode

import org.koin.core.annotation.Factory

@Factory
class GetEpisodesUseCase(private val repository: EpisodeRepository) {
    suspend operator fun invoke(): List<Episode> = repository.getEpisodes()
}
