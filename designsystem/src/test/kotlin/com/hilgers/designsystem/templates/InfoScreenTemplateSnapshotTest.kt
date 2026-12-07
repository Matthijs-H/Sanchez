package com.hilgers.designsystem.templates

import com.hilgers.designsystem.BasePreviewSnapshotTest
import org.junit.Test

class InfoScreenTemplateSnapshotTest : BasePreviewSnapshotTest(isPage = true) {
    @Test
    fun rendersPreview() = snapshots.capture {
        InfoScreenTemplatePreview()
    }

    @Test
    fun rendersPreviewWithSecondaryAction() = snapshots.capture {
        InfoScreenTemplateWithSecondaryActionPreview()
    }
}
