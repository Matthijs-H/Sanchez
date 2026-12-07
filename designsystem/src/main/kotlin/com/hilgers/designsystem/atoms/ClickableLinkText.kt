package com.hilgers.designsystem.atoms

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.withLink
import com.hilgers.designsystem.ComponentPreview
import com.hilgers.designsystem.Preview

data class ClickableLinkTextUiModel(
    val text: String,
    val onClick: () -> Unit,
)

@Composable
fun ClickableLinkText(
    uiModel: ClickableLinkTextUiModel,
    modifier: Modifier = Modifier,
) = with(uiModel) {
    val link = LinkAnnotation.Clickable(
        tag = text,
        styles = TextLinkStyles(
            style = SpanStyle(
                color = MaterialTheme.colorScheme.primary,
                textDecoration = TextDecoration.Underline,
            ),
        ),
        linkInteractionListener = { onClick() },
    )
    Text(
        text = buildAnnotatedString { withLink(link) { append(text) } },
        modifier = modifier,
        style = MaterialTheme.typography.bodyMedium,
    )
}

@ComponentPreview
@Composable
internal fun ClickableLinkTextPreview() = Preview {
    ClickableLinkText(uiModel = ClickableLinkTextUiModel(text = "Read the privacy policy", onClick = {}))
}
