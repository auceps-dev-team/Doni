package com.pennywiseai.tracker.presentation.settings

import com.lemonappdev.konsist.api.Konsist
import org.junit.Assert.assertFalse
import org.junit.Ignore
import org.junit.Test

/**
 * Rule R6 (T03): Doni has no Pro, so any user can turn on the scheduled folder backup.
 * Only the settings page's composable checks Pro (neither `worker/` nor `data/backup/`
 * reads it), and the app's unit tests can't run a composable, so this reads its source.
 */
class ScheduledBackupWithoutProTest {
    @Ignore("en attente : T03")
    @Test
    fun `the scheduled backup switch no longer checks Pro`() {
        val page = Konsist.scopeFromProduction(moduleName = "app").files.single { it.name == "SettingsPrivacyDataPages" }
        assertFalse("SettingsPrivacyDataPages still reads isProEntitled", "isProEntitled" in page.text)
    }
}
