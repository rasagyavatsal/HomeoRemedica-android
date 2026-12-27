package io.github.rasagyavatsal.homeoremedica

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShutdownNoticeTest {
    @Test
    fun pointsToHomoeoLMWebApp() {
        assertEquals("HomoeoLM", ShutdownNotice.PRODUCT_NAME)
        assertEquals("homoeolm.com", ShutdownNotice.WEB_DOMAIN)
        assertEquals("https://homoeolm.com", ShutdownNotice.WEB_APP_URL)
        assertTrue(ShutdownNotice.WEB_APP_URL.startsWith("https://"))
    }
}
