package com.hilgers.presentation.base

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow

abstract class StatefulViewModel<Content : ScreenContentUiModel, Error : ScreenErrorUiModel> :
    BaseViewModel<UiState<Content, Error>>() {
    protected val loading = MutableStateFlow(true)
    private val flowUiModelHolder by lazy {
        FlowUIModelHolder(
            initialState = getInitialUiModel(),
            scope = viewModelScope,
            sources = getSources() + (loading toUiModelFlowSource { isLoading, state -> if (isLoading) UiState.Loading else state }),
            forceRefresh = ::refreshData,
        )
    }

    abstract fun getSources(): Array<UiModelFlowSource<*, UiState<Content, Error>>>

    override fun createUiModelHolder() = flowUiModelHolder

    override fun getInitialUiModel(): UiState<Content, Error> = UiState.Loading

    protected fun forceRefresh() {
        flowUiModelHolder.refresh(forceRefresh = true)
    }

    abstract suspend fun clearData()

    protected abstract suspend fun refreshData()
}
