package com.hilgers.designsystem.organisms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.hilgers.designsystem.atoms.PrimaryButton
import com.hilgers.designsystem.atoms.PrimaryButtonUiModel
import com.hilgers.designsystem.atoms.SecondaryButton
import com.hilgers.designsystem.atoms.SecondaryButtonUiModel
import com.hilgers.designsystem.ComponentPreview
import com.hilgers.designsystem.Preview
import com.hilgers.designsystem.theme.Spacing

data class FooterAction(
    val text: String,
    val onClick: () -> Unit,
)

data class FooterUiModel(
    val primaryAction: FooterAction,
    val secondaryAction: FooterAction? = null,
)

@Composable
fun Footer(
    uiModel: FooterUiModel,
    modifier: Modifier = Modifier,
) = with(uiModel) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.small),
    ) {
        PrimaryButton(
            uiModel = PrimaryButtonUiModel(
                text = primaryAction.text,
                onClick = primaryAction.onClick,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        if (secondaryAction != null) {
            SecondaryButton(
                uiModel = SecondaryButtonUiModel(
                    text = secondaryAction.text,
                    onClick = secondaryAction.onClick,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@ComponentPreview
@Composable
internal fun FooterPreview() = Preview {
    Footer(
        uiModel = FooterUiModel(
            primaryAction = FooterAction(text = "Continue", onClick = {}),
            secondaryAction = FooterAction(text = "Not now", onClick = {}),
        ),
    )
}
