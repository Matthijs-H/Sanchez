package com.hilgers.presentation.base

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onEach

class FlowUIModelHolder<State>(
    initialState: State,
    scope: CoroutineScope,
    vararg sources: UiModelFlowSource<*, State>,
    val forceRefresh: suspend () -> Unit,
) : RefreshableUIModelHolder<State>(initialState, scope) {

    init {
        sources.map { it.mutationFlow }
            .merge()
            .onEach { update -> updateState(update) }
            .launchIn(scope)
    }

    override suspend fun updateData(ignoreCache: Boolean) {
        if (ignoreCache) {
            forceRefresh()
        }
    }
}

data class UiModelFlowSource<SourceModel, State>(
    val sourceFlow: Flow<SourceModel>,
    val mutation: (emitFromSource: SourceModel, oldState: State) -> State,
) {
    val mutationFlow: Flow<(State) -> State> =
        sourceFlow.map { source -> { oldState -> mutation(source, oldState) } }
}

infix fun <SourceModel, State> Flow<SourceModel>.toUiModelFlowSource(
    mutation: (emitFromSource: SourceModel, oldState: State) -> State,
): UiModelFlowSource<SourceModel, State> = UiModelFlowSource(this, mutation)
