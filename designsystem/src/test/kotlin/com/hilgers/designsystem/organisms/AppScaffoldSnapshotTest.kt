package com.hilgers.designsystem.organisms

import com.hilgers.designsystem.BasePreviewSnapshotTest
import org.junit.Test

class AppScaffoldSnapshotTest : BasePreviewSnapshotTest(isPage = true) {
    @Test
    fun rendersPreview() = snapshots.capture {
        AppScaffoldPreview()
    }
}
