package com.hilgers.designsystem.atoms

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import com.hilgers.designsystem.ComponentPreview
import com.hilgers.designsystem.Preview

data class PrimaryButtonUiModel(
    val text: String,
    val onClick: () -> Unit,
    val backgroundImageUrl: String? = null,
)

@Composable
fun PrimaryButton(
    uiModel: PrimaryButtonUiModel,
    modifier: Modifier = Modifier,
) = with(uiModel) {
    if (backgroundImageUrl == null) {
        Button(onClick = onClick, modifier = modifier) {
            Text(text = text)
        }
    } else {
        Button(
            onClick = onClick,
            modifier = modifier,
            contentPadding = PaddingValues(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White,
            ),
        ) {
            Box(contentAlignment = Alignment.Center) {
                CoilImage(
                    uiModel = CoilImageUiModel(url = backgroundImageUrl),
                    modifier = Modifier.matchParentSize().alpha(0.35f),
                )
                Text(text = text, modifier = Modifier.padding(ButtonDefaults.ContentPadding))
            }
        }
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
