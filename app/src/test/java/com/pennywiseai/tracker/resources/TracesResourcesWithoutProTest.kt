package com.pennywiseai.tracker.resources

import org.junit.Assert.assertTrue
import org.junit.Ignore
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * T03 (#10): the texts of the removed Pro traces (the upgrade sheet, the Pro row of
 * Settings, the Pro card of Home, the tip dialog) and the tip option of each build
 * variant. Doni is free for everyone (R6), so none of them may stay.
 *
 * Read as files, every source set of the app module included: CI only runs the
 * standard variant's unit tests (`.github/workflows/test.yml:139`), Konsist doesn't
 * read resources, and a walk through the files doesn't depend on which source sets
 * Konsist reads.
 */
class TracesResourcesWithoutProTest {

    /** Gradle runs tests from `app/`; an IDE may run them from the repo root. */
    private val root = if (File("settings.gradle.kts").isFile) File(".") else File("..")

    /** `main`, the two variants, `debug`: every source set of the app module. */
    private val sourceSets: List<File> =
        File(root, "app/src").listFiles().orEmpty().filter { it.isDirectory }.sortedBy { it.name }

    /** The text resources: strings, plurals and string arrays. */
    private val textTags = setOf("string", "plurals", "string-array")

    /** Upgrade sheet and license dialog, Pro card, tip dialog and option, Pro row of Settings. */
    private val proText = Regex("""(upgrade_|pro_|support_|settings_pro_).*""")

    /** Same hardening as [StringPlaceholderParityTest]: no DOCTYPE, no entity resolved. */
    private fun documentBuilder() = DocumentBuilderFactory.newInstance().apply {
        setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
        setFeature("http://xml.org/sax/features/external-general-entities", false)
        setFeature("http://xml.org/sax/features/external-parameter-entities", false)
        isXIncludeAware = false
        isExpandEntityReferences = false
    }.newDocumentBuilder()

    private fun textNamesIn(file: File): List<String> {
        val nodes = documentBuilder().parse(file).documentElement.childNodes
        return (0 until nodes.length)
            .mapNotNull { nodes.item(it) as? Element }
            .filter { it.tagName in textTags }
            .map { it.getAttribute("name") }
    }

    private fun File.shown(): String = relativeTo(root).invariantSeparatorsPath

    @Ignore("en attente : T03")
    @Test
    fun `no resource defines a Pro text`() {
        val resDirs = sourceSets.map { File(it, "res") }.filter { it.isDirectory }
        assertTrue(
            "No app/src/main/res found from ${root.absoluteFile.normalize()}: the test would read nothing.",
            resDirs.any { it.parentFile.name == "main" },
        )
        val files = resDirs.flatMap { res ->
            res.listFiles { f -> f.isDirectory && f.name.startsWith("values") }.orEmpty()
                .flatMap { dir -> dir.listFiles { f -> f.name.endsWith(".xml") }.orEmpty().toList() }
        }.sortedBy { it.path }

        var read = 0
        val found = files.flatMap { file ->
            textNamesIn(file).also { read += it.size }
                .filter { proText.matches(it) }
                .map { "${file.shown()}: $it" }
        }
        assertTrue("Read ${files.size} resource file(s) but no text: the paths or the parsing broke.", read > 0)
        assertTrue("Doni has no Pro tier (R6), so no Pro text:\n" + found.joinToString("\n"), found.isEmpty())
    }

    @Ignore("en attente : T03")
    @Test
    fun `no variant keeps a tip option`() {
        val variants = listOf("standard", "fdroid").map { File(root, "app/src/$it") }
        variants.forEach { assertTrue("No ${it.shown()}: did the variant move?", it.isDirectory) }
        val left = variants.flatMap { variant ->
            variant.walkTopDown().filter { it.isFile && it.name == "SupportWebOption.kt" }.map { it.shown() }.toList()
        }
        assertTrue("Doni has no Pro tier (R6), so no tip option:\n" + left.joinToString("\n"), left.isEmpty())
    }
}
