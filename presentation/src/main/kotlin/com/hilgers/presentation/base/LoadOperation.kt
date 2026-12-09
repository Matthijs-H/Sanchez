package com.hilgers.presentation.base

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal enum class LoadingOperations {
    Loading,
    LoadingMore,
    Refreshing,
    Retrying,
}

internal class LoadOperation(private val scope: CoroutineScope) {
    private val currentOperation = MutableStateFlow<LoadingOperations?>(null)
    val state = currentOperation.asStateFlow()

    fun launch(operation: LoadingOperations, block: suspend () -> Unit) {
        if (!currentOperation.compareAndSet(null, operation)) return

        scope.launch { block() }.invokeOnCompletion {
            currentOperation.value = null
        }
    }
}
