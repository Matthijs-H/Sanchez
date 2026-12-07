package com.hilgers.presentation.base

sealed interface ScreenUiModel

interface ScreenContentUiModel : ScreenUiModel

interface ScreenErrorUiModel : ScreenUiModel

sealed interface UiState<out Content : ScreenContentUiModel, out Failure : ScreenErrorUiModel> {
    data object Loading : UiState<Nothing, Nothing>

    data class Content<Content : ScreenContentUiModel>(
        val model: Content,
    ) : UiState<Content, Nothing>

    data class Error<Failure : ScreenErrorUiModel>(
        val model: Failure,
    ) : UiState<Nothing, Failure>
}
