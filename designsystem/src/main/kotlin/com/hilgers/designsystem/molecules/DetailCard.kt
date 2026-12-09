package com.hilgers.designsystem.molecules

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.semantics
import com.hilgers.designsystem.ComponentPreview
import com.hilgers.designsystem.Preview
import com.hilgers.designsystem.atoms.BoldText
import com.hilgers.designsystem.atoms.BoldTextUiModel
import com.hilgers.designsystem.atoms.CoilImage
import com.hilgers.designsystem.atoms.CoilImageUiModel
import com.hilgers.designsystem.atoms.LabelText
import com.hilgers.designsystem.atoms.Subtext
import com.hilgers.designsystem.atoms.SubtextUiModel
import com.hilgers.designsystem.theme.Spacing

data class DetailCardUiModel(
    val title: String,
    val subtitle: String,
    val footerLabel: String,
    val asyncImageUiModel: CoilImageUiModel? = null,
    val trailingIcon: Painter? = null,
)

@Composable
fun DetailCard(uiModel: DetailCardUiModel, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Box {
            uiModel.asyncImageUiModel?.let {
                CoilImage(
                    uiModel = it,
                    modifier = modifier.matchParentSize()
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.medium),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    BoldText(uiModel = BoldTextUiModel(text = uiModel.title))
                    Subtext(
                        uiModel = SubtextUiModel(text = uiModel.subtitle),
                        modifier = Modifier.padding(top = Spacing.extraSmall),
                    )
                    Surface(
                        modifier = Modifier.padding(top = Spacing.small),
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    ) {
                        LabelText(
                            text = uiModel.footerLabel,
                            modifier = Modifier.padding(horizontal = Spacing.small, vertical = Spacing.extraSmall),
                        )
                    }
                }
                uiModel.trailingIcon?.let {
                    Icon(
                        painter = it,
                        contentDescription = null,
                        modifier = Modifier.padding(start = Spacing.small),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@ComponentPreview
@Composable
internal fun DetailCardPreview() = Preview {
    DetailCard(
        uiModel = DetailCardUiModel(
            title = "A title that can wrap onto another line",
            subtitle = "02/12/2013",
            footerLabel = "S01E01",
            asyncImageUiModel = null
        ),
    )
}

@ComponentPreview
@Composable
internal fun DetailCardWithImagePreview() = Preview {
    DetailCard(
        uiModel = DetailCardUiModel(
            title = "A title that can wrap onto another line",
            subtitle = "02/12/2013",
            footerLabel = "S01E01",
            asyncImageUiModel = CoilImageUiModel(url = "https://picsum.photos/200/300")
        ),
    )
}
