package com.hilgers.presentation.characterdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hilgers.designsystem.atoms.BodyText
import com.hilgers.designsystem.atoms.BodyTextUiModel
import com.hilgers.designsystem.atoms.CoilImage
import com.hilgers.designsystem.atoms.CoilImageUiModel
import com.hilgers.designsystem.atoms.H2Text
import com.hilgers.designsystem.atoms.H2TextUiModel
import com.hilgers.designsystem.atoms.IconButton
import com.hilgers.designsystem.atoms.IconButtonUiModel
import com.hilgers.designsystem.atoms.LabelText
import com.hilgers.designsystem.atoms.PrimaryButton
import com.hilgers.designsystem.atoms.PrimaryButtonUiModel
import com.hilgers.designsystem.molecules.KeyValueItem
import com.hilgers.designsystem.molecules.KeyValueItemUiModel
import com.hilgers.designsystem.organisms.AppScaffold
import com.hilgers.designsystem.organisms.AppScaffoldUiModel
import com.hilgers.designsystem.organisms.AppTopBar
import com.hilgers.designsystem.organisms.AppTopBarUiModel
import com.hilgers.designsystem.theme.Spacing
import com.hilgers.presentation.R
import com.hilgers.presentation.base.StateAsScreen
import com.hilgers.presentation.base.UiState
import com.hilgers.presentation.navigation.NavigationEntryScope
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Serializable
internal data class CharacterDetailRoute(val characterId: String) : NavKey

internal fun NavigationEntryScope.characterDetailEntry(entries: EntryProviderScope<NavKey>) {
    entries.entry<CharacterDetailRoute> { route ->
        val viewModel = koinViewModel<CharacterDetailViewModel> { parametersOf(route.characterId) }
        CharacterDetailScreen(viewModel, onBack = goBack())
    }
}

@Composable
private fun CharacterDetailScreen(viewModel: CharacterDetailViewModel, onBack: () -> Unit) {
    val state by viewModel.uiModelHolder.state.collectAsStateWithLifecycle()
    AppScaffold(
        uiModel = AppScaffoldUiModel(
            topBar = {
                AppTopBar(
                    uiModel = AppTopBarUiModel(
                        title = stringResource(R.string.character_detail_title),
                        actions = { CharacterExportAction((state as? UiState.Content)?.model) },
                        navigationIcon = {
                            IconButton(
                                uiModel = IconButtonUiModel(
                                    icon = painterResource(R.drawable.ic_arrow_back),
                                    contentDescription = stringResource(R.string.character_detail_back),
                                    onClick = onBack,
                                ),
                            )
                        },
                    ),
                )
            },
            content = { CharacterDetailState(state, viewModel::retry, viewModel::refresh) },
        ),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CharacterDetailState(
    state: UiState<CharacterDetailContentUiModel, CharacterDetailErrorUiModel>,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
) {
    StateAsScreen(
        state = state,
        loading = {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        },
        error = {
            Column(
                modifier = Modifier.fillMaxSize().padding(Spacing.medium),
                verticalArrangement = Arrangement.spacedBy(Spacing.medium, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BodyText(
                    uiModel = BodyTextUiModel(
                        text = stringResource(R.string.character_detail_error),
                        textAlign = TextAlign.Center,
                    ),
                )
                PrimaryButton(
                    uiModel = PrimaryButtonUiModel(
                        text = stringResource(R.string.character_detail_retry),
                        onClick = onRetry,
                    ),
                )
            }
        },
        content = { model ->
            PullToRefreshBox(
                isRefreshing = model.isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                CharacterDetailContent(model)
            }
        },
    )
}

@Composable
private fun CharacterDetailContent(model: CharacterDetailContentUiModel) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(Spacing.medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.medium),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ) {
            Column(
                modifier = Modifier.padding(Spacing.large),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.small),
            ) {
                model.imageUrl?.takeIf(String::isNotBlank)?.let { imageUrl ->
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        CoilImage(
                            uiModel = CoilImageUiModel(url = imageUrl),
                            modifier = Modifier.size(144.dp).clip(MaterialTheme.shapes.large),
                        )
                    }
                }
                if (model.name.isNotBlank()) {
                    H2Text(uiModel = H2TextUiModel(text = model.name, textAlign = TextAlign.Center))
                }
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ) {
                    LabelText(
                        text = stringResource(R.string.character_detail_id, model.id),
                        modifier = Modifier.padding(horizontal = Spacing.small, vertical = Spacing.extraSmall),
                    )
                }
            }
        }

        val details = listOfNotNull(
            optionalCharacterFact(stringResource(R.string.character_detail_species), model.species),
            optionalCharacterFact(stringResource(R.string.character_detail_status), model.status),
            optionalCharacterFact(stringResource(R.string.character_detail_origin), model.originName),
            optionalCharacterFact(stringResource(R.string.character_detail_episode_appearances), stringResource(R.string.character_detail_episode_count, model.episodeCount),),
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                modifier = Modifier.padding(Spacing.medium),
                verticalArrangement = Arrangement.spacedBy(Spacing.small),
            ) {
                details.forEachIndexed { index, detail ->
                    if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    KeyValueItem(uiModel = detail)
                }
            }
        }
    }
}

private fun optionalCharacterFact(label: String, value: String?): KeyValueItemUiModel? =
    value?.takeIf(String::isNotBlank)?.let { KeyValueItemUiModel(label, it) }
