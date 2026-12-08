package com.hilgers.data.episode

import com.hilgers.data.ApolloWrapper
import com.hilgers.data.graphql.GetEpisodesQuery
import com.hilgers.domain.episode.Episode
import com.hilgers.domain.episode.EpisodeRepository
import kotlinx.coroutines.flow.distinctUntilChanged
import org.koin.core.annotation.Single

@Single(binds = [EpisodeRepository::class])
class EpisodeRepositoryImpl(
    private val apolloWrapper: ApolloWrapper,
    private val stringToDateMapper: StringToDateMapper,
) : EpisodeRepository {
    private val query = GetEpisodesQuery()

    override fun watchEpisodes() = apolloWrapper.watchCache(
        query = query,
        returnOnEmpty = { emptyList() },
        mapper = ::mapEpisodes,
    ).distinctUntilChanged()

    override suspend fun loadEpisodes() {
        apolloWrapper.query(query, ::mapEpisodes)
    }

    override suspend fun clearEpisodes() {
        val emptyEpisodes =
            GetEpisodesQuery.Episodes(__typename = "Episodes", results = emptyList())
        apolloWrapper.writeToCache(query, GetEpisodesQuery.Data(episodes = emptyEpisodes))
    }

    private fun mapEpisodes(data: GetEpisodesQuery.Data): List<Episode> {
        val results = checkNotNull(data.episodes?.results) { "Episode results are missing" }
        return results.map { item ->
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
