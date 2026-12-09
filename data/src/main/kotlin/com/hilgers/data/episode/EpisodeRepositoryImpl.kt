package com.hilgers.data.episode

import com.hilgers.data.ApolloPaginationRepository
import com.hilgers.data.ApolloWrapper
import com.hilgers.data.StringToDateMapper
import com.hilgers.data.graphql.GetPageOfEpisodesQuery
import com.hilgers.domain.episode.Episode
import com.hilgers.domain.episode.EpisodeRepository
import com.hilgers.domain.pagination.Page
import com.hilgers.domain.pagination.PageInfo
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Single

@Single(binds = [EpisodeRepository::class])
class EpisodeRepositoryImpl(
    apolloWrapper: ApolloWrapper,
    private val stringToDateMapper: StringToDateMapper,
) : ApolloPaginationRepository<GetPageOfEpisodesQuery.Data, GetPageOfEpisodesQuery.Result?, Episode>(
    apolloWrapper = apolloWrapper,
    emptyData = GetPageOfEpisodesQuery.Data(
        episodes = GetPageOfEpisodesQuery.Episodes(
            __typename = "Episodes",
            info = GetPageOfEpisodesQuery.Info(
                __typename = "Info",
                count = 0,
                pages = 0,
                next = null,
                prev = null,
            ),
            results = emptyList(),
        ),
    ),
    pageQuery = ::GetPageOfEpisodesQuery,
), EpisodeRepository {

    override fun watchEpisodes(): Flow<Page<Episode>> = subscribeToAll()

    override suspend fun getCachedEpisodePageInfo(): PageInfo? = getCachedPageInfo()

    override fun loadMoreEpisodes(onlyIfEmpty: Boolean) = downloadNextPage(onlyIfEmpty)

    override suspend fun refreshEpisodes() = downloadFirstPage()

    override suspend fun clearEpisodes() = clearAll()

    override fun getItemsFromQueriedData(data: GetPageOfEpisodesQuery.Data): List<GetPageOfEpisodesQuery.Result?>? =
        checkNotNull(data.episodes).results

    override fun getItemId(item: GetPageOfEpisodesQuery.Result?): String? = item?.id

    override fun getPageInfoFromQueriedData(data: GetPageOfEpisodesQuery.Data): PageInfo {
        val page = checkNotNull(data.episodes)
        val info = checkNotNull(page.info)
        return PageInfo(count = info.count, pages = info.pages, next = info.next, prev = info.prev)
    }

    override fun createNewlyToCachePage(
        data: GetPageOfEpisodesQuery.Data,
        items: List<GetPageOfEpisodesQuery.Result?>,
        info: PageInfo,
    ): GetPageOfEpisodesQuery.Data {
        val page = checkNotNull(data.episodes)
        return data.copy(
            episodes = page.copy(
                info = checkNotNull(page.info).copy(
                    count = info.count,
                    pages = info.pages,
                    next = info.next,
                    prev = info.prev,
                ),
                results = items,
            ),
        )
    }

    override fun GetPageOfEpisodesQuery.Data.mapToDomain(): Page<Episode> {
        val info = getPageInfoFromQueriedData(this)
        val results = checkNotNull(getItemsFromQueriedData(this)) { "Episode results are missing" }
        val items = results.map { item ->
            val episode = checkNotNull(item) { "Episode is missing" }
            Episode(
                id = episode.id,
                name = episode.name,
                airDate = stringToDateMapper.map(episode.airDate),
                code = episode.episode,
                characterIds = episode.characters.mapNotNull { it?.id },
            )
        }
        return Page(items = items, info = info)
    }
}
