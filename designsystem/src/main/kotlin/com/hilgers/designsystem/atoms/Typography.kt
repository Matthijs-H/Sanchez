package com.hilgers.designsystem.atoms

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.hilgers.designsystem.ComponentPreview
import com.hilgers.designsystem.Preview

data class H1TextUiModel(
    val text: String,
    val textAlign: TextAlign? = null,
)

@Composable
fun H1Text(
    uiModel: H1TextUiModel,
    modifier: Modifier = Modifier,
) = with(uiModel) {
    Text(
        text = text,
        modifier = modifier.semantics { heading() },
        style = MaterialTheme.typography.headlineLarge,
        textAlign = textAlign,
    )
}

data class H2TextUiModel(
    val text: String,
    val textAlign: TextAlign? = null,
)

@Composable
fun H2Text(
    uiModel: H2TextUiModel,
    modifier: Modifier = Modifier,
) = with(uiModel) {
    Text(
        text = text,
        modifier = modifier.semantics { heading() },
        style = MaterialTheme.typography.headlineMedium,
        textAlign = textAlign,
    )
}

data class BodyTextUiModel(
    val text: String,
    val textAlign: TextAlign? = null,
)

@Composable
fun BodyText(
    uiModel: BodyTextUiModel,
    modifier: Modifier = Modifier,
) = with(uiModel) {
    Text(text = text, modifier = modifier, style = MaterialTheme.typography.bodyMedium, textAlign = textAlign)
}

data class BoldTextUiModel(
    val text: String,
    val textAlign: TextAlign? = null,
)

@Composable
fun BoldText(
    uiModel: BoldTextUiModel,
    modifier: Modifier = Modifier,
) = with(uiModel) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold,
        textAlign = textAlign,
    )
}

data class SubtextUiModel(
    val text: String,
    val textAlign: TextAlign? = null,
)

@Composable
fun Subtext(
    uiModel: SubtextUiModel,
    modifier: Modifier = Modifier,
) = with(uiModel) {
    Text(
        text = text,
        modifier = modifier,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodySmall,
        textAlign = textAlign,
    )
}

@Composable
fun LabelText(text: String, modifier: Modifier = Modifier) {
    Text(text = text, modifier = modifier, style = MaterialTheme.typography.labelLarge)
}

@ComponentPreview
@Composable
internal fun H1TextPreview() = Preview {
    H1Text(uiModel = H1TextUiModel(text = "Main heading"))
}

@ComponentPreview
@Composable
internal fun H2TextPreview() = Preview {
    H2Text(uiModel = H2TextUiModel(text = "Section heading"))
}

@ComponentPreview
@Composable
internal fun BodyTextPreview() = Preview {
    BodyText(uiModel = BodyTextUiModel(text = "Body text can wrap across several lines as the font scale increases."))
}

@ComponentPreview
@Composable
internal fun BoldTextPreview() = Preview {
    BoldText(uiModel = BoldTextUiModel(text = "Important information"))
}

@ComponentPreview
@Composable
internal fun SubtextPreview() = Preview {
    Subtext(uiModel = SubtextUiModel(text = "Supporting text"))
}

@ComponentPreview
@Composable
internal fun LabelTextPreview() = Preview {
    LabelText(text = "Delivery address")
}
