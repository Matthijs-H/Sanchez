package com.hilgers.designsystem.atoms

import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.hilgers.designsystem.ComponentPreview
import com.hilgers.designsystem.Preview

data class PrimaryButtonUiModel(
    val text: String,
    val onClick: () -> Unit,
)

@Composable
fun PrimaryButton(
    uiModel: PrimaryButtonUiModel,
    modifier: Modifier = Modifier,
) = with(uiModel) {
    Button(onClick = onClick, modifier = modifier) {
        Text(text = text)
    }
}

data class SecondaryButtonUiModel(
    val text: String,
    val onClick: () -> Unit,
)

@Composable
fun SecondaryButton(
    uiModel: SecondaryButtonUiModel,
    modifier: Modifier = Modifier,
) = with(uiModel) {
    OutlinedButton(onClick = onClick, modifier = modifier) {
        Text(text = text)
    }
}

@ComponentPreview
@Composable
internal fun PrimaryButtonPreview() = Preview {
    PrimaryButton(uiModel = PrimaryButtonUiModel(text = "Continue", onClick = {}))
}

@ComponentPreview
@Composable
internal fun SecondaryButtonPreview() = Preview {
    SecondaryButton(uiModel = SecondaryButtonUiModel(text = "Go back", onClick = {}))
}
