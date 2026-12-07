package com.hilgers.presentation.base

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class RefreshableUIModelHolder<State>(
    initialState: State,
    private val scope: CoroutineScope,
    private val refreshData: suspend (forceRefresh: Boolean) -> State,
) : MutableUiModelHolder<State>(initialState) {
    private var refreshJob: Job? = null

    fun refresh(forceRefresh: Boolean) {
        refreshJob?.cancel()
        refreshJob = scope.launch {
            val refreshedState = refreshData(forceRefresh)
            setState(refreshedState)
        }
    }
}
