package com.feeling.koreansigns.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SignRepositoryTest {
    @Test
    fun `ships twenty transport and twenty food cards`() {
        val grouped = SignRepository.cards.groupingBy { it.category }.eachCount()

        assertEquals(40, SignRepository.cards.size)
        assertEquals(20, grouped[SignCategory.TRANSPORT])
        assertEquals(20, grouped[SignCategory.FOOD])
    }

    @Test
    fun `all card ids and bundled resources are valid`() {
        val cards = SignRepository.cards

        assertEquals(cards.size, cards.map { it.id }.distinct().size)
        assertTrue(cards.all { it.imageRes != 0 && it.audioRes != 0 })
        assertEquals("서울역", cards.single { it.id == "station" }.korean)
    }
}
