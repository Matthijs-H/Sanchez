package com.hilgers.designsystem.organisms

import com.hilgers.designsystem.BasePreviewSnapshotTest
import org.junit.Test

class AppTopBarSnapshotTest : BasePreviewSnapshotTest() {
    @Test
    fun rendersPreview() = snapshots.capture {
        AppTopBarPreview()
    }
}
