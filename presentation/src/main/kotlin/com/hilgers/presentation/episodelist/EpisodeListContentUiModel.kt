package com.hilgers.presentation.episodelist

import com.hilgers.presentation.base.ScreenContentUiModel

data class EpisodeListContentUiModel(
    val episodes: List<EpisodeUiModel>,
) : ScreenContentUiModel

data class EpisodeUiModel(
    val id: String,
    val name: String,
    val airDate: String?,
    val code: String,
)
