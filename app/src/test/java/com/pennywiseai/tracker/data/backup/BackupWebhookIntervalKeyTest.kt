package com.pennywiseai.tracker.data.backup

import kotlinx.serialization.decodeFromString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Ignore
import org.junit.Test

/**
 * T02 takes `webhook_interval_hours` out of the backup format: Doni has no webhooks,
 * and the key was always written as null and never read. Backups written before
 * still carry it, with a value, and must keep restoring.
 */
class BackupWebhookIntervalKeyTest {
    // Shaped like a backup whose webhooks ran every 6 hours.
    private val olderBackup =
        """{ "preferences": { "settings": { "webhook_interval_hours": 6, "app_language": "fr" } } }"""

    @Test
    fun olderBackupCarryingTheKeyStillDecodes() {
        val settings = backupJson.decodeFromString<PennyWiseBackup>(olderBackup).preferences.settings
        assertEquals("fr", settings?.appLanguage)
    }

    @Ignore("en attente : T02")
    @Test
    fun newBackupsNoLongerWriteTheKey() {
        val json = backupJson.encodeToString(SettingsSnapshot.serializer(), SettingsSnapshot())
        assertFalse(json, json.contains("webhook_interval_hours"))
    }
}
