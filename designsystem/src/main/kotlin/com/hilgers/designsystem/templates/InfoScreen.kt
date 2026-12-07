package com.hilgers.designsystem.templates

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.hilgers.designsystem.atoms.BodyText
import com.hilgers.designsystem.atoms.BodyTextUiModel
import com.hilgers.designsystem.atoms.H2Text
import com.hilgers.designsystem.atoms.H2TextUiModel
import com.hilgers.designsystem.atoms.ImageSize
import com.hilgers.designsystem.atoms.SizedImage
import com.hilgers.designsystem.atoms.SizedImageUiModel
import com.hilgers.designsystem.organisms.Footer
import com.hilgers.designsystem.organisms.FooterUiModel
import com.hilgers.designsystem.organisms.FooterAction
import com.hilgers.designsystem.PagePreview
import com.hilgers.designsystem.theme.AppTheme
import com.hilgers.designsystem.theme.Spacing

data class InfoScreenTemplateUiModel(
    val image: Painter,
    val imageContentDescription: String?,
    val title: String,
    val body: String,
    val primaryAction: FooterAction,
    val secondaryAction: FooterAction? = null,
    val imageSize: ImageSize = ImageSize.Large,
)

@Composable
fun InfoScreenTemplate(
    uiModel: InfoScreenTemplateUiModel,
    modifier: Modifier = Modifier,
) = with(uiModel) {
    Surface(modifier = modifier.fillMaxSize()) {

        Column(
            modifier = Modifier.fillMaxSize().padding(Spacing.large),
            verticalArrangement = Arrangement.spacedBy(Spacing.large),
        ) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.medium),
            ) {
                SizedImage(
                    uiModel = SizedImageUiModel(
                        painter = image,
                        contentDescription = imageContentDescription,
                        size = imageSize,
                    ),
                )
                H2Text(uiModel = H2TextUiModel(text = title, textAlign = TextAlign.Center))
                BodyText(uiModel = BodyTextUiModel(text = body, textAlign = TextAlign.Center))
            }
            Footer(uiModel = FooterUiModel(primaryAction = primaryAction, secondaryAction = secondaryAction))
        }
    }
}

@PagePreview
@Composable
internal fun InfoScreenTemplatePreview() {
    InfoScreenExample()
}

@PagePreview
@Composable
internal fun InfoScreenTemplateWithSecondaryActionPreview() {
    InfoScreenExample(secondaryAction = FooterAction(text = "Skip for now", onClick = {}))
}

@Composable
private fun InfoScreenExample(secondaryAction: FooterAction? = null) {
    AppTheme {
        InfoScreenTemplate(
            uiModel = InfoScreenTemplateUiModel(
                image = ColorPainter(MaterialTheme.colorScheme.primaryContainer),
                imageContentDescription = null,
                title = "Choose a profile photo",
                body = "Add a photo so people can recognize you. You can change it later in settings.",
                primaryAction = FooterAction(text = "Choose a photo", onClick = {}),
                secondaryAction = secondaryAction,
            ),
        )
    }
}
