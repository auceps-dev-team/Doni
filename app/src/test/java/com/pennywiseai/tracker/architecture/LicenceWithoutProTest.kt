package com.pennywiseai.tracker.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import org.junit.Assert.assertTrue
import org.junit.Ignore
import org.junit.Test

/**
 * T03 (#10): Doni is free for everyone (R6), so the website-sold Dodo license
 * package, its Ktor HTTP client dependencies, and its remaining symbols must stay
 * out of production code.
 *
 * Read in the sources: `Konsist.scopeFromProduction(moduleName = "app")` reads
 * `src/main`, `src/standard` and `src/fdroid` (measured on 12/12/2026).
 */
class LicenceWithoutProTest {

    @Ignore("en attente : T03")
    @Test
    fun `the license package is gone`() {
        val left = appFiles.filter { it.isIn(LICENSE_PACKAGE) }.map { it.path }
        assertTrue(
            "Doni has no Pro license (R6), so billing.license must be gone:\n" + left.joinToString("\n"),
            left.isEmpty(),
        )
    }

    @Ignore("en attente : T03")
    @Test
    fun `no production file imports Ktor`() {
        val violations = appFiles.flatMap { file ->
            file.imports
                .map { if (it.isWildcard) "${it.name}.*" else it.name }
                .filter { it == "io.ktor" || it.startsWith("io.ktor.") }
                .map { "${file.path}: import $it" }
        }
        assertTrue(
            "Doni drops Ktor with the Dodo license client:\n" + violations.joinToString("\n"),
            violations.isEmpty(),
        )
    }

    @Ignore("en attente : T03")
    @Test
    fun `no production file names license symbols`() {
        val violations = appFiles.flatMap { file ->
            LICENSE_SYMBOL.findAll(file.text).map { "${file.path}: ${it.value}" }.toList()
        }
        assertTrue(
            "Doni has no Pro license (R6):\n" + violations.joinToString("\n"),
            violations.isEmpty(),
        )
    }

    private companion object {
        const val APP = "com.pennywiseai.tracker"
        const val LICENSE_PACKAGE = "$APP.billing.license"

        val LICENSE_SYMBOL = Regex("""\b(LicenseRestorer|StoredLicense|LICENSE_MOVE_URL)\b""")

        val appFiles: List<KoFileDeclaration> by lazy {
            Konsist.scopeFromProduction(moduleName = "app").files
                .also { assertTrue("No app production files found.", it.isNotEmpty()) }
        }

        fun KoFileDeclaration.isIn(pkg: String): Boolean =
            packagee?.name?.let { name -> name == pkg || name.startsWith("$pkg.") } == true
    }
}
