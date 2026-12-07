package com.hilgers.designsystem.molecules

import com.hilgers.designsystem.BasePreviewSnapshotTest
import org.junit.Test

class RetryableErrorStateSnapshotTest : BasePreviewSnapshotTest() {
    @Test
    fun rendersPreview() = snapshots.capture {
        RetryableErrorStatePreview()
    }
}
