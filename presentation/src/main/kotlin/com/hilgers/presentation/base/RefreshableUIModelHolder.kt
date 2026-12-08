package com.hilgers.presentation.base

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

abstract class RefreshableUIModelHolder<State>(
    initialState: State,
    private val scope: CoroutineScope,
) : MutableUiModelHolder<State>(initialState) {
    private val refreshMutex = Mutex()
    private var refreshJob: Job? = null

    fun refresh(forceRefresh: Boolean) {
        refreshJob?.cancel()
        refreshJob = scope.launch(Dispatchers.IO) {
            refreshMutex.withLock {
                updateData(ignoreCache = forceRefresh)
            }
        }
    }

    abstract suspend fun updateData(ignoreCache: Boolean)
}
