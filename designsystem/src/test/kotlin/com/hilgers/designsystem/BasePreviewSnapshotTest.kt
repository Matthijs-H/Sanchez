package com.hilgers.designsystem

import org.junit.Rule

abstract class BasePreviewSnapshotTest(isPage: Boolean = false) {
    @get:Rule
    val snapshots = PreviewSnapshots(isPage = isPage)
}
