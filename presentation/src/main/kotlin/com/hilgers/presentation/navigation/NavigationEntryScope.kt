package com.hilgers.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.NavKey

internal class NavigationEntryScope(
    private val backStack: MutableList<NavKey>,
) {
    @Composable
    fun push(destination: NavKey): () -> Unit =
        dropUnlessResumed {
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
