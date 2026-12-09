package com.hilgers.presentation.episodelist

import com.hilgers.presentation.base.ScreenErrorUiModel

sealed interface EpisodeListErrorUiModel : ScreenErrorUiModel {
    data object EpisodesLoadFailed : EpisodeListErrorUiModel
    data object WatchFailed : EpisodeListErrorUiModel
}
