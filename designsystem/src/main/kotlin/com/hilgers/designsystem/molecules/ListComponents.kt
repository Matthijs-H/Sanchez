package com.hilgers.designsystem.molecules

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.hilgers.designsystem.ComponentPreview
import com.hilgers.designsystem.Preview
import com.hilgers.designsystem.atoms.LabelText
import com.hilgers.designsystem.theme.Spacing

data class ListRowUiModel(
    val title: String,
    val subtitle: String? = null,
    val onClick: (() -> Unit)? = null,
    val leadingContent: (@Composable () -> Unit)? = null,
    val trailingContent: (@Composable () -> Unit)? = null,
)

@Composable
fun ListRow(
    uiModel: ListRowUiModel,
    modifier: Modifier = Modifier,
) = with(uiModel) {
    ListItem(
        headlineContent = { Text(text = title) },
        modifier = if (onClick == null) modifier else modifier.clickable(onClick = onClick),
        supportingContent = subtitle?.let { { Text(text = it) } },
        leadingContent = leadingContent,
        trailingContent = trailingContent,
    )
}

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    LabelText(
        text = title,
        modifier = modifier.semantics { heading() }.padding(Spacing.medium),
    )
}

@Composable
fun ListDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier = modifier)
}

@ComponentPreview
@Composable
internal fun ListRowPreview() = Preview {
    ListRow(
        uiModel = ListRowUiModel(
            title = "Notifications",
            subtitle = "Email and push preferences",
            onClick = {},
        ),
    )
}

@ComponentPreview
@Composable
internal fun SectionHeaderPreview() = Preview {
    SectionHeader(title = "Account")
}

@ComponentPreview
@Composable
internal fun ListDividerPreview() = Preview {
    ListDivider()
}
