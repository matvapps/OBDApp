package com.matvappstudio.brrrum.obd

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Mode06DecoderTest {
    @Test
    fun decodesPassingAndFailingRecords() {
        val results = Mode06Decoder.decode(
            "46 01 01 0064 0032 0096 04 02 012C 0000 0064"
        )

        assertEquals(2, results.size)
        assertEquals(SelfTestStatus.PASSED, results[0].status)
        assertEquals(SelfTestStatus.OUT_OF_RANGE, results[1].status)
        assertEquals(100, results[0].measuredValue)
        assertEquals("04", results[1].testIdHex)
    }

    @Test
    fun ignoresMalformedAndUnsupportedPayload() {
        assertTrue(Mode06Decoder.decode("NO DATA").isEmpty())
        assertTrue(Mode06Decoder.decode("46 01 01 0001").isEmpty())
    }
}
