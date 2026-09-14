package com.matvappstudio.brrrum.obd

import com.matvappstudio.brrrum.domain.model.MonitorStatus

object MonitorStatusParser {

    fun parse(a: Int, b: Int, c: Int, d: Int): MonitorStatus {
        val isMilOn = (a and 0x80) != 0
        val dtcCount = a and 0x7F
        val isDiesel = (b and 0x08) != 0
        val ignitionType = if (isDiesel) MonitorStatus.IgnitionType.COMPRESSION else MonitorStatus.IgnitionType.SPARK

        val monitors = mutableListOf<MonitorStatus.Monitor>()

        // Byte B: Common monitors
        monitors.add(MonitorStatus.Monitor("Misfire", (b and 0x01) != 0, (b and 0x10) == 0))
        monitors.add(MonitorStatus.Monitor("Fuel System", (b and 0x02) != 0, (b and 0x20) == 0))
        monitors.add(MonitorStatus.Monitor("Components", (b and 0x04) != 0, (b and 0x40) == 0))

        if (!isDiesel) {
            // Spark Ignition (Gasoline)
            monitors.add(MonitorStatus.Monitor("Catalyst", (c and 0x01) != 0, (d and 0x01) == 0))
            monitors.add(MonitorStatus.Monitor("Heated Catalyst", (c and 0x02) != 0, (d and 0x02) == 0))
            monitors.add(MonitorStatus.Monitor("Evaporative System", (c and 0x04) != 0, (d and 0x04) == 0))
            monitors.add(MonitorStatus.Monitor("Secondary Air", (c and 0x08) != 0, (d and 0x08) == 0))
            monitors.add(MonitorStatus.Monitor("A/C Refrigerant", (c and 0x10) != 0, (d and 0x10) == 0))
            monitors.add(MonitorStatus.Monitor("O2 Sensor", (c and 0x20) != 0, (d and 0x20) == 0))
            monitors.add(MonitorStatus.Monitor("O2 Sensor Heater", (c and 0x40) != 0, (d and 0x40) == 0))
            monitors.add(MonitorStatus.Monitor("EGR System", (c and 0x80) != 0, (d and 0x80) == 0))
        } else {
            // Compression Ignition (Diesel)
            monitors.add(MonitorStatus.Monitor("NMHC Catalyst", (c and 0x01) != 0, (d and 0x01) == 0))
            monitors.add(MonitorStatus.Monitor("NOx/SCR Monitor", (c and 0x02) != 0, (d and 0x02) == 0))
            monitors.add(MonitorStatus.Monitor("Boost Pressure", (c and 0x08) != 0, (d and 0x08) == 0))
            monitors.add(MonitorStatus.Monitor("Exhaust Gas Sensor", (c and 0x20) != 0, (d and 0x20) == 0))
            monitors.add(MonitorStatus.Monitor("PM Filter", (c and 0x40) != 0, (d and 0x40) == 0))
            monitors.add(MonitorStatus.Monitor("EGR/VVT System", (c and 0x80) != 0, (d and 0x80) == 0))
        }

        return MonitorStatus(isMilOn, dtcCount, ignitionType, monitors.filter { it.isAvailable })
    }
}
