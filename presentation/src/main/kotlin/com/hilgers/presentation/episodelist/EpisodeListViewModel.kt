package com.hilgers.presentation.episodelist

import androidx.lifecycle.viewModelScope
import com.hilgers.domain.episode.ClearEpisodesUseCase
import com.hilgers.domain.episode.Episode
import com.hilgers.domain.episode.GetEpisodesUseCase
import com.hilgers.domain.episode.LoadEpisodesUseCase
import com.hilgers.domain.episode.LoadFirstEpisodesIfMissingUseCase
import com.hilgers.domain.episode.RefreshEpisodesUseCase
import com.hilgers.domain.pagination.Page
import com.hilgers.presentation.base.LoadOperation
import com.hilgers.presentation.base.LoadingOperations
import com.hilgers.presentation.base.StatefulViewModel
import com.hilgers.presentation.base.UiState
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class EpisodeListViewModel(
    private val getEpisodesUseCase: GetEpisodesUseCase,
    private val loadEpisodesUseCase: LoadEpisodesUseCase,
    private val loadFirstEpisodesIfMissingUseCase: LoadFirstEpisodesIfMissingUseCase,
    private val clearEpisodesUseCase: ClearEpisodesUseCase,
    private val refreshEpisodesUseCase: RefreshEpisodesUseCase,
) : StatefulViewModel<EpisodeListContentUiModel, EpisodeListErrorUiModel>() {
    private val loadOperation = LoadOperation(viewModelScope)
    private val error = MutableStateFlow<EpisodeListErrorUiModel?>(null)
    private val refreshFailed = MutableStateFlow(false)
    private val episodeUiModels = getEpisodesUseCase()
        .onStart { loadFirstEpisodesIfMissingUseCase() }
        .map<Page<Episode>, EpisodeListContentUiModel?> { page ->
            EpisodeListContentUiModel(
                episodes = page.items.map(::toUiModel),
                hasMore = page.info.hasMore,
            )
        }
        .retryWhen { cause, _ ->
            if (cause is CancellationException) throw cause
            error.value = EpisodeListErrorUiModel.WatchFailed
            emit(null)
            error.first { it != EpisodeListErrorUiModel.WatchFailed }
            true
        }

    override val screenState = combine(
        episodeUiModels,
        error,
        refreshFailed,
        loadOperation.state,
        ::buildScreenState,
    ).stateIn(viewModelScope, SharingStarted.Lazily, UiState.Loading)

    private fun buildScreenState(
        content: EpisodeListContentUiModel?,
        error: EpisodeListErrorUiModel?,
        refreshFailed: Boolean,
        operation: LoadingOperations?,
    ): UiState<EpisodeListContentUiModel, EpisodeListErrorUiModel> = when {
        operation == LoadingOperations.Retrying -> UiState.Loading
        error != null -> UiState.Error(error)
        content == null -> UiState.Loading
        else -> UiState.Content(
            content.copy(
                isLoadingMore = operation == LoadingOperations.LoadingMore,
                isRefreshing = operation == LoadingOperations.Refreshing,
                refreshFailed = refreshFailed,
            ),
        )
    }

    override suspend fun clearData() = clearEpisodesUseCase()

    fun loadMore() {
        loadOperation.launch(LoadingOperations.LoadingMore, ::loadPage)
    }

    fun refresh() {
        loadOperation.launch(LoadingOperations.Refreshing) {
            refreshFailed.value = false
            try {
                refreshEpisodesUseCase()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                refreshFailed.value = true
            }
        }
    }

    fun dismissRefreshError() {
        refreshFailed.value = false
    }

    private suspend fun loadPage() {
        try {
            loadEpisodesUseCase().collect()
            error.compareAndSet(EpisodeListErrorUiModel.EpisodesLoadFailed, null)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            error.update { current ->
                if (current == EpisodeListErrorUiModel.WatchFailed) current
                else EpisodeListErrorUiModel.EpisodesLoadFailed
            }
        }
    }

    fun retryLoad() {
        if (loadOperation.state.value != null) return
        when (error.value) {
            EpisodeListErrorUiModel.WatchFailed -> {
                error.compareAndSet(EpisodeListErrorUiModel.WatchFailed, null)
            }
            EpisodeListErrorUiModel.EpisodesLoadFailed -> {
                loadOperation.launch(LoadingOperations.Retrying, ::loadPage)
            }
            null -> Unit
        }
    }

    private fun toUiModel(episode: Episode) = EpisodeUiModel(
        id = episode.id,
        name = episode.name,
        airDate = episode.airDate?.format(DISPLAY_DATE_FORMAT),
        code = episode.code,
        characterIds = episode.characterIds,
    )

    private companion object {
        val DISPLAY_DATE_FORMAT: DateTimeFormatter =
            DateTimeFormatter.ofPattern("dd/MM/uuuu", Locale.ROOT)
    }
}
