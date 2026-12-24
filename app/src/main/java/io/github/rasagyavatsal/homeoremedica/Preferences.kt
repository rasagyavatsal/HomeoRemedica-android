package io.github.rasagyavatsal.homeoremedica

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import io.github.rasagyavatsal.homeoremedica.api.ChatMode
import io.github.rasagyavatsal.homeoremedica.chat.LastChat
import io.github.rasagyavatsal.homeoremedica.ui.theme.ThemeChoice
import java.time.Instant

/** What the app remembers on the device besides its chats, as the web app keeps in local storage. */
class Preferences(private val prefs: SharedPreferences) {
    var theme: ThemeChoice
        get() = ThemeChoice.entries.find { it.key == prefs.getString(THEME, null) } ?: ThemeChoice.System
        set(value) = prefs.edit {
            if (value == ThemeChoice.System) remove(THEME) else putString(THEME, value.key)
        }

    var mode: ChatMode
        get() = ChatMode.entries.find { it.name.equals(prefs.getString(MODE, null), ignoreCase = true) } ?: ChatMode.Fast
        set(value) = prefs.edit {
            if (value == ChatMode.Fast) remove(MODE) else putString(MODE, value.name.lowercase())
        }

    /** Whether the practitioner notice has been acknowledged on this device. */
    val noticeAcknowledged: Boolean get() = prefs.contains(NOTICE)

    fun acknowledgeNotice() = prefs.edit { putString(NOTICE, Instant.now().toString()) }

    /** The chat the app had open, so the next launch returns to it. */
    val lastChat = object : LastChat {
        override fun get(): String? = prefs.getString(OPEN_CHAT, null)
        override fun set(id: String?) = prefs.edit { if (id == null) remove(OPEN_CHAT) else putString(OPEN_CHAT, id) }
    }

    companion object {
        const val PREFS_NAME = "HomeoRemedica"
        private const val LEGACY_PREFS_NAME = "homeoremedica"

        private const val THEME = "theme"
        private const val MODE = "mode"
        private const val OPEN_CHAT = "openChat"
        private const val NOTICE = "practitionerNotice"

        /** Open the app's preferences, migrating any entries left under the legacy lowercase name. */
        fun open(context: Context): Preferences {
            val target = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val legacy = context.getSharedPreferences(LEGACY_PREFS_NAME, Context.MODE_PRIVATE)
            if (migrate(legacy, target)) {
                context.deleteSharedPreferences(LEGACY_PREFS_NAME)
            }
            return Preferences(target)
        }

        internal fun migrate(legacy: SharedPreferences, target: SharedPreferences): Boolean {
            val entries = legacy.all
            if (entries.isEmpty()) return false
            target.edit(commit = true) {
                for ((key, value) in entries) {
                    if (target.contains(key)) continue
                    when (value) {
                        is String -> putString(key, value)
                        is Boolean -> putBoolean(key, value)
                        is Int -> putInt(key, value)
                        is Long -> putLong(key, value)
                        is Float -> putFloat(key, value)
                        is Set<*> -> putStringSet(key, value.filterIsInstance<String>().toSet())
                    }
                }
            }
            legacy.edit(commit = true) { clear() }
            return true
        }
    }
}
