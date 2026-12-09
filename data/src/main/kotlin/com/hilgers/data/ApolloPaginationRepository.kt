package com.hilgers.data

import com.apollographql.apollo.api.Query
import com.hilgers.domain.pagination.Page
import com.hilgers.domain.pagination.PageInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

// Downloads page 1 and stores it
// on loadMore, downloads page 2 and add it to page 1 locally
// on Download page 1 again, overwrites page 1 (consisting of 1,2) with the new 1
abstract class ApolloPaginationRepository<Data : Query.Data, QueryItem, Item>(
    apolloWrapper: ApolloWrapper,
    private val emptyData: Data,
    private val pageQuery: (Int) -> Query<Data>,
) : ApolloRepository<Data, Page<Item>>(apolloWrapper) {

    private val firstPageQuery = pageQuery(FIRST_PAGE)
    private val paginationMutex = Mutex()

    fun subscribeToAll(): Flow<Page<Item>> = subscribeToCacheAndMapToDomain(firstPageQuery, emptyData)

    protected suspend fun getCachedPageInfo(): PageInfo? =
        readCache()?.let(::getPageInfoFromQueriedData)

    fun downloadNextPage(onlyIfEmpty: Boolean = false): Flow<Boolean> = flow {
        emit(true)
        loadAndCacheNextPage(onlyIfEmpty)
        emit(false)
    }

    protected suspend fun downloadFirstPage() {
        paginationMutex.withLock {
            downloadAndMapToDomain(firstPageQuery)
        }
    }

    private suspend fun loadAndCacheNextPage(onlyIfEmpty: Boolean) {
        paginationMutex.withLock {
            val cached = readCache()
            if (onlyIfEmpty && cached != null) return@withLock
            val current = cached?.mapToDomain()
            val nextPage = if (current == null) FIRST_PAGE else current.info.next ?: return@withLock

            val incoming = apolloWrapper.downloadAndDoNotStore(pageQuery(nextPage))
            val combined = if (cached == null) incoming else mergePages(cached, incoming).also { it.mapToDomain() }
            apolloWrapper.writeToCache(firstPageQuery, combined)
        }
    }

    private suspend fun readCache(): Data? =
        apolloWrapper.readFromCache(firstPageQuery)?.takeUnless { it == emptyData }

    suspend fun clearAll() = paginationMutex.withLock {
        removeFromCache(firstPageQuery, emptyData)
    }

    private fun mergePages(cached: Data, incoming: Data): Data {
        val cachedInfo = getPageInfoFromQueriedData(cached)
        val incomingInfo = getPageInfoFromQueriedData(incoming)
        return createNewlyToCachePage(
            data = incoming,
            items = (getItemsFromQueriedData(cached).orEmpty() + getItemsFromQueriedData(incoming).orEmpty())
                .associateBy(::getItemId)
                .values.toList(),
            info = incomingInfo.copy(
                count = incomingInfo.count ?: cachedInfo.count,
                pages = incomingInfo.pages ?: cachedInfo.pages,
                prev = cachedInfo.prev,
            ),
        )
    }

    protected abstract fun getItemsFromQueriedData(data: Data): List<QueryItem>?

    protected abstract fun getItemId(item: QueryItem): String?

    protected abstract fun getPageInfoFromQueriedData(data: Data): PageInfo

    protected abstract fun createNewlyToCachePage(data: Data, items: List<QueryItem>, info: PageInfo): Data

    private companion object {
        const val FIRST_PAGE = 1
    }
}
