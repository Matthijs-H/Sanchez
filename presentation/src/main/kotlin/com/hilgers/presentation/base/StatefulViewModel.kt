package com.hilgers.presentation.base

import kotlinx.coroutines.flow.StateFlow

abstract class StatefulViewModel<Content : ScreenContentUiModel, Error : ScreenErrorUiModel> :
    BaseViewModel<UiState<Content, Error>>() {
    protected abstract val screenState: StateFlow<UiState<Content, Error>>

    override fun createUiModelHolder(): UiModelHolder<UiState<Content, Error>> =
        object : UiModelHolder<UiState<Content, Error>> {
            override val state = screenState
        }

    override fun getInitialUiModel(): UiState<Content, Error> = UiState.Loading

    abstract suspend fun clearData()
}
