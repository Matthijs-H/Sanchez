package com.hilgers.presentation.episodelist

import com.hilgers.presentation.base.ScreenContentUiModel

data class EpisodeListContentUiModel(
    val episodes: List<EpisodeUiModel>,
    val hasMore: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isRefreshing: Boolean = false,
    val refreshFailed: Boolean = false,
) : ScreenContentUiModel

data class EpisodeUiModel(
    val id: String,
    val name: String,
    val airDate: String?,
    val code: String,
    val characterIds: List<String>,
)
