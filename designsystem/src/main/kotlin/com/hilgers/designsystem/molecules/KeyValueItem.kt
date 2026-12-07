package com.hilgers.designsystem.molecules

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.hilgers.designsystem.atoms.BodyText
import com.hilgers.designsystem.atoms.BodyTextUiModel
import com.hilgers.designsystem.atoms.SpacerS
import com.hilgers.designsystem.atoms.LabelText
import com.hilgers.designsystem.ComponentPreview
import com.hilgers.designsystem.Preview

data class KeyValueItemUiModel(
    val label: String,
    val value: String,
)

@Composable
fun KeyValueItem(
    uiModel: KeyValueItemUiModel,
    modifier: Modifier = Modifier,
) = with(uiModel) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LabelText(
            text = label,
            modifier = Modifier.weight(1f),
        )
        SpacerS()
        BodyText(
            uiModel = BodyTextUiModel(
                text = value,
                textAlign = TextAlign.End,
            ),
            modifier = Modifier.weight(1f),
        )
    }
}

@ComponentPreview
@Composable
internal fun KeyValueItemPreview() = Preview {
    KeyValueItem(uiModel = KeyValueItemUiModel(label = "Delivery address", value = "12 Market Street"))
}
