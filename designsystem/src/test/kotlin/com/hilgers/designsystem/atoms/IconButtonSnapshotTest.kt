package com.hilgers.designsystem.atoms

import com.hilgers.designsystem.BasePreviewSnapshotTest
import org.junit.Test

class IconButtonSnapshotTest : BasePreviewSnapshotTest() {
    @Test
    fun rendersPreview() = snapshots.capture {
        IconButtonPreview()
    }
}
