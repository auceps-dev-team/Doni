package com.pennywiseai.tracker.architecture

import androidx.datastore.preferences.core.Preferences
import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import com.pennywiseai.tracker.data.preferences.UserPreferencesRepository
import org.junit.Assert.assertTrue
import org.junit.Ignore
import org.junit.Test
import java.io.File

/**
 * T03 (#10): Doni is free for everyone (R6), so Google Play Billing, the Pro
 * entitlement built on it and the preferences that cached it must stay out of the app.
 *
 * Production code is read through `Konsist.scopeFromProduction(moduleName = "app")`,
 * which covers `src/main`, `src/standard` and `src/fdroid` (measured on 12/12/2026).
 * The billing library also adds `com.android.vending.BILLING` to the merged manifest:
 * that permission leaves with the dependency, which the build-file test checks.
 */
class FacturationWithoutProTest {

    @Ignore("en attente : T03")
    @Test
    fun `the billing and entitlement packages are gone`() {
        val left = appFiles.filter { file -> GONE_PACKAGES.any { file.isIn(it) } }.map { it.path }
        assertTrue(
            "Doni has no Pro tier (R6), so billing and core.entitlement must be gone:\n" + left.joinToString("\n"),
            left.isEmpty(),
        )
    }

    @Ignore("en attente : T03")
    @Test
    fun `no production file names a billing symbol`() {
        val violations = appFiles.flatMap { file ->
            BILLING_SYMBOL.findAll(file.text).map { "${file.path}: ${it.value}" }.toList()
        }
        assertTrue("Doni has no Pro tier (R6):\n" + violations.joinToString("\n"), violations.isEmpty())
    }

    @Ignore("en attente : T03")
    @Test
    fun `no build file declares Play Billing`() {
        val buildFiles = repoFiles { it.name.endsWith(".gradle.kts") || it.name == "libs.versions.toml" }
        val violations = buildFiles.flatMap { file ->
            file.readLines().withIndex()
                .filter { (_, line) -> BUILD_MARKER.containsMatchIn(line) }
                .map { (index, line) -> "${file.repoPath}:${index + 1}: ${line.trim()}" }
        }
        assertTrue("Doni ships without Google Play Billing (R6):\n" + violations.joinToString("\n"), violations.isEmpty())
    }

    @Ignore("en attente : T03")
    @Test
    fun `no manifest asks for the billing permission`() {
        val manifests = repoFiles { it.name == "AndroidManifest.xml" }
        assertTrue("No manifest found. Did the source sets move?", manifests.isNotEmpty())
        val violations = manifests.filter { BILLING_PERMISSION in it.readText() }.map { it.repoPath }
        assertTrue("Doni sells nothing, so no BILLING permission:\n" + violations.joinToString("\n"), violations.isEmpty())
    }

    /** Kept after T03: these names may still hold old values on disk, which a new key under one would read. */
    @Ignore("en attente : T03")
    @Test
    fun `the retired Pro preference keys are never declared again`() {
        val reused = UserPreferencesRepository.PreferencesKeys::class.java.declaredFields
            .filter { Preferences.Key::class.java.isAssignableFrom(it.type) }
            .map { field ->
                field.isAccessible = true
                (field.get(null) as Preferences.Key<*>).name
            }
            .filter { it in RETIRED_PRO_KEYS }
        assertTrue("Retired Pro preference keys declared again:\n" + reused.joinToString("\n"), reused.isEmpty())
    }

    private companion object {
        const val APP = "com.pennywiseai.tracker"
        const val BILLING_PERMISSION = "com.android.vending.BILLING"

        val GONE_PACKAGES = listOf("$APP.billing", "$APP.core.entitlement")

        /** Whole words, so `billingCycle` and the subscription screens stay out of it. */
        val BILLING_SYMBOL = Regex(
            """\b(EntitlementGate|EntitlementSource|ProEntitlement|EntitlementContractsModule|""" +
                """PurchaseGateway|PurchaseLauncher|PurchaseResult|ProProduct|BillingModule|""" +
                """PlayBillingGateway|FdroidBillingGateway|BillingClient|billingclient|BillingPreferences|""" +
                """purchaseGateway|refreshBillingOnce|PRO_PAGE_URL|IS_FDROID_BUILD|""" +
                """proCachedIsPro|setProCachedIsPro|PRO_CACHED_IS_PRO|""" +
                """proHomeCardHandled|markProHomeCardHandled|PRO_HOME_CARD_HANDLED|""" +
                """supportNudgeLastShownDay|claimSupportNudge|SUPPORT_NUDGE_LAST_SHOWN_DAY|""" +
                """lastStatementImportAt|markStatementImported|LAST_STATEMENT_IMPORT_AT)\b"""
        )

        val BUILD_MARKER = Regex("""com\.android\.billingclient|\bbilling-ktx\b|\bbillingKtx\b|\blibs\.billing\b|\bIS_FDROID_BUILD\b""")

        val RETIRED_PRO_KEYS = setOf(
            "pro_cached_is_pro", "pro_home_card_handled", "support_nudge_last_shown_epoch_day", "last_statement_import_at",
        )

        /** Gradle runs tests from the module dir; an IDE may run them from the root. */
        val ROOT: File = (if (File("settings.gradle.kts").isFile) File(".") else File("..")).canonicalFile

        val SKIPPED_DIRS = setOf(".git", ".gradle", ".idea", ".kotlin", "build", "node_modules")

        val appFiles: List<KoFileDeclaration> by lazy {
            Konsist.scopeFromProduction(moduleName = "app").files
                .also { assertTrue("No app production files found.", it.isNotEmpty()) }
        }

        fun repoFiles(keep: (File) -> Boolean): List<File> =
            ROOT.walkTopDown().onEnter { it.name !in SKIPPED_DIRS }.filter { it.isFile && keep(it) }.toList()

        val File.repoPath: String get() = relativeTo(ROOT).invariantSeparatorsPath

        fun KoFileDeclaration.isIn(pkg: String): Boolean =
            packagee?.name?.let { name -> name == pkg || name.startsWith("$pkg.") } == true
    }
}
