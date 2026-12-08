package com.hilgers.presentation.episodelist

import androidx.lifecycle.viewModelScope
import com.hilgers.domain.episode.ClearEpisodesUseCase
import com.hilgers.domain.episode.Episode
import com.hilgers.domain.episode.GetEpisodesUseCase
import com.hilgers.domain.episode.LoadEpisodesUseCase
import com.hilgers.presentation.base.StatefulViewModel
import com.hilgers.presentation.base.UiModelFlowSource
import com.hilgers.presentation.base.UiState
import com.hilgers.presentation.base.toUiModelFlowSource
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class EpisodeListViewModel(
    private val getEpisodesUseCase: GetEpisodesUseCase,
    private val loadEpisodesUseCase: LoadEpisodesUseCase,
    private val clearEpisodesUseCase: ClearEpisodesUseCase,
) : StatefulViewModel<EpisodeListContentUiModel, EpisodeListErrorUiModel>() {
    private val loadError = MutableStateFlow<EpisodeListErrorUiModel?>(null)

    init {
        viewModelScope.launch { refreshData() }
    }

    override fun getSources(): Array<UiModelFlowSource<*, UiState<EpisodeListContentUiModel, EpisodeListErrorUiModel>>> {
        val states = combine(getEpisodesUseCase(), loadError) { episodes, error ->
            if (error == null) {
                UiState.Content(EpisodeListContentUiModel(episodes.map(::toUiModel)))
            } else {
                UiState.Error(error)
            }
        }
        return arrayOf(states toUiModelFlowSource { state, _ -> state })
    }

    override suspend fun clearData() = clearEpisodesUseCase()

    override suspend fun refreshData() {
        loading.value = true
        try {
            loadEpisodesUseCase()
            loadError.value = null
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            loadError.value = EpisodeListErrorUiModel.EpisodesLoadFailed
        } finally {
            loading.value = false
        }
    }

    fun retryLoad() {
        if (loadError.value != null && loading.compareAndSet(expect = false, update = true)) {
            forceRefresh()
        }
    }

    private fun toUiModel(episode: Episode) = EpisodeUiModel(
        id = episode.id,
        name = episode.name,
        airDate = episode.airDate?.format(DISPLAY_DATE_FORMAT),
        code = episode.code,
    )

    private companion object {
        val DISPLAY_DATE_FORMAT: DateTimeFormatter =
            DateTimeFormatter.ofPattern("dd/MM/uuuu", Locale.ROOT)
    }
}
