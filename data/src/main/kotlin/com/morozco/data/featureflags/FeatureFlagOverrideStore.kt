package com.morozco.data.featureflags

import android.content.SharedPreferences
import androidx.core.content.edit

interface FeatureFlagOverrideStore {
    fun get(key: String): Boolean?

    fun set(
        key: String,
        value: Boolean?,
    )
}

class SharedPreferencesFeatureFlagOverrideStore(
    private val preferences: SharedPreferences,
) : FeatureFlagOverrideStore {
    override fun get(key: String): Boolean? = preferences.takeIf { it.contains(key) }?.getBoolean(key, false)

    override fun set(
        key: String,
        value: Boolean?,
    ) {
        preferences.edit {
            if (value == null) remove(key) else putBoolean(key, value)
        }
    }
}
