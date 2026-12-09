package com.hilgers.domain.pagination

data class Page<out Item>(
    val items: List<Item>,
    val info: PageInfo,
)
data class PageInfo(
    val count: Int?,
    val pages: Int?,
    val next: Int?,
    val prev: Int?,
) {
    val hasMore: Boolean
        get() = next != null
}
