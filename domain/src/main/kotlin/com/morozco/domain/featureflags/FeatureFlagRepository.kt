package com.morozco.domain.featureflags

import kotlinx.coroutines.flow.Flow

interface FeatureFlagRepository {
    /** True when runtime overrides are honoured (debug builds only). */
    val overridesAllowed: Boolean

    fun isEnabled(flag: FeatureFlag): Boolean

    fun observe(flag: FeatureFlag): Flow<Boolean>

    /** Overrides [flag]'s default; `null` clears the override. No-op when [overridesAllowed] is false. */
    fun setOverride(
        flag: FeatureFlag,
        enabled: Boolean?,
    )
}
