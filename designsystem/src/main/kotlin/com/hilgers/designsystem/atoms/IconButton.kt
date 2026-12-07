package com.hilgers.designsystem.atoms

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton as MaterialIconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import com.hilgers.designsystem.ComponentPreview
import com.hilgers.designsystem.Preview

data class IconButtonUiModel(
    val icon: Painter,
    val contentDescription: String,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
)

@Composable
fun IconButton(
    uiModel: IconButtonUiModel,
    modifier: Modifier = Modifier,
) = with(uiModel) {
    MaterialIconButton(onClick = onClick, modifier = modifier, enabled = enabled) {
        Icon(painter = icon, contentDescription = contentDescription)
    }
}

@ComponentPreview
@Composable
internal fun IconButtonPreview() = Preview {
    IconButton(
        uiModel = IconButtonUiModel(
            icon = ColorPainter(Color.Black),
            contentDescription = "More options",
            onClick = {},
        ),
    )
}
