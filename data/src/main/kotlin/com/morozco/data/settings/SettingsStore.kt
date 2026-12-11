package com.morozco.data.settings

import android.content.SharedPreferences
import androidx.core.content.edit

/** Key-value storage behind [DefaultSettingsRepository]; null means "never set". */
interface SettingsStore {
    fun getString(key: String): String?

    fun putString(
        key: String,
        value: String,
    )

    fun getBoolean(key: String): Boolean?

    fun putBoolean(
        key: String,
        value: Boolean,
    )
}

class SharedPreferencesSettingsStore(
    private val preferences: SharedPreferences,
) : SettingsStore {
    override fun getString(key: String): String? = preferences.getString(key, null)

    override fun putString(
        key: String,
        value: String,
    ) {
        preferences.edit { putString(key, value) }
    }

    override fun getBoolean(key: String): Boolean? = preferences.takeIf { it.contains(key) }?.getBoolean(key, false)

    override fun putBoolean(
        key: String,
        value: Boolean,
    ) {
        preferences.edit { putBoolean(key, value) }
    }
}
