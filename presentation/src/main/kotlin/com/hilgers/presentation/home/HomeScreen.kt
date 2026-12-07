package com.hilgers.presentation.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.hilgers.designsystem.atoms.H2Text
import com.hilgers.designsystem.atoms.H2TextUiModel
import com.hilgers.designsystem.organisms.AppScaffold
import com.hilgers.designsystem.organisms.AppScaffoldUiModel
import com.hilgers.designsystem.organisms.AppTopBar
import com.hilgers.designsystem.organisms.AppTopBarUiModel
import com.hilgers.presentation.R
import com.hilgers.presentation.base.StatefulScreen
import com.hilgers.presentation.navigation.NavigationEntryScope
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel

@Serializable
internal data object HomeRoute : NavKey

internal fun NavigationEntryScope.homeEntry(entries: EntryProviderScope<NavKey>) {
    entries.entry<HomeRoute> { HomeScreen() }
}

@Composable
fun HomeScreen(viewModel: HomeViewModel = koinViewModel()) {
    AppScaffold(
        uiModel = AppScaffoldUiModel(
            topBar = {
                AppTopBar(
                    uiModel = AppTopBarUiModel(
                        title = stringResource(R.string.nav_home),
                    ),
                )
            },
            content = {
                StatefulScreen(uiModelHolder = viewModel.refreshableUiModelHolder) { HomeContent(it) }
            },
        ),
    )
}

@Composable
internal fun HomeContent(model: HomeContentUiModel) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        H2Text(
            uiModel = H2TextUiModel(
                text = stringResource(R.string.home_greeting, model.username),
            ),
        )
    }
}
