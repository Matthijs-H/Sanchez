package com.hilgers.designsystem.molecules

import com.hilgers.designsystem.BasePreviewSnapshotTest
import org.junit.Test

class SectionHeaderSnapshotTest : BasePreviewSnapshotTest() {
    @Test
    fun rendersPreview() = snapshots.capture {
        SectionHeaderPreview()
    }
}
