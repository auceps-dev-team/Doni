package com.pennywiseai.tracker.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Ignore
import org.junit.Test

/**
 * T03 (#10): the `fichiers` piece removes four Pro gates (monthly statement
 * import quota, 100-row CSV cap, review PDF export, scheduled folder backup)
 * and the F-Droid tip-jar nudges after statement import and CSV export.
 *
 * Read in the sources: the app's unit tests don't drive Compose screens, and
 * CsvExportWithoutProTest only checks ExportTransactionsDialog while
 * ScheduledBackupWithoutProTest only checks `isProEntitled`.
 */
class FilesWithoutProTest {

    @Ignore("en attente : T03")
    @Test
    fun `statement import reads no Pro gate or support nudge`() =
        assertNoProOrNudge(filesIn("$APP.presentation.statement"))

    @Ignore("en attente : T03")
    @Test
    fun `CSV export reads no Pro gate or support nudge`() = assertNoProOrNudge(
        filesIn("$APP.presentation.common")
            .filter { it.name in EXPORT_FILES }
            .also { assertEquals("Expected all CSV export files", EXPORT_FILES.size, it.size) },
    )

    @Ignore("en attente : T03")
    @Test
    fun `period review reads no Pro gate`() =
        assertNoProOrNudge(filesIn("$APP.presentation.review"))

    @Ignore("en attente : T03")
    @Test
    fun `scheduled backup reads no Pro gate`() = assertNoProOrNudge(
        filesIn("$APP.presentation.settings")
            .filter { it.name == "SettingsPrivacyDataPages" }
            .also { assertEquals("SettingsPrivacyDataPages not found", 1, it.size) },
    )

    private fun assertNoProOrNudge(files: List<KoFileDeclaration>) {
        val violations = files.flatMap { file ->
            PRO_OR_NUDGE_MARKER.findAll(file.text).map { "${file.path}: ${it.value}" }.toList()
        }
        assertTrue(
            "Doni has no Pro tier and no tip-jar nudge in files features (R6):\n" + violations.joinToString("\n"),
            violations.isEmpty(),
        )
    }

    private companion object {
        const val APP = "com.pennywiseai.tracker"

        val EXPORT_FILES = setOf("ExportTransactionsDialog", "ExportViewModel")

        /** Whole words only: `isPro` must not match `isProcessing`. */
        val PRO_OR_NUDGE_MARKER = Regex(
            """\b(EntitlementGate|ProEntitlement|FreeTierLimits|UpgradeSheet|isPro|isProEntitled|BillingPreferences|markStatementImported|claimSupportNudge|SupportDevelopmentDialog|SupportNudgeCard)\b""",
        )

        val appFiles: List<KoFileDeclaration> by lazy { Konsist.scopeFromProduction(moduleName = "app").files }

        fun filesIn(pkg: String): List<KoFileDeclaration> =
            appFiles.filter { it.packagee?.name?.let { name -> name == pkg || name.startsWith("$pkg.") } == true }
                .also { assertTrue("No $pkg files found. Did the package move?", it.isNotEmpty()) }
    }
}
