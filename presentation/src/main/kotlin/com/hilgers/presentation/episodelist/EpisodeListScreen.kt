package com.hilgers.presentation.episodelist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.hilgers.designsystem.atoms.BodyText
import com.hilgers.designsystem.atoms.BodyTextUiModel
import com.hilgers.designsystem.molecules.DetailCard
import com.hilgers.designsystem.molecules.DetailCardUiModel
import com.hilgers.designsystem.molecules.EmptyState
import com.hilgers.designsystem.molecules.EmptyStateUiModel
import com.hilgers.designsystem.molecules.RetryableErrorState
import com.hilgers.designsystem.molecules.RetryableErrorStateUiModel
import com.hilgers.designsystem.organisms.AppScaffold
import com.hilgers.designsystem.organisms.AppScaffoldUiModel
import com.hilgers.designsystem.organisms.AppTopBar
import com.hilgers.designsystem.organisms.AppTopBarUiModel
import com.hilgers.designsystem.theme.Spacing
import com.hilgers.presentation.R
import com.hilgers.presentation.base.StatefulScreen
import com.hilgers.presentation.navigation.NavigationEntryScope
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel

private const val RETRY_BACKGROUND_URL = "https://rickandmortyapi.com/api/character/avatar/1.jpeg"

@Serializable
@SerialName("com.hilgers.presentation.home.HomeRoute")
internal data object EpisodeListRoute : NavKey

internal fun NavigationEntryScope.episodeListEntry(entries: EntryProviderScope<NavKey>) {
    entries.entry<EpisodeListRoute> { EpisodeListScreen() }
}

@Composable
fun EpisodeListScreen(viewModel: EpisodeListViewModel = koinViewModel()) {
    AppScaffold(
        uiModel = AppScaffoldUiModel(
            topBar = {
                AppTopBar(
                    uiModel = AppTopBarUiModel(
                        title = stringResource(R.string.episode_list_title),
                    ),
                )
            },
            content = {
                StatefulScreen(
                    uiModelHolder = viewModel.uiModelHolder,
                    loading = { EpisodeListLoading() },
                    error = { EpisodeListError(it, onRetry = viewModel::retryLoad) },
                ) { EpisodeListContent(it) }
            },
        ),
    )
}

@Composable
internal fun EpisodeListContent(model: EpisodeListContentUiModel) {
    if (model.episodes.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            EmptyState(
                uiModel = EmptyStateUiModel(
                    title = stringResource(R.string.episode_list_empty_title),
                    body = stringResource(R.string.episode_list_empty_text),
                ),
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(Spacing.medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.small),
    ) {
        items(model.episodes, key = { episode -> episode.id }) { episode ->
            DetailCard(
                uiModel = DetailCardUiModel(
                    title = episode.name,
                    subtitle = episode.airDate ?: stringResource(R.string.episode_list_unknown_date),
                    footerLabel = episode.code,
                ),
            )
        }
    }
}

@Composable
internal fun EpisodeListLoading() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        EpisodeLoading(stringResource(R.string.episode_list_loading))
    }
}

@Composable
internal fun EpisodeListError(error: EpisodeListErrorUiModel, onRetry: () -> Unit) {
    val title = when (error) {
        EpisodeListErrorUiModel.EpisodesLoadFailed -> stringResource(R.string.episode_list_error_title)
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        RetryableErrorState(
            uiModel = RetryableErrorStateUiModel(
                title = title,
                body = stringResource(R.string.episode_list_error_text),
                retryLabel = stringResource(R.string.episode_list_retry),
                onRetry = onRetry,
                retryBackgroundImageUrl = RETRY_BACKGROUND_URL,
            ),
        )
    }
}

@Composable
private fun EpisodeLoading(label: String) {
    Column(
        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.small),
    ) {
        CircularProgressIndicator()
        BodyText(uiModel = BodyTextUiModel(text = label, textAlign = TextAlign.Center))
    }
}
