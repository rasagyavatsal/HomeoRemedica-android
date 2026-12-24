package io.github.rasagyavatsal.homeoremedica.ui

import java.time.LocalTime

// The empty chat's greeting, by the part of the day on the device's clock, matching the web app's src/web/greetings.ts.

/** Extract a concise display name for the greeting, avoiding stopping after an honorific like "Dr.". */
fun greetingName(name: String?): String? {
    val parts = name?.trim()?.split(Regex("\\s+"))?.filter { it.isNotEmpty() }.orEmpty()
    if (parts.isEmpty()) return null
    return if (parts.size >= 2 && parts[0].endsWith(".")) "${parts[0]} ${parts[1]}" else parts[0]
}

/** The time-of-day salutation for [hour] (0 to 23): morning from 5, afternoon from 12, evening from 17. */
fun salutationAt(hour: Int): String = when (hour) {
    in 5..11 -> "Good morning"
    in 12..16 -> "Good afternoon"
    else -> "Good evening"
}

/** Greeting for [now], personalized with the reader's name when available. */
fun greeting(now: LocalTime = LocalTime.now(), name: String? = null): String {
    val salutation = salutationAt(now.hour)
    val shortName = greetingName(name)
    return if (shortName != null) "$salutation, $shortName" else salutation
}
