package com.pennywiseai.tracker.presentation.common

import com.lemonappdev.konsist.api.Konsist
import org.junit.Assert.assertFalse
import org.junit.Ignore
import org.junit.Test

/**
 * Rule R6 (T03): Doni has no Pro, so a CSV export writes every selected row, not the
 * first 100. The cap is decided inside the dialog's composable, which the app's unit
 * tests can't run (no Robolectric, no Compose test rule), so this reads its source.
 */
class CsvExportWithoutProTest {
    @Ignore("en attente : T03")
    @Test
    fun `the export dialog no longer caps rows without Pro`() {
        val dialog = Konsist.scopeFromProduction(moduleName = "app").files.single { it.name == "ExportTransactionsDialog" }
        listOf("isProEntitled", "FreeTierLimits").forEach { gate ->
            assertFalse("ExportTransactionsDialog still reads $gate", gate in dialog.text)
        }
    }
}
