package com.hilgers.designsystem.organisms

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import com.hilgers.designsystem.ComponentPreview
import com.hilgers.designsystem.Preview
import com.hilgers.designsystem.atoms.IconButton
import com.hilgers.designsystem.atoms.IconButtonUiModel

data class AppTopBarUiModel(
    val title: String,
    val navigationIcon: @Composable () -> Unit = {},
    val actions: @Composable RowScope.() -> Unit = {},
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    uiModel: AppTopBarUiModel,
    modifier: Modifier = Modifier,
) = with(uiModel) {
    TopAppBar(
        title = { Text(text = title) },
        modifier = modifier,
        navigationIcon = navigationIcon,
        actions = actions,
    )
}

@ComponentPreview
@Composable
internal fun AppTopBarPreview() = Preview {
    AppTopBar(
        uiModel = AppTopBarUiModel(
            title = "Settings",
            actions = {
                IconButton(
                    uiModel = IconButtonUiModel(
                        icon = ColorPainter(Color.Black),
                        contentDescription = "More options",
                        onClick = {},
                    ),
                )
            },
        ),
    )
}
