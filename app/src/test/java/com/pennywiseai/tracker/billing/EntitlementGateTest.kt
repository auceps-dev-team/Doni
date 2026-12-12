package com.pennywiseai.tracker.billing

import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.*
import org.junit.Test

class EntitlementGateTest {
    @Test fun `startup caches resolve before free state and revocation remains observable`() {
        val play = MutableStateFlow(false)
        val initialized = MutableStateFlow(false)
        val source = mockk<EntitlementSource> {
            every { isPro } returns play
            every { isInitialized } returns initialized
        }
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val gate = EntitlementGate(source, scope)
            assertNull(gate.resolvedProEntitlement.value)
            assertFalse(gate.isProEntitled.value)
            initialized.value = true
            assertEquals(false, gate.resolvedProEntitlement.value)
            assertFalse(gate.isProEntitled.value)
            play.value = true
            assertEquals(true, gate.resolvedProEntitlement.value)
            assertTrue(gate.isProEntitled.value)
            play.value = false
            assertEquals(false, gate.resolvedProEntitlement.value)
            assertFalse(gate.isProEntitled.value)
        } finally {
            scope.cancel()
        }
    }

    @Test fun `cached free state waits for pending Play verification`() {
        val play = MutableStateFlow(false)
        val initialized = MutableStateFlow(false)
        val source = mockk<EntitlementSource> {
            every { isPro } returns play
            every { isInitialized } returns initialized
        }
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val gate = EntitlementGate(source, scope)
            assertNull(gate.resolvedProEntitlement.value)
            play.value = true
            initialized.value = true
            assertTrue(gate.isProEntitled.value)
            play.value = false
            assertEquals(false, gate.resolvedProEntitlement.value)
        } finally {
            scope.cancel()
        }
    }
}
