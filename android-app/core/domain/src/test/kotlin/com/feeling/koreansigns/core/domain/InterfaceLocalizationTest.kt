package com.feeling.koreansigns.core.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class InterfaceLocalizationTest {
    @Test
    fun `category and missing voice placeholders use translated values`() {
        val entries =
            mapOf(
                "{category} · Beginner" to "{category}・初級",
                "TRANSPORT" to "交通",
                "Play {provider}" to "再生 {provider}",
                "Unavailable" to "利用できません",
            )
        assertEquals("交通・初級", InterfaceLocalization.translate("TRANSPORT · Beginner", entries))
        assertEquals("再生 利用できません", InterfaceLocalization.translate("Play Unavailable", entries))
    }

    @Test
    fun `exact labels and reordered placeholders are localized`() {
        val entries = mapOf("Settings" to "設定", "{count} of {total}" to "全{total}件中{count}件")
        assertEquals("設定", InterfaceLocalization.translate("Settings", entries))
        assertEquals("全20件中5件", InterfaceLocalization.translate("5 of 20", entries))
        assertEquals("출구", InterfaceLocalization.translate("출구", entries))
    }
}
