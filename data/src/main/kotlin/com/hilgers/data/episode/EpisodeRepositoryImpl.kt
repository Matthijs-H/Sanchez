package com.hilgers.data.episode

import com.hilgers.data.ApolloWrapper
import com.hilgers.data.graphql.GetEpisodesQuery
import com.hilgers.domain.episode.Episode
import com.hilgers.domain.episode.EpisodeRepository
import org.koin.core.annotation.Single

@Single(binds = [EpisodeRepository::class])
class EpisodeRepositoryImpl(
    private val apolloWrapper: ApolloWrapper,
    private val stringToDateMapper: StringToDateMapper,
) : EpisodeRepository {
    override suspend fun getEpisodes(): List<Episode> =
        apolloWrapper.query(GetEpisodesQuery()) { data ->
            val results = checkNotNull(data.episodes?.results) { "Episode results are missing" }
            results.map { item ->
                val episode = checkNotNull(item) { "Episode is missing" }
                Episode(
                    id = episode.id,
                    name = episode.name,
                    airDate = stringToDateMapper.map(episode.airDate),
                    code = episode.episode,
                )
            }
        }
}
