package com.pennywiseai.tracker.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import org.junit.Assert.assertTrue
import org.junit.Ignore
import org.junit.Test

/**
 * T03 (#10): merging accounts, trips, and the tag and day-of-week groupings of
 * Analytics were Pro, and a merge could end on a tip reminder in the F-Droid build.
 * Doni is free for everyone (R6), so none of these features may read Pro, the
 * upgrade sheet or the tip reminder.
 *
 * Read in the sources: the app's unit tests don't drive Compose screens, and the
 * merge button, the trip switch and the Analytics lock were only checked there.
 * The tip reminder can't be run either: it only exists in the F-Droid build.
 */
class ComptesWithoutProTest {

    @Ignore("en attente : T03")
    @Test
    fun `merging accounts reads no Pro`() = assertNone(PRO_MARKER, filesIn("$APP.presentation.accounts"))

    @Ignore("en attente : T03")
    @Test
    fun `a merge offers no tip`() = assertNone(TIP_MARKER, filesIn("$APP.presentation.accounts"))

    @Ignore("en attente : T03")
    @Test
    fun `trips read no Pro`() = assertNone(PRO_MARKER, filesIn("$APP.presentation.groups"))

    @Ignore("en attente : T03")
    @Test
    fun `analytics groupings read no Pro`() = assertNone(PRO_MARKER, filesIn("$APP.presentation.analytics"))

    private fun assertNone(marker: Regex, files: List<KoFileDeclaration>) {
        val violations = files.flatMap { file ->
            marker.findAll(file.text).map { "${file.path}: ${it.value}" }.toList()
        }
        assertTrue("Doni has no Pro tier (R6):\n" + violations.joinToString("\n"), violations.isEmpty())
    }

    private companion object {
        const val APP = "com.pennywiseai.tracker"

        /**
         * Whole words only: `isPro` must not match `isProcessing`. Beyond the gate itself, the
         * names that only served it: the trip switch's `onNeedUpgrade`, the group screen's
         * upgrade request, the trip edit rule and the Analytics groupings' `allowedFor`.
         */
        val PRO_MARKER = Regex(
            """\b(EntitlementGate|ProEntitlement|FreeTierLimits|UpgradeSheet|isPro|isProEntitled|""" +
                """onNeedUpgrade|upgradeRequested|dismissUpgrade|tripEditNeedsPro|allowedFor)\b""",
        )

        /** The F-Droid tip reminder shown after a merge, and the tip dialog it opened. */
        val TIP_MARKER = Regex("""\b(claimSupportNudge|showSupportNudge|dismissSupportNudge|SupportNudgeCard|SupportDevelopmentDialog)\b""")

        val appFiles: List<KoFileDeclaration> by lazy { Konsist.scopeFromProduction(moduleName = "app").files }

        fun filesIn(pkg: String): List<KoFileDeclaration> =
            appFiles.filter { it.packagee?.name?.let { name -> name == pkg || name.startsWith("$pkg.") } == true }
                .also { assertTrue("No $pkg files found. Did the package move?", it.isNotEmpty()) }
    }
}
