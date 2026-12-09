package com.hilgers.presentation.episodelist

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.hilgers.designsystem.theme.AppTheme
import com.hilgers.presentation.base.StateAsScreen
import com.hilgers.presentation.base.UiState
import org.junit.Rule
import org.junit.Test

class CharacterListScreenSnapshotTest {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun episodeList() = snapshot(
        UiState.Content(
            EpisodeListContentUiModel(
                episodes = listOf(EpisodeUiModel("1", "Pilot", "02/12/2013", "S01E01", listOf("101"))),
            ),
        ),
    )

    @Test
    fun emptyEpisodes() = snapshot(UiState.Content(EpisodeListContentUiModel(episodes = emptyList())))

    @Test
    fun loading() = snapshot(UiState.Loading)

    @Test
    fun error() = snapshot(UiState.Error(EpisodeListErrorUiModel.EpisodesLoadFailed))

    private fun snapshot(state: UiState<EpisodeListContentUiModel, EpisodeListErrorUiModel>) {
        paparazzi.snapshot {
            AppTheme(darkTheme = false) {
                StateAsScreen(
                    state = state,
                    loading = { EpisodeListLoading() },
                    error = { EpisodeListError(it, onRetry = {}) },
                ) { EpisodeListContent(it) }
            }
        }
    }
}
