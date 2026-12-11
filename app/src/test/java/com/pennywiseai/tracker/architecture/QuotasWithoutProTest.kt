package com.pennywiseai.tracker.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import org.junit.Assert.assertTrue
import org.junit.Ignore
import org.junit.Test

/**
 * T03 (#10): rules, recurring templates and goals each had a free-tier quota,
 * checked on screen before the create flow opened. Doni is free for everyone,
 * so nothing in these features may read Pro, its quotas or the upgrade sheet.
 *
 * Read in the sources: the app's unit tests don't drive Compose screens, and the
 * rules and recurring quotas were only ever checked there.
 */
class QuotasWithoutProTest {

    @Ignore("en attente : T03")
    @Test
    fun `rules read no Pro quota`() = assertNoPro(filesIn("$APP.presentation.rules"))

    @Ignore("en attente : T03")
    @Test
    fun `recurring templates read no Pro quota`() = assertNoPro(filesIn("$APP.presentation.recurring"))

    @Ignore("en attente : T03")
    @Test
    fun `goals read no Pro quota`() = assertNoPro(
        filesIn("$APP.presentation.goals") +
            filesIn("$APP.data.repository").filter { it.name in GOAL_REPOSITORY_FILES },
    )

    private fun assertNoPro(files: List<KoFileDeclaration>) {
        val violations = files.flatMap { file ->
            PRO_MARKER.findAll(file.text).map { "${file.path}: ${it.value}" }.toList()
        }
        assertTrue("Doni has no Pro tier (R6):\n" + violations.joinToString("\n"), violations.isEmpty())
    }

    private companion object {
        const val APP = "com.pennywiseai.tracker"

        /** The goal quota lived in GoalProgress (GoalRules) and GoalRepository, below the screens. */
        val GOAL_REPOSITORY_FILES = setOf("GoalProgress", "GoalRepository")

        /** Whole words only: `isPro` must not match `isProcessing`. */
        val PRO_MARKER = Regex("""\b(EntitlementGate|ProEntitlement|FreeTierLimits|UpgradeSheet|isPro|isProEntitled)\b""")

        val appFiles: List<KoFileDeclaration> by lazy { Konsist.scopeFromProduction(moduleName = "app").files }

        fun filesIn(pkg: String): List<KoFileDeclaration> =
            appFiles.filter { it.packagee?.name?.let { name -> name == pkg || name.startsWith("$pkg.") } == true }
                .also { assertTrue("No $pkg files found. Did the package move?", it.isNotEmpty()) }
    }
}
