package com.hilgers.presentation.base

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test

class FlowSourceStateTest {
    @Test
    fun sourceMappersBuildOnTheLatestState() = runBlocking {
        // Arrange
        val scope = CoroutineScope(coroutineContext + Job())
        val names = MutableSharedFlow<String>(replay = 1)
        val increments = MutableSharedFlow<Int>(replay = 1)
        val refreshResults = MutableSharedFlow<Model>(replay = 1)
        val initialState = Model(name = "Loading", count = 10)
        val nameSource: UiModelFlowSource<String, Model> = names toUiModelFlowSource { name, state ->
            state.copy(name = name)
        }
        val countSource: UiModelFlowSource<Int, Model> = increments toUiModelFlowSource { increment, state ->
            state.copy(count = state.count + increment)
        }
        val refreshSource: UiModelFlowSource<Model, Model> = refreshResults toUiModelFlowSource { result, _ -> result }
        val holder = FlowUIModelHolder(
            initialState = initialState,
            scope = scope,
            sources = arrayOf(nameSource, countSource, refreshSource),
            forceRefresh = { refreshResults.emit(Model(name = "Refreshed", count = 20)) },
        )

        try {
            // Act
            val initial = holder.state.value
            names.emit("Episodes")
            increments.emit(2)
            val updated = withTimeout(5_000) {
                holder.state.first { it.name == "Episodes" && it.count == 12 }
            }
            increments.emit(3)
            val afterSecondEmission = withTimeout(5_000) { holder.state.first { it.count == 15 } }
            holder.refresh(forceRefresh = true)
            val afterRefresh = withTimeout(5_000) { holder.state.first { it.name == "Refreshed" } }
            increments.emit(2)
            val afterRefreshEmission = withTimeout(5_000) { holder.state.first { it.count == 22 } }

            // Assert
            assertEquals(initialState, initial)
            assertEquals(Model(name = "Episodes", count = 12), updated)
            assertEquals(Model(name = "Episodes", count = 15), afterSecondEmission)
            assertEquals(Model(name = "Refreshed", count = 20), afterRefresh)
            assertEquals(Model(name = "Refreshed", count = 22), afterRefreshEmission)
        } finally {
            scope.cancel()
        }
    }

    private data class Model(val name: String, val count: Int)
}
