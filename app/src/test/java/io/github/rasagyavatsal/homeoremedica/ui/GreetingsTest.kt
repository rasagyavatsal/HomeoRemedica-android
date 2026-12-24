package io.github.rasagyavatsal.homeoremedica.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalTime

class GreetingsTest {
    @Test
    fun picksSalutationByHour() {
        assertEquals("Good morning", salutationAt(5))
        assertEquals("Good morning", salutationAt(11))
        assertEquals("Good afternoon", salutationAt(12))
        assertEquals("Good afternoon", salutationAt(16))
        assertEquals("Good evening", salutationAt(17))
        assertEquals("Good evening", salutationAt(22))
        assertEquals("Good evening", salutationAt(4))
    }

    @Test
    fun extractsConciseGreetingName() {
        assertNull(greetingName(null))
        assertNull(greetingName("   "))
        assertEquals("Rasagya", greetingName("Rasagya"))
        assertEquals("Rasagya", greetingName("Rasagya Vatsal"))
        assertEquals("Dr. Rasagya", greetingName("Dr. Rasagya Vatsal"))
    }

    @Test
    fun formatsGreetingWithOrWithoutName() {
        assertEquals("Good morning", greeting(LocalTime.of(8, 0), null))
        assertEquals("Good morning, Rasagya", greeting(LocalTime.of(8, 0), "Rasagya Vatsal"))
        assertEquals("Good afternoon, Alice", greeting(LocalTime.of(14, 0), "Alice"))
        assertEquals("Good evening", greeting(LocalTime.of(20, 0), "   "))
    }
}
