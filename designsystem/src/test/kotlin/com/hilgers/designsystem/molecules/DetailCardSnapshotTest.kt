package com.hilgers.designsystem.molecules

import com.hilgers.designsystem.PreviewSnapshots
import org.junit.Rule
import org.junit.Test

class DetailCardSnapshotTest {
    @get:Rule
    val snapshots = PreviewSnapshots()

    @Test
    fun rendersPreview() = snapshots.capture { DetailCardPreview() }
}
