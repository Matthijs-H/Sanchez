package com.hilgers.designsystem.organisms

import com.hilgers.designsystem.BasePreviewSnapshotTest
import org.junit.Test

class ConfirmationDialogSnapshotTest : BasePreviewSnapshotTest() {
    @Test
    fun rendersPreview() = snapshots.capture {
        ConfirmationDialogPreview()
    }
}
