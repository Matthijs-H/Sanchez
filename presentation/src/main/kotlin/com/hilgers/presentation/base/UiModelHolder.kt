package com.hilgers.presentation.base

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface UiModelHolder<out State> {
    val state: StateFlow<State>
}

abstract class MutableUiModelHolder<State>(initialState: State) : UiModelHolder<State> {
    open val mutableState = MutableStateFlow(initialState)
    override val state = mutableState.asStateFlow()

    fun setState(state: State) {
        updateState { state }
    }

    protected fun updateState(transform: (State) -> State) {
        mutableState.update(transform)
    }
}

class ImmutableUiModelHolder<State>(initialState: State) : UiModelHolder<State> {
    override val state: StateFlow<State> = MutableStateFlow(initialState).asStateFlow()
}
