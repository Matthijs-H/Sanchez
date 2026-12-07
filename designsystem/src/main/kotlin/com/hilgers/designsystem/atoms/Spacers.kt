package com.hilgers.designsystem.atoms

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.hilgers.designsystem.ComponentPreview
import com.hilgers.designsystem.Preview
import com.hilgers.designsystem.theme.Spacing

@Composable
fun SpacerXS() {
    Spacer(Modifier.size(Spacing.extraSmall))
}

@Composable
fun SpacerS() {
    Spacer(Modifier.size(Spacing.small))
}

@Composable
fun SpacerM() {
    Spacer(Modifier.size(Spacing.medium))
}

@Composable
fun SpacerL() {
    Spacer(Modifier.size(Spacing.large))
}


@ComponentPreview
@Composable
internal fun VerticalSpacerPreview() = Preview {
    Column {
        BodyText(uiModel = BodyTextUiModel(text = "Above"))
        SpacerL()
        BodyText(uiModel = BodyTextUiModel(text = "Below"))
    }
}

@ComponentPreview
@Composable
internal fun HorizontalSpacerPreview() = Preview {
    Row {
        BodyText(uiModel = BodyTextUiModel(text = "Start"))
        SpacerL()
        BodyText(uiModel = BodyTextUiModel(text = "End"))
    }
}
