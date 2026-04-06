package com.alex.iscrypto.util

import com.alex.iscrypto.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class ExtensionsTest {

    // region formatPrice

    @Test
    fun `formatPrice strips trailing zeros`() {
        assertEquals("0.07741414", "0.07741414000".formatPrice())
    }

    @Test
    fun `formatPrice handles value with no trailing zeros`() {
        assertEquals("0.5", "0.5".formatPrice())
    }

    @Test
    fun `formatPrice handles whole number`() {
        assertEquals("1", "1.00000000".formatPrice())
    }

    @Test
    fun `formatPrice handles zero`() {
        assertEquals("0", "0.00000000".formatPrice())
    }

    @Test
    fun `formatPrice returns original string for non-numeric input`() {
        assertEquals("N/A", "N/A".formatPrice())
    }

    @Test
    fun `formatPrice handles empty string`() {
        assertEquals("", "".formatPrice())
    }

    // endregion

    // region formatPercent

    @Test
    fun `formatPercent formats positive value to two decimals`() {
        assertEquals("5.68%", "5.677".formatPercent())
    }

    @Test
    fun `formatPercent formats negative value to two decimals`() {
        assertEquals("-0.49%", "-0.487".formatPercent())
    }

    @Test
    fun `formatPercent formats zero correctly`() {
        assertEquals("0.00%", "0".formatPercent())
    }

    @Test
    fun `formatPercent returns original string for non-numeric input`() {
        assertEquals("N/A", "N/A".formatPercent())
    }

    @Test
    fun `formatPercent handles already rounded value`() {
        assertEquals("1.41%", "1.41".formatPercent())
    }

    // endregion

    // region toUserMessage

    @Test
    fun `IOException maps to error_no_connection string resource`() {
        val result = IOException().toUserMessage()
        assertTrue(result is UiText.StringResource)
        assertEquals(R.string.error_no_connection, (result as UiText.StringResource).resId)
    }

    @Test
    fun `generic Exception maps to error_generic string resource`() {
        val result = RuntimeException("unexpected").toUserMessage()
        assertTrue(result is UiText.StringResource)
        assertEquals(R.string.error_generic, (result as UiText.StringResource).resId)
    }

    @Test
    fun `generic Exception subclass maps to error_generic string resource`() {
        val result = IllegalStateException("bad state").toUserMessage()
        assertTrue(result is UiText.StringResource)
        assertEquals(R.string.error_generic, (result as UiText.StringResource).resId)
    }

    // endregion
}