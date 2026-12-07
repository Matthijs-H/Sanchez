package com.hilgers.designsystem.organisms

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.hilgers.designsystem.PagePreview
import com.hilgers.designsystem.atoms.BodyText
import com.hilgers.designsystem.atoms.BodyTextUiModel
import com.hilgers.designsystem.theme.AppTheme
import com.hilgers.designsystem.theme.Spacing

data class AppScaffoldUiModel(
    val topBar: @Composable () -> Unit = {},
    val content: @Composable () -> Unit,
)

@Composable
fun AppScaffold(
    uiModel: AppScaffoldUiModel,
    modifier: Modifier = Modifier,
) = with(uiModel) {
    Scaffold(
        modifier = modifier,
        topBar = topBar,
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().padding(innerPadding).consumeWindowInsets(innerPadding)) {
            content()
        }
    }
}

@PagePreview
@Composable
internal fun AppScaffoldPreview() {
    AppTheme {
        AppScaffold(
            uiModel = AppScaffoldUiModel(
                topBar = { AppTopBar(uiModel = AppTopBarUiModel(title = "Profile")) },
                content = {
                    BodyText(
                        uiModel = BodyTextUiModel(text = "Your profile details"),
                        modifier = Modifier.padding(Spacing.medium),
                    )
                },
            ),
        )
    }
}
