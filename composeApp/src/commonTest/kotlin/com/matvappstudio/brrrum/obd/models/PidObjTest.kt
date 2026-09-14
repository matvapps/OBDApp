package com.matvappstudio.brrrum.obd.models

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PidObjTest {

    @Test
    fun fromCsvRejectsIncompleteRows() {
        assertNull(PidObj.fromCsv("name,pid,010C,A"))
    }

    @Test
    fun fromCsvSupportsQuotedCommas() {
        val pid = PidObj.fromCsv("\"Engine, speed\",x,010C,A*2,0,8000,rpm,7E0")

        requireNotNull(pid)
        assertEquals("Engine, speed", pid.name)
        assertEquals("0C", pid.pid)
        assertEquals("01", pid.mode)
        assertEquals("rpm", pid.units)
    }
}
