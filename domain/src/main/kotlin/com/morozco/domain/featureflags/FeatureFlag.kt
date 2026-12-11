package com.morozco.domain.featureflags

/**
 * Every feature flag in the app. [defaultEnabled] is what ships: release builds always use it,
 * debug builds can override it at runtime through [FeatureFlagRepository.setOverride].
 */
enum class FeatureFlag(
    val key: String,
    val defaultEnabled: Boolean,
) {
    /** The "Neon Pop" redesign (design/redesign/REDESIGN_PLAN.md). Off = legacy screens. */
    NEW_DESIGN(key = "new_design", defaultEnabled = false),
}
