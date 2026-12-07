package com.hilgers.designsystem

import android.content.res.Configuration.UI_MODE_NIGHT_NO
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "100%", group = "Light", uiMode = UI_MODE_NIGHT_NO, fontScale = 1f, device = Devices.PIXEL_5, showSystemUi = true)
@Preview(name = "130%", group = "Light", uiMode = UI_MODE_NIGHT_NO, fontScale = 1.3f, device = Devices.PIXEL_5, showSystemUi = true)
@Preview(name = "200%", group = "Light", uiMode = UI_MODE_NIGHT_NO, fontScale = 2f, device = Devices.PIXEL_5, showSystemUi = true)
@Preview(name = "100%", group = "Dark", uiMode = UI_MODE_NIGHT_YES, fontScale = 1f, device = Devices.PIXEL_5, showSystemUi = true)
@Preview(name = "130%", group = "Dark", uiMode = UI_MODE_NIGHT_YES, fontScale = 1.3f, device = Devices.PIXEL_5, showSystemUi = true)
@Preview(name = "200%", group = "Dark", uiMode = UI_MODE_NIGHT_YES, fontScale = 2f, device = Devices.PIXEL_5, showSystemUi = true)
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.BINARY)
internal annotation class PagePreview
