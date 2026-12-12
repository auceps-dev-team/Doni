package com.pennywiseai.tracker.di

import com.pennywiseai.tracker.billing.EntitlementGate
import com.pennywiseai.tracker.core.entitlement.ProEntitlement
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Binds the `core.entitlement` contract to its `billing` implementation,
 * so `data` reads Pro access without importing `billing`.
 *
 * Lives in `main` for both flavors: [EntitlementGate] is shared code.
 * What differs per flavor is the `EntitlementSource` behind the
 * gate (Play Billing on standard, always-Pro on F-Droid), bound in each
 * flavor's `BillingModule`. The implementation is `@Singleton`, so this
 * binding hands out the same instance the rest of the app injects directly.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class EntitlementContractsModule {

    @Binds
    abstract fun bindProEntitlement(impl: EntitlementGate): ProEntitlement
}
