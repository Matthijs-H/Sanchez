package com.hilgers.domain.episode

interface EpisodeRepository {
    suspend fun getEpisodes(): List<Episode>
}
