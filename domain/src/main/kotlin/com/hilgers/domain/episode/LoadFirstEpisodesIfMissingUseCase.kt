package com.hilgers.domain.episode

import kotlinx.coroutines.flow.collect
import org.koin.core.annotation.Factory

@Factory
class LoadFirstEpisodesIfMissingUseCase(private val repository: EpisodeRepository) {
    suspend operator fun invoke() {
        if (repository.getCachedEpisodePageInfo() == null) {
            repository.loadMoreEpisodes(onlyIfEmpty = true).collect()
        }
    }
}
