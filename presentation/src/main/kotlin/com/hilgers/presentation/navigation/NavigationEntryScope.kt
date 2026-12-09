package com.hilgers.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.NavKey

internal class NavigationEntryScope(
    private val backStack: MutableList<NavKey>,
) {
    @Composable
    fun push(destination: NavKey): () -> Unit =
        dropUnlessResumed { pushToStack(destination) }

    @Composable
    fun <Action> push(destinationFor: (Action) -> NavKey): (Action) -> Unit {
        val lifecycle = LocalLifecycleOwner.current.lifecycle
        return { action ->
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                pushToStack(destinationFor(action))
            }
        }
    }

    private fun pushToStack(destination: NavKey) {
        if (backStack.last() != destination) {
            backStack.add(destination)
        }
    }

    @Composable
    fun goBack(): () -> Unit =
        dropUnlessResumed(block = ::popBackStack)

    // use goBack if able
    fun popBackStack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }
}
