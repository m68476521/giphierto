package com.morozco.data.featureflags

import com.morozco.domain.featureflags.FeatureFlag
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultFeatureFlagRepositoryTest {
    private class FakeStore(
        val values: MutableMap<String, Boolean> = mutableMapOf(),
    ) : FeatureFlagOverrideStore {
        override fun get(key: String): Boolean? = values[key]

        override fun set(
            key: String,
            value: Boolean?,
        ) {
            if (value == null) values.remove(key) else values[key] = value
        }
    }

    private val flag = FeatureFlag.NEW_DESIGN

    @Test
    fun usesDefaultWhenNoOverride() {
        val repository = DefaultFeatureFlagRepository(overridesAllowed = true, store = FakeStore())

        assertEquals(flag.defaultEnabled, repository.isEnabled(flag))
    }

    @Test
    fun storedOverrideWinsWhenOverridesAllowed() {
        val store = FakeStore(mutableMapOf(flag.key to !flag.defaultEnabled))
        val repository = DefaultFeatureFlagRepository(overridesAllowed = true, store = store)

        assertEquals(!flag.defaultEnabled, repository.isEnabled(flag))
    }

    @Test
    fun storedOverrideIgnoredWhenOverridesNotAllowed() {
        val store = FakeStore(mutableMapOf(flag.key to !flag.defaultEnabled))
        val repository = DefaultFeatureFlagRepository(overridesAllowed = false, store = store)

        assertEquals(flag.defaultEnabled, repository.isEnabled(flag))
    }

    @Test
    fun setOverrideUpdatesValueAndObservers() =
        runBlocking {
            val store = FakeStore()
            val repository = DefaultFeatureFlagRepository(overridesAllowed = true, store = store)

            repository.setOverride(flag, true)
            assertTrue(repository.observe(flag).first())

            repository.setOverride(flag, false)
            assertFalse(repository.observe(flag).first())

            repository.setOverride(flag, null)
            assertEquals(flag.defaultEnabled, repository.isEnabled(flag))
            assertNull(store.values[flag.key])
        }

    @Test
    fun setOverrideIsNoOpWhenOverridesNotAllowed() {
        val store = FakeStore()
        val repository = DefaultFeatureFlagRepository(overridesAllowed = false, store = store)

        repository.setOverride(flag, !flag.defaultEnabled)

        assertEquals(flag.defaultEnabled, repository.isEnabled(flag))
        assertTrue(store.values.isEmpty())
    }
}
