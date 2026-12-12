package com.pennywiseai.tracker.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import org.junit.Assert.assertTrue
import org.junit.Ignore
import org.junit.Test

/**
 * T03 (#10): with the Pro controls gone, their traces were still on screen: the
 * upgrade sheet and its license dialog, the Pro row at the top of Settings, the Pro
 * card on Home, the Pro ring around the avatar, and the tip dialog and tip option.
 * Doni is free for everyone (R6), so no screen or component may read them.
 *
 * Read in the sources: the app's unit tests don't drive Compose screens. This test
 * reads the `presentation` and `ui` packages of the app module only, in `src/main`,
 * `src/standard` and `src/fdroid` (measured on 12/12/2026; `src/debug` and
 * `src/benchmarkSeed` have no file in them). The texts and the tip option of each
 * build variant are also checked file by file in
 * [com.pennywiseai.tracker.resources.TracesResourcesWithoutProTest].
 */
class TracesWithoutProTest {

    @Ignore("en attente : T03")
    @Test
    fun `screens read no Pro trace`() = assertNone(filesIn("$APP.presentation"))

    @Ignore("en attente : T03")
    @Test
    fun `components read no Pro trace`() = assertNone(filesIn("$APP.ui"))

    @Ignore("en attente : T03")
    @Test
    fun `the paywall package is gone`() {
        val left = appFiles.filter { it.isIn(PAYWALL) }.map { it.path }
        assertTrue("Doni has no Pro tier (R6), so no paywall:\n" + left.joinToString("\n"), left.isEmpty())
    }

    private fun assertNone(files: List<KoFileDeclaration>) {
        val violations = files.flatMap { file ->
            PRO_TRACE.findAll(file.text).map { "${file.path}: ${it.value}" }.toList()
        }
        assertTrue("Doni has no Pro tier (R6):\n" + violations.joinToString("\n"), violations.isEmpty())
    }

    private companion object {
        const val APP = "com.pennywiseai.tracker"
        const val PAYWALL = "$APP.presentation.paywall"

        /**
         * Whole words only, so `ProHomeCard` doesn't match inside `showProHomeCard`: each
         * name is listed on its own. The gate and the limits, the upgrade sheet with its
         * view model and license dialog, the Home card with its state and its dismissal,
         * and the tip dialog, the tip card and the tip option.
         */
        val PRO_TRACE = Regex(
            """\b(EntitlementGate|isProEntitled|FreeTierLimits|UpgradeSheet|UpgradeViewModel|LicenseKeyDialog|""" +
                """ProHomeCard|showProHomeCard|markProHomeCardHandled|""" +
                """SupportDevelopmentDialog|SupportNudgeCard|SupportWebOption)\b""",
        )

        val appFiles: List<KoFileDeclaration> by lazy { Konsist.scopeFromProduction(moduleName = "app").files }

        fun KoFileDeclaration.isIn(pkg: String): Boolean =
            packagee?.name?.let { name -> name == pkg || name.startsWith("$pkg.") } == true

        fun filesIn(pkg: String): List<KoFileDeclaration> =
            appFiles.filter { it.isIn(pkg) }
                .also { assertTrue("No $pkg files found. Did the package move?", it.isNotEmpty()) }
    }
}
