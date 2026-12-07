package com.hilgers.presentation.base

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException

abstract class StatefulViewModel<Content : ScreenContentUiModel, Failure : ScreenErrorUiModel> :
    BaseViewModel<UiState<Content, Failure>>() {
    val refreshableUiModelHolder by lazy {
        RefreshableUIModelHolder(
            initialState = getInitialUiModel(),
            scope = viewModelScope,
        ) { forceRefresh ->
            try {
                UiState.Content(getRefreshData(forceRefresh))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (exception: Exception) {
                UiState.Error(getRefreshError(exception))
            }
        }
    }

    override fun createUiModelHolder() = refreshableUiModelHolder

    protected override fun getInitialUiModel(): UiState<Content, Failure> = UiState.Loading

    protected fun updateUiModel(state: UiState<Content, Failure>) =
        refreshableUiModelHolder.setState(state)

    protected abstract suspend fun getRefreshData(forceRefresh: Boolean): Content

    protected abstract fun getRefreshError(exception: Exception): Failure
}
