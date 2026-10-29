package com.feeling.koreansigns.core.data

import com.feeling.koreansigns.core.domain.InterfaceLocalization
import org.junit.Assert.assertEquals
import org.junit.Test

/** Android uses ICU regex rules, which differ from the desktop JVM for an unescaped closing brace. */
class AndroidLocalizationTest {
    @Test
    fun templatesAndUnknownLabelsDoNotCrashOnAndroid() {
        val entries = mapOf("{count} of {total}" to "全{total}件中{count}件", "Settings" to "設定")
        assertEquals("全20件中5件", InterfaceLocalization.translate("5 of 20", entries))
        assertEquals("Feeling", InterfaceLocalization.translate("Feeling", entries))
        assertEquals("設定", InterfaceLocalization.translate("Settings", entries))
    }
}
