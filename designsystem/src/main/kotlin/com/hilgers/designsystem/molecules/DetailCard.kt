package com.hilgers.designsystem.molecules

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.medium)
            ) {
                BoldText(uiModel = BoldTextUiModel(text = uiModel.title))
                Subtext(
                    uiModel = SubtextUiModel(text = uiModel.subtitle),
                    modifier = Modifier.padding(top = Spacing.extraSmall),
                )
                LabelText(
                    text = uiModel.footerLabel,
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(top = Spacing.small),

                    )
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
