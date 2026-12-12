package com.pennywiseai.tracker.data.backup

import kotlinx.serialization.decodeFromString
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Ignore
import org.junit.Test

/**
 * T03 (#10) takes `license_key` and `license_instance_id` out of the backup format:
 * Doni is free for everyone (R6) and carries no Pro license. Older backups still
 * carry these two keys and must keep decoding cleanly.
 */
class BackupLicenseKeysTest {
    // Shaped like a backup exported from an install carrying a Pro license (synthetic values only).
    private val olderBackup = """
        {
          "preferences": {
            "app": {
              "license_key": "SYNTHETIC-LICENSE-KEY",
              "license_instance_id": "SYNTHETIC-INSTANCE-ID",
              "has_shown_review_prompt": true
            }
          }
        }
    """.trimIndent()

    @Test
    fun olderBackupCarryingLicenseKeysStillDecodes() {
        val app = backupJson.decodeFromString<PennyWiseBackup>(olderBackup).preferences.app
        assertTrue(app.hasShownReviewPrompt)
    }

    @Ignore("en attente : T03")
    @Test
    fun newBackupsNoLongerWriteLicenseKeys() {
        val json = backupJson.encodeToString(AppPreferences.serializer(), AppPreferences())
        assertFalse(json, json.contains("license_key"))
        assertFalse(json, json.contains("license_instance_id"))
    }
}
