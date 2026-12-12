package com.pennywiseai.tracker.billing

import com.pennywiseai.tracker.core.ApplicationScope
import com.pennywiseai.tracker.core.entitlement.ProEntitlement
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The single source of truth feature gates depend on: "does this user have
 * access to Pro features right now?" Backed by [EntitlementSource.isPro]
 * (Play purchase on standard, always-true on F-Droid).
 *
 * Earlier drafts mixed in a "legacy grandfather" rule that auto-unlocked
 * Pro for installs that predated the Pro release. We dropped it in favour
 * of the founder SKU (lifetime at a one-time-only discount), which gives
 * existing users a better deal AND keeps the revenue line honest — a
 * blanket "everyone with prior usage is free forever" leaves no path to
 * monetise the most engaged segment.
 */
@Singleton
class EntitlementGate @Inject constructor(
    entitlementSource: EntitlementSource,
    @ApplicationScope scope: CoroutineScope,
) : ProEntitlement {

    /** Null while caches load, so background schedules do not treat startup as revocation. */
    override val resolvedProEntitlement: StateFlow<Boolean?> =
        combine(entitlementSource.isPro, entitlementSource.isInitialized) { play, initialized ->
            when {
                play -> true
                initialized -> false
                else -> null
            }
        }.stateIn(scope, SharingStarted.Eagerly,
            if (entitlementSource.isPro.value) true else null)

    /** `true` when [EntitlementSource.isPro] grants access. */
    override val isProEntitled: StateFlow<Boolean> =
        resolvedProEntitlement.map { it == true }
            .stateIn(
                scope,
                SharingStarted.Eagerly,
                entitlementSource.isPro.value,
            )
}
