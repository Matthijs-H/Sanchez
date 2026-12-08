package com.hilgers.designsystem

import android.graphics.drawable.ColorDrawable
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import coil3.ImageLoader
import coil3.asImage
import coil3.compose.setSingletonImageLoaderFactory
import com.hilgers.designsystem.theme.AppTheme

@Composable
internal fun Preview(content: @Composable () -> Unit) = AppTheme {
    Surface {
        val drawable = ColorDrawable(Color.Red.copy(alpha = 0.33f).toArgb()).asImage()
        setSingletonImageLoaderFactory { context ->
            ImageLoader.Builder(context)
                .placeholder(drawable)
                .error(drawable)
                .fallback(drawable)
                .build()
        }
        content()
    }
}
