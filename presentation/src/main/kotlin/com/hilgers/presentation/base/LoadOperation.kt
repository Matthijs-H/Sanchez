package com.hilgers.presentation.base

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class LoadingOperation {
    Loading,
    LoadingMore,
    Refreshing,
    Retrying,
}

data class LoadOperationFailure(
    val operation: LoadingOperation,
    val cause: Exception,
)

internal class LoadOperation(private val scope: CoroutineScope) {
    private val currentOperation = MutableStateFlow<LoadingOperation?>(null)
    val state = currentOperation.asStateFlow()

    fun launch(operation: LoadingOperation, block: suspend () -> Unit) {
        if (!currentOperation.compareAndSet(null, operation)) return

        scope.launch { block() }.invokeOnCompletion {
            currentOperation.value = null
        }
    }
}
