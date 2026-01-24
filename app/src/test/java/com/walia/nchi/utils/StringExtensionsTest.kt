package com.walia.nchi.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class StringExtensionsTest {

    @Test
    fun `wrapContinentName replaces spaces with newlines`() {
        val input = "North America"
        val result = input.wrapContinentName()
        assertEquals("North\nAmerica", result)
    }

    @Test
    fun `wrapContinentName handles single word`() {
        val input = "Africa"
        val result = input.wrapContinentName()
        assertEquals("Africa", result)
    }

    @Test
    fun `wrapContinentName handles multiple spaces`() {
        val input = "Some Long Name"
        val result = input.wrapContinentName()
        assertEquals("Some\nLong\nName", result)
    }

    @Test
    fun `wrapContinentName handles empty string`() {
        val input = ""
        val result = input.wrapContinentName()
        assertEquals("", result)
    }
}
