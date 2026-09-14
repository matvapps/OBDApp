package com.matvappstudio.brrrum.utils

import kotlin.test.Test
import kotlin.test.assertEquals

class NumberUtilsTest {

    @Test
    fun testFloatSanitize() {
        assertEquals(0f, Float.NaN.sanitize())
        assertEquals(0f, Float.POSITIVE_INFINITY.sanitize())
        assertEquals(0f, Float.NEGATIVE_INFINITY.sanitize())
        assertEquals(10.5f, 10.5f.sanitize())
    }

    @Test
    fun testDoubleSanitize() {
        assertEquals(0.0, Double.NaN.sanitize())
        assertEquals(0.0, Double.POSITIVE_INFINITY.sanitize())
        assertEquals(0.0, Double.NEGATIVE_INFINITY.sanitize())
        assertEquals(10.5, 10.5.sanitize())
    }

    @Test
    fun testToSafeFloat() {
        assertEquals(10.5f, "10.5".toSafeFloat())
        assertEquals(10.5f, "10,5".toSafeFloat())
        assertEquals(0f, "abc".toSafeFloat())
        assertEquals(0f, "NaN".toSafeFloat())
        assertEquals(0f, "Infinity".toSafeFloat())
        assertEquals(0f, null.toSafeFloat())
        assertEquals(5f, "abc".toSafeFloat(5f))
    }
}
