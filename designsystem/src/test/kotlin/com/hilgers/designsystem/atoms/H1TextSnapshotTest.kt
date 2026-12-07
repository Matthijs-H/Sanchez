package com.hilgers.designsystem.atoms

import com.hilgers.designsystem.BasePreviewSnapshotTest
import org.junit.Test

class H1TextSnapshotTest : BasePreviewSnapshotTest() {
    @Test
    fun rendersPreview() = snapshots.capture {
        H1TextPreview()
    }
}
