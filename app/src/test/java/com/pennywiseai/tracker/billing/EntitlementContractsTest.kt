package com.pennywiseai.tracker.billing

import com.pennywiseai.tracker.core.entitlement.ProEntitlement
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** What `data` sees through [ProEntitlement] is exactly [EntitlementGate]'s state. */
class EntitlementContractsTest {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    private fun gate(
        play: MutableStateFlow<Boolean>,
        initialized: MutableStateFlow<Boolean>,
    ): ProEntitlement {
        val source = mockk<EntitlementSource> {
            every { isPro } returns play
            every { isInitialized } returns initialized
        }
        return EntitlementGate(source, scope)
    }

    @Test
    fun `unresolved, free and Pro pass through the contract unchanged`() {
        val play = MutableStateFlow(false)
        val initialized = MutableStateFlow(false)
        try {
            val pro = gate(play, initialized)
            assertNull(pro.resolvedProEntitlement.value)
            assertFalse(pro.isProEntitled.value)

            initialized.value = true
            assertEquals(false, pro.resolvedProEntitlement.value)
            assertFalse(pro.isProEntitled.value)

            play.value = true
            assertEquals(true, pro.resolvedProEntitlement.value)
            assertTrue(pro.isProEntitled.value)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun `an always-Pro source (F-Droid) is Pro from the first read`() {
        try {
            val pro = gate(MutableStateFlow(true), MutableStateFlow(true))
            assertEquals(true, pro.resolvedProEntitlement.value)
            assertTrue(pro.isProEntitled.value)
        } finally {
            scope.cancel()
        }
    }
}
