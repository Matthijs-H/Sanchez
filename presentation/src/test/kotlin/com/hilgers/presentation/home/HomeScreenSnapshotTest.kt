package com.hilgers.presentation.home

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.hilgers.designsystem.theme.AppTheme
import com.hilgers.presentation.base.ErrorState
import com.hilgers.presentation.base.LoadingState
import com.hilgers.presentation.base.StateAsScreen
import com.hilgers.presentation.base.UiState
import org.junit.Rule
import org.junit.Test

class HomeScreenSnapshotTest {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun debugGreeting() = snapshot(UiState.Content(HomeContentUiModel(username = "Debug")))

    @Test
    fun releaseGreeting() = snapshot(UiState.Content(HomeContentUiModel(username = "Release")))

    @Test
    fun loading() = snapshot(UiState.Loading)

    @Test
    fun error() = snapshot(UiState.Error(HomeErrorUiModel.UserLoadFailed))

    private fun snapshot(state: UiState<HomeContentUiModel, HomeErrorUiModel>) {
        paparazzi.snapshot {
            AppTheme(darkTheme = false) {
                StateAsScreen(
                    state = state,
                    loading = { LoadingState() },
                    error = { ErrorState() },
                ) { HomeContent(it) }
            }
        }
    }
}
