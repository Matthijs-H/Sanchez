package com.hilgers.presentation.base

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hilgers.designsystem.atoms.BodyText
import com.hilgers.designsystem.atoms.BodyTextUiModel
import com.hilgers.designsystem.atoms.H2Text
import com.hilgers.designsystem.atoms.H2TextUiModel
import com.hilgers.designsystem.theme.Spacing
import com.hilgers.presentation.R

@Composable
fun <Content : ScreenContentUiModel, Failure : ScreenErrorUiModel> StatefulScreen(
    uiModelHolder: RefreshableUIModelHolder<UiState<Content, Failure>>,
    loading: @Composable () -> Unit = { LoadingState() },
    error: @Composable (Failure) -> Unit = { ErrorState() },
    content: @Composable (Content) -> Unit,
) {
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        uiModelHolder.refresh(forceRefresh = false)
    }
    val state by uiModelHolder.state.collectAsStateWithLifecycle()
    StateAsScreen(state = state, loading = loading, error = error, content = content)
}

@Composable
fun <Content : ScreenContentUiModel, Failure : ScreenErrorUiModel> StateAsScreen(
    state: UiState<Content, Failure>,
    loading: @Composable () -> Unit,
    error: @Composable (Failure) -> Unit,
    content: @Composable (Content) -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        when (state) {
            UiState.Loading -> loading()
            is UiState.Content<Content> -> content(state.model)
            is UiState.Error<Failure> -> error(state.model)
        }
    }
}


@Composable
internal fun LoadingState() {
    CircularProgressIndicator()
}

@Composable
internal fun ErrorState() {
    ScreenMessage(
        title = stringResource(R.string.generic_error_title),
        text = stringResource(R.string.generic_error_text),
    )
}

@Composable
internal fun ScreenMessage(
    title: String?,
    text: String?,
    leadingContent: @Composable () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Spacing.large),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.medium, Alignment.CenterVertically),
    ) {
        leadingContent()
        if (title != null) {
            H2Text(
                uiModel = H2TextUiModel(
                    text = title,
                    textAlign = TextAlign.Center,
                ),
            )
        }
        if (text != null) {
            BodyText(
                uiModel = BodyTextUiModel(
                    text = text,
                    textAlign = TextAlign.Center,
                ),
            )
        }
    }
}
