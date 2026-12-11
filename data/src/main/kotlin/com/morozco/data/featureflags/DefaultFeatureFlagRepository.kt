package com.morozco.data.featureflags

import com.morozco.domain.featureflags.FeatureFlag
import com.morozco.domain.featureflags.FeatureFlagRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Resolves a flag as: stored override (only when [overridesAllowed]) → [FeatureFlag.defaultEnabled].
 */
class DefaultFeatureFlagRepository(
    override val overridesAllowed: Boolean,
    private val store: FeatureFlagOverrideStore,
) : FeatureFlagRepository {
    private val values = MutableStateFlow(FeatureFlag.entries.associateWith(::resolve))

    override fun isEnabled(flag: FeatureFlag): Boolean = values.value.getValue(flag)

    override fun observe(flag: FeatureFlag): Flow<Boolean> = values.map { it.getValue(flag) }.distinctUntilChanged()

    override fun setOverride(
        flag: FeatureFlag,
        enabled: Boolean?,
    ) {
        if (!overridesAllowed) return
        store.set(flag.key, enabled)
        values.update { it + (flag to resolve(flag)) }
    }

    private fun resolve(flag: FeatureFlag): Boolean {
        val override = if (overridesAllowed) store.get(flag.key) else null
        return override ?: flag.defaultEnabled
    }
}
