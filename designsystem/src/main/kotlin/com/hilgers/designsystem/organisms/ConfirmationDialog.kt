package com.hilgers.designsystem.organisms

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.hilgers.designsystem.ComponentPreview
import com.hilgers.designsystem.Preview

data class ConfirmationDialogUiModel(
    val title: String,
    val body: String,
    val confirmLabel: String,
    val dismissLabel: String,
    val onConfirm: () -> Unit,
    val onDismiss: () -> Unit,
)

@Composable
fun ConfirmationDialog(
    uiModel: ConfirmationDialogUiModel,
    modifier: Modifier = Modifier,
) = with(uiModel) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = { Text(text = title) },
        text = { Text(text = body) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(text = confirmLabel) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(text = dismissLabel) } },
    )
}

@ComponentPreview
@Composable
internal fun ConfirmationDialogPreview() = Preview {
    ConfirmationDialog(
        uiModel = ConfirmationDialogUiModel(
            title = "Delete item?",
            body = "This item will be removed from your saved list.",
            confirmLabel = "Delete",
            dismissLabel = "Cancel",
            onConfirm = {},
            onDismiss = {},
        ),
    )
}
