package com.hilgers.presentation.base

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface UiModelHolder<out State> {
    val state: StateFlow<State>
}

abstract class MutableUiModelHolder<State>(initialState: State) : UiModelHolder<State> {
    private val mutableState = MutableStateFlow(initialState)
    override val state = mutableState.asStateFlow()

    fun setState(state: State) {
        mutableState.value = state
    }
}

class ImmutableUiModelHolder<State>(initialState: State) : UiModelHolder<State> {
    override val state: StateFlow<State> = MutableStateFlow(initialState).asStateFlow()
}
