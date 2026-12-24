package io.github.rasagyavatsal.homeoremedica

import android.content.SharedPreferences
import io.github.rasagyavatsal.homeoremedica.api.ChatMode
import io.github.rasagyavatsal.homeoremedica.ui.theme.ThemeChoice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PreferencesTest {
    @Test
    fun migratesLegacyPreferencesOnceAndClearsLegacyStore() {
        val legacy = MapSharedPreferences(
            mutableMapOf(
                "theme" to "dark",
                "mode" to "deep",
                "openChat" to "chat-42",
                "practitionerNotice" to "2026-12-01T00:00:00Z",
            ),
        )
        val target = MapSharedPreferences()

        assertTrue(Preferences.migrate(legacy, target))
        val prefs = Preferences(target)
        assertEquals(ThemeChoice.Dark, prefs.theme)
        assertEquals(ChatMode.Deep, prefs.mode)
        assertEquals("chat-42", prefs.lastChat.get())
        assertTrue(prefs.noticeAcknowledged)
        assertTrue(legacy.all.isEmpty())
    }

    @Test
    fun migrationDoesNotOverwriteExistingTargetEntries() {
        val legacy = MapSharedPreferences(mutableMapOf("theme" to "dark", "mode" to "deep"))
        val target = MapSharedPreferences(mutableMapOf("theme" to "light"))

        assertTrue(Preferences.migrate(legacy, target))
        val prefs = Preferences(target)
        assertEquals(ThemeChoice.Light, prefs.theme)
        assertEquals(ChatMode.Deep, prefs.mode)
        assertTrue(legacy.all.isEmpty())
    }

    @Test
    fun migrationNoOpsWhenLegacyStoreIsEmpty() {
        val legacy = MapSharedPreferences()
        val target = MapSharedPreferences()

        assertFalse(Preferences.migrate(legacy, target))
        assertTrue(target.all.isEmpty())
    }
}

private class MapSharedPreferences(
    private val map: MutableMap<String, Any?> = mutableMapOf(),
) : SharedPreferences {
    override fun getAll(): MutableMap<String, *> = HashMap(map)
    override fun getString(key: String, defValue: String?): String? = map[key] as? String ?: defValue
    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(key: String, defValues: MutableSet<String>?): MutableSet<String>? =
        (map[key] as? Set<String>)?.toMutableSet() ?: defValues
    override fun getInt(key: String, defValue: Int): Int = map[key] as? Int ?: defValue
    override fun getLong(key: String, defValue: Long): Long = map[key] as? Long ?: defValue
    override fun getFloat(key: String, defValue: Float): Float = map[key] as? Float ?: defValue
    override fun getBoolean(key: String, defValue: Boolean): Boolean = map[key] as? Boolean ?: defValue
    override fun contains(key: String): Boolean = map.containsKey(key)
    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}

    override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
        private var clear = false
        private val updates = mutableMapOf<String, Any?>()
        private val removals = mutableSetOf<String>()

        override fun putString(key: String, value: String?) = apply { updates[key] = value }
        override fun putStringSet(key: String, values: MutableSet<String>?) = apply { updates[key] = values?.toSet() }
        override fun putInt(key: String, value: Int) = apply { updates[key] = value }
        override fun putLong(key: String, value: Long) = apply { updates[key] = value }
        override fun putFloat(key: String, value: Float) = apply { updates[key] = value }
        override fun putBoolean(key: String, value: Boolean) = apply { updates[key] = value }
        override fun remove(key: String) = apply { removals.add(key) }
        override fun clear() = apply { clear = true }

        override fun commit(): Boolean {
            if (clear) map.clear()
            removals.forEach(map::remove)
            for ((k, v) in updates) {
                if (v == null) map.remove(k) else map[k] = v
            }
            return true
        }

        override fun apply() {
            commit()
        }
    }
}
