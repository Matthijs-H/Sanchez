package com.hilgers.presentation.base

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.StateFlow

abstract class StatefulViewModel<Content : ScreenContentUiModel, Error : ScreenErrorUiModel> :
    BaseViewModel<UiState<Content, Error>>() {
    private val loadOperation = LoadOperation(viewModelScope)
    protected val loadingOperation = loadOperation.state

    protected abstract val screenState: StateFlow<UiState<Content, Error>>

    protected fun launchLoad(
        operation: LoadingOperation,
        onFailure: (LoadOperationFailure) -> Unit,
        block: suspend () -> Unit,
    ) {
        loadOperation.launch(operation) {
            try {
                block()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (cause: Exception) {
                onFailure(LoadOperationFailure(operation, cause))
            }
        }
    }

    override fun createUiModelHolder(): UiModelHolder<UiState<Content, Error>> =
        object : UiModelHolder<UiState<Content, Error>> {
            override val state = screenState
        }

    override fun getInitialUiModel(): UiState<Content, Error> = UiState.Loading

    abstract suspend fun clearData()
}
