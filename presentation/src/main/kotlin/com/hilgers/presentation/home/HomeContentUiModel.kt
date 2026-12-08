package com.hilgers.presentation.home

import com.hilgers.presentation.base.ScreenContentUiModel

data class HomeContentUiModel(
    val episodes: List<EpisodeUiModel>,
) : ScreenContentUiModel

data class EpisodeUiModel(
    val id: String,
    val name: String,
    val airDate: String?,
    val code: String,
)
