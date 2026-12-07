package com.hilgers.designsystem.atoms

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import com.hilgers.designsystem.ComponentPreview
import com.hilgers.designsystem.Preview
import com.hilgers.designsystem.theme.Spacing

enum class ImageSize(val dimension: Dp) {
    Small(48.dp),
    Medium(96.dp),
    Large(160.dp),
    ExtraLarge(240.dp),
}

data class SizedImageUiModel(
    val painter: Painter,
    val contentDescription: String?,
    val size: ImageSize,
    val contentScale: ContentScale = ContentScale.Fit,
)

@Composable
fun SizedImage(
    uiModel: SizedImageUiModel,
    modifier: Modifier = Modifier,
) = with(uiModel) {
    Image(
        painter = painter,
        contentDescription = contentDescription,
        modifier = modifier.size(size.dimension),
        contentScale = contentScale,
    )
}

@ComponentPreview
@Composable
internal fun SizedImagePreview() = Preview {
    val image = ColorPainter(MaterialTheme.colorScheme.primaryContainer)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.small),
    ) {
        for (size in ImageSize.entries) {
            LabelText(text = size.name)
            SizedImage(
                uiModel = SizedImageUiModel(
                    painter = image,
                    contentDescription = "Gallery",
                    size = size,
                ),
            )
        }
    }
}
