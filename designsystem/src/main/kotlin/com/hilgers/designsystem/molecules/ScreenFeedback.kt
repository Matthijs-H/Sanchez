package com.hilgers.designsystem.molecules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.hilgers.designsystem.ComponentPreview
import com.hilgers.designsystem.Preview
import com.hilgers.designsystem.atoms.BodyText
import com.hilgers.designsystem.atoms.BodyTextUiModel
import com.hilgers.designsystem.atoms.H2Text
import com.hilgers.designsystem.atoms.H2TextUiModel
import com.hilgers.designsystem.atoms.PrimaryButton
import com.hilgers.designsystem.atoms.PrimaryButtonUiModel
import com.hilgers.designsystem.theme.Spacing

data class EmptyStateUiModel(
    val title: String,
    val body: String,
)

@Composable
fun EmptyState(
    uiModel: EmptyStateUiModel,
    modifier: Modifier = Modifier,
) = with(uiModel) {
    FeedbackMessage(title = title, body = body, modifier = modifier)
}

data class RetryableErrorStateUiModel(
    val title: String,
    val body: String,
    val retryLabel: String,
    val onRetry: () -> Unit,
    val retryBackgroundImageUrl: String? = null,
)

@Composable
fun RetryableErrorState(
    uiModel: RetryableErrorStateUiModel,
    modifier: Modifier = Modifier,
) = with(uiModel) {
    FeedbackMessage(title = title, body = body, modifier = modifier) {
        PrimaryButton(
            uiModel = PrimaryButtonUiModel(
                text = retryLabel,
                onClick = onRetry,
                backgroundImageUrl = retryBackgroundImageUrl,
            ),
        )
    }
}

@Composable
private fun FeedbackMessage(
    title: String,
    body: String,
    modifier: Modifier,
    action: @Composable () -> Unit = {},
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(Spacing.large),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.medium),
    ) {
        H2Text(uiModel = H2TextUiModel(text = title, textAlign = TextAlign.Center))
        BodyText(uiModel = BodyTextUiModel(text = body, textAlign = TextAlign.Center))
        action()
    }
}

@ComponentPreview
@Composable
internal fun EmptyStatePreview() = Preview {
    EmptyState(uiModel = EmptyStateUiModel(title = "Nothing saved yet", body = "Saved items will appear here."))
}

@ComponentPreview
@Composable
internal fun RetryableErrorStatePreview() = Preview {
    RetryableErrorState(
        uiModel = RetryableErrorStateUiModel(
            title = "Unable to load items",
            body = "Try again in a moment.",
            retryLabel = "Try again",
            onRetry = {},
        ),
    )
}
