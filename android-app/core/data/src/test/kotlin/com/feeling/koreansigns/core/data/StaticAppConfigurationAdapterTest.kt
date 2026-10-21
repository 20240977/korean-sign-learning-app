package com.feeling.koreansigns.core.data

import org.junit.Assert.assertEquals
import org.junit.Test

class StaticAppConfigurationAdapterTest {
    private val adapter = StaticAppConfigurationAdapter()

    @Test
    fun `provides foundation metadata`() {
        val configuration = adapter.load()

        assertEquals("Feeling", configuration.displayName)
        assertEquals("phase-1-foundation", configuration.contentVersion)
    }
}
