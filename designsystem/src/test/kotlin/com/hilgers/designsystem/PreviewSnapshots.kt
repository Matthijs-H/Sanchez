package com.hilgers.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.ide.common.rendering.api.SessionParams.RenderingMode
import com.android.resources.Density
import com.android.resources.NightMode
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement

class PreviewSnapshots(isPage: Boolean = false) : TestRule {
    private val paparazzi = Paparazzi(
        showSystemUi = isPage,
        renderingMode = if (isPage) RenderingMode.NORMAL else RenderingMode.V_SCROLL,
    )
    private val device = if (isPage) {
        DeviceConfig.PIXEL_5
    } else {
        DeviceConfig.PIXEL_5.copy(screenWidth = 360, screenHeight = 800, density = Density.MEDIUM)
    }

    override fun apply(base: Statement, description: Description): Statement =
        paparazzi.apply(base, description)

    fun capture(animationMillis: Long = 0, content: @Composable () -> Unit) {
        for ((theme, nightMode) in themes) {
            for ((fontScale, percent) in fontScales) {
                paparazzi.unsafeUpdateConfig(
                    deviceConfig = device.copy(nightMode = nightMode, fontScale = fontScale),
                )
                val name = "${theme}_${percent}"
                if (animationMillis > 0) {
                    // Animated previews can need more than the first frame to become visible.
                    val view = ComposeView(paparazzi.context).apply { setContent(content) }
                    paparazzi.gif(view, name, 0, animationMillis, 20)
                } else {
                    paparazzi.snapshot(name = name, composable = content)
                }
            }
        }
    }

    private companion object {
        val themes = listOf("light" to NightMode.NOTNIGHT, "dark" to NightMode.NIGHT)
        val fontScales = listOf(1f to 100, 1.3f to 130, 2f to 200)
    }
}
