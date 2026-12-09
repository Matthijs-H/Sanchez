package com.hilgers.presentation.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.hilgers.designsystem.theme.AppTheme
import com.hilgers.presentation.characterdetail.characterDetailEntry
import com.hilgers.presentation.episodelist.EpisodeListRoute
import com.hilgers.presentation.episodelist.episodeListEntry

@Composable
fun AppRoot() {
    val backStack = rememberNavBackStack(EpisodeListRoute)
    val navigation = NavigationEntryScope(backStack)
    val provider = entryProvider {
        navigation.episodeListEntry(this)
        navigation.characterDetailEntry(this)
    }

    val entries = rememberDecoratedNavEntries(
        backStack = backStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = provider,
    )
    AppTheme(darkTheme = isSystemInDarkTheme()) {
        NavDisplay(
            entries = entries,
            onBack = navigation::popBackStack,
        )
    }
}
