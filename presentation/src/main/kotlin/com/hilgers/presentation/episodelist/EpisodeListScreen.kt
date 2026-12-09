package com.hilgers.presentation.episodelist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.hilgers.designsystem.atoms.BodyText
import com.hilgers.designsystem.atoms.BodyTextUiModel
import com.hilgers.designsystem.atoms.BoldText
import com.hilgers.designsystem.atoms.BoldTextUiModel
import com.hilgers.designsystem.atoms.SecondaryButton
import com.hilgers.designsystem.atoms.SecondaryButtonUiModel
import com.hilgers.designsystem.atoms.Subtext
import com.hilgers.designsystem.atoms.SubtextUiModel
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
import com.hilgers.presentation.characterdetail.CharacterDetailRoute
import com.hilgers.presentation.navigation.NavigationEntryScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel

private const val RETRY_BACKGROUND_URL = "https://rickandmortyapi.com/api/character/avatar/1.jpeg"
private const val LOAD_MORE_THRESHOLD = 3

@Serializable
@SerialName("com.hilgers.presentation.home.HomeRoute")
internal data object EpisodeListRoute : NavKey

internal data class OpenCharacter(val id: String)

internal fun NavigationEntryScope.episodeListEntry(entries: EntryProviderScope<NavKey>) {
    entries.entry<EpisodeListRoute> {
        EpisodeListScreen(onOpenCharacter = push { action: OpenCharacter -> CharacterDetailRoute(action.id) })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EpisodeListScreen(
    onOpenCharacter: (OpenCharacter) -> Unit,
    viewModel: EpisodeListViewModel = koinViewModel(),
) {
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
                ) { model ->
                    val snackbarHost = remember { SnackbarHostState() }
                    val refreshErrorMessage = stringResource(R.string.episode_list_refresh_error)
                    LaunchedEffect(model.refreshFailed, refreshErrorMessage) {
                        if (model.refreshFailed) {
                            snackbarHost.showSnackbar(refreshErrorMessage)
                            viewModel.dismissRefreshError()
                        }
                    }
                    PullToRefreshBox(
                        isRefreshing = model.isRefreshing,
                        onRefresh = viewModel::refresh,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        EpisodeListContent(model, viewModel::loadMore, onOpenCharacter)
                        SnackbarHost(hostState = snackbarHost, modifier = Modifier.align(Alignment.BottomCenter))
                    }
                }
            },
        ),
    )
}

@Composable
internal fun EpisodeListContent(
    model: EpisodeListContentUiModel,
    onLoadMore: () -> Unit = {},
    onOpenCharacter: (OpenCharacter) -> Unit = {},
) {
    if (model.episodes.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center,
        ) {
            EmptyState(
                uiModel = EmptyStateUiModel(
                    title = stringResource(R.string.episode_list_empty_title),
                    body = stringResource(R.string.episode_list_empty_text),
                ),
            )
        }
        return
    }

    val listState = rememberLazyListState()
    val currentModel by rememberUpdatedState(model)
    val currentOnLoadMore by rememberUpdatedState(onLoadMore)

    LaunchedEffect(listState) {
        snapshotFlow {
            val episodeCount = currentModel.episodes.size
            val lastVisibleIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
            episodeCount.takeIf {
                currentModel.hasMore && !currentModel.isLoadingMore && !currentModel.isRefreshing &&
                    lastVisibleIndex != null && lastVisibleIndex >= episodeCount - 1 - LOAD_MORE_THRESHOLD
            }
        }.filterNotNull().distinctUntilChanged().collect { currentOnLoadMore() }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(Spacing.medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.small),
    ) {
        items(model.episodes, key = { episode -> episode.id }) { episode ->
            ExpandableEpisode(episode, onOpenCharacter)
        }
        if (model.isLoadingMore) {
            item { EpisodeLoading(stringResource(R.string.episode_list_loading)) }
        } else if (!model.hasMore) {
            item {
                Subtext(
                    uiModel = SubtextUiModel(
                        text = stringResource(R.string.episode_list_footer),
                        textAlign = TextAlign.Center,
                    ),
                    modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.medium),
                )
            }
        }
    }
}

@Composable
private fun ExpandableEpisode(episode: EpisodeUiModel, onOpenCharacter: (OpenCharacter) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Column {
        DetailCard(
            uiModel = DetailCardUiModel(
                title = episode.name,
                subtitle = episode.airDate ?: stringResource(R.string.episode_list_unknown_date),
                footerLabel = episode.code,
                trailingIcon = painterResource(if (expanded) R.drawable.ic_expand_less else R.drawable.ic_expand_more),
            ),
            modifier = Modifier.clickable(
                onClickLabel = stringResource(
                    if (expanded) R.string.episode_list_hide_character_ids
                    else R.string.episode_list_show_character_ids,
                ),
                onClick = { expanded = !expanded },
            ),
        )
        if (expanded) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(top = Spacing.extraSmall),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ) {
                Column(
                    modifier = Modifier.padding(Spacing.medium),
                    verticalArrangement = Arrangement.spacedBy(Spacing.small),
                ) {
                    BoldText(uiModel = BoldTextUiModel(text = stringResource(R.string.episode_list_character_ids)))
                    if (episode.characterIds.isEmpty()) {
                        BodyText(uiModel = BodyTextUiModel(text = stringResource(R.string.episode_list_no_characters)))
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(Spacing.small),
                            verticalArrangement = Arrangement.spacedBy(Spacing.extraSmall),
                            maxItemsInEachRow = 4,
                        ) {
                            episode.characterIds.forEach { id ->
                                SecondaryButton(
                                    uiModel = SecondaryButtonUiModel(id) { onOpenCharacter(OpenCharacter(id)) },
                                    modifier = Modifier.widthIn(min = 64.dp),
                                )
                            }
                        }
                    }
                }
            }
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
    val message = when (error) {
        EpisodeListErrorUiModel.EpisodesLoadFailed -> R.string.episode_list_error_text
        EpisodeListErrorUiModel.WatchFailed -> R.string.episode_list_watch_error_text
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        RetryableErrorState(
            uiModel = RetryableErrorStateUiModel(
                title = stringResource(R.string.episode_list_error_title),
                body = stringResource(message),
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
        modifier = Modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.small),
    ) {
        CircularProgressIndicator()
        BodyText(uiModel = BodyTextUiModel(text = label, textAlign = TextAlign.Center))
    }
}
