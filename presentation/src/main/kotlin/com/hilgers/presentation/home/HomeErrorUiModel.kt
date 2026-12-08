package com.hilgers.presentation.home

import com.hilgers.presentation.base.ScreenErrorUiModel

sealed interface HomeErrorUiModel : ScreenErrorUiModel {
    data object EpisodesLoadFailed : HomeErrorUiModel
}
