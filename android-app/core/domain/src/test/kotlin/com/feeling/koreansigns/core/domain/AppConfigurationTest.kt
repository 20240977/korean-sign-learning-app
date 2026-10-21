package com.feeling.koreansigns.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AppConfigurationTest {
    @Test
    fun `accepts non-blank metadata`() {
        val configuration =
            AppConfiguration(
                displayName = "Feeling",
                contentVersion = "foundation",
            )

        assertEquals("Feeling", configuration.displayName)
        assertEquals("foundation", configuration.contentVersion)
    }

    @Test
    fun `rejects a blank display name`() {
        assertThrows(IllegalArgumentException::class.java) {
            AppConfiguration(displayName = " ", contentVersion = "foundation")
        }
    }

    @Test
    fun `rejects a blank content version`() {
        assertThrows(IllegalArgumentException::class.java) {
            AppConfiguration(displayName = "Feeling", contentVersion = "")
        }
    }
}
