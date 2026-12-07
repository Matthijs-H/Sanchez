package com.hilgers.designsystem

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import com.hilgers.designsystem.theme.AppTheme

@Composable
internal fun Preview(content: @Composable () -> Unit) = AppTheme {
    Surface {
        content()
    }
}
