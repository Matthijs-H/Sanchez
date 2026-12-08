package com.hilgers.presentation.home

import com.hilgers.domain.episode.Episode
import com.hilgers.domain.episode.GetEpisodesUseCase
import com.hilgers.presentation.base.StatefulViewModel
import com.hilgers.presentation.base.UiState
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class HomeViewModel(
    private val getEpisodesUseCase: GetEpisodesUseCase,
) : StatefulViewModel<HomeContentUiModel, HomeErrorUiModel>() {
    override suspend fun getRefreshData(forceRefresh: Boolean): HomeContentUiModel {
        val current = uiModelHolder.state.value
        if (!forceRefresh && current is UiState.Content) return current.model

        return HomeContentUiModel(episodes = getEpisodesUseCase().map(::toUiModel))
    }

    override fun getRefreshError(exception: Exception) = HomeErrorUiModel.EpisodesLoadFailed

    fun retryLoad() {
        if (uiModelHolder.state.value !is UiState.Error) return
        updateUiModel(UiState.Loading)
        refreshableUiModelHolder.refresh(forceRefresh = true)
    }

    private fun toUiModel(episode: Episode) = EpisodeUiModel(
        id = episode.id,
        name = episode.name,
        airDate = episode.airDate?.format(DISPLAY_DATE_FORMAT),
        code = episode.code,
    )

    private companion object {
        val DISPLAY_DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/uuuu", Locale.ROOT)
    }
}
