package com.hilgers.designsystem.atoms

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage

data class CoilImageUiModel(
    val url: String,
    val contentDescription: String? = null,
    val contentScale: ContentScale = ContentScale.Crop,
)

@Composable
fun CoilImage(uiModel: CoilImageUiModel, modifier: Modifier = Modifier) {
    AsyncImage(
        model = uiModel.url,
        contentDescription = uiModel.contentDescription,
        contentScale = uiModel.contentScale,
        modifier = modifier,
    )
}
