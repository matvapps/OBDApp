package com.matvappstudio.brrrum.obd

import com.matvappstudio.brrrum.obd.models.PidObj
import kotlin.test.Test
import kotlin.test.assertEquals

class ObdResponseDecoderTest {

    @Test
    fun decodesVehicleSpeed() {
        val speed = PidObj(pid = "0D", equation = "A", units = "km/h")

        assertEquals("90.0", speed.getValue(A = 90, B = 0, C = 0, D = 0))
    }

    @Test
    fun decodesEngineRpm() {
        val rpm = PidObj(pid = "0C", equation = "(A*256+B)/4", units = "rpm")

        assertEquals("1726.0", rpm.getValue(A = 0x1A, B = 0xF8, C = 0, D = 0))
    }

    @Test
    fun decodesCoolantTemperature() {
        val coolant = PidObj(pid = "05", equation = "A-40", units = "°C")

        assertEquals("83.0", coolant.getValue(A = 0x7B, B = 0, C = 0, D = 0))
    }

    @Test
    fun decodesVinFromSingleAndContinuationFrames() {
        val vin = ObdResponseDecoder.decodeVinPayload(
            listOf(
                "490201314847434D383236",
                "21333341303034333532"
            )
        )

        assertEquals("1HGCM82633A004352", vin)
    }

    @Test
    fun decodesDtcCodesFromRawBytes() {
        assertEquals("P0133", ObdResponseDecoder.decodeFaultCode("0133"))
        assertEquals("B2101", ObdResponseDecoder.decodeFaultCode("A101"))
        assertEquals("P0301", ObdResponseDecoder.decodeFaultCode("P0301"))
    }

    @Test
    fun decodesFreezeFramePidUsingMode02Payload() {
        val freezeCoolant = PidObj(
            pid = "05",
            mode = "02",
            equation = "A-40",
            units = "°C"
        )

        assertEquals("83.0", freezeCoolant.getValue(A = 0x7B, B = 0, C = 0, D = 0))
        assertEquals("02", freezeCoolant.mode)
        assertEquals("0205", freezeCoolant.pidCode)
    }
}
