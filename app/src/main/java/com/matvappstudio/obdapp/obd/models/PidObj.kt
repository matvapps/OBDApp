package com.matvappstudio.obdapp.obd.models

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import org.mariuszgromada.math.mxparser.Argument
import org.mariuszgromada.math.mxparser.Expression
import org.mariuszgromada.math.mxparser.Function
import java.util.Locale

/**
 * Created by Alexandr
 */
@Entity(tableName = "pids")
class PidObj {
    @JvmField
    @PrimaryKey
    var pid: String

    @JvmField
    var mode: String? = null

    @JvmField
    var name: String? = null

    @JvmField
    var equation: String? = null

    @JvmField
    var units: String? = null

    @JvmField
    var header: String? = null

    @Ignore
    constructor(pidCode: String) {
        if (pidCode == PID.VOLTAGE.command) {
            pid = pidCode
            return
        }
        pid = pidCode.substring(0, 2)
        pid = pidCode.substring(2, 4)
    }

    constructor(
        pid: String,
        mode: String?,
        name: String?,
        equation: String?,
        units: String?,
        header: String?
    ) {
        this.pid = pid
        this.mode = mode
        this.name = name
        this.equation = equation
        this.units = units
        this.header = header
    }

    fun getValue(A: Int, B: Int, C: Int, D: Int): String {
        if (equation == null || equation == "") return "-"
        equation = equation!!.lowercase(Locale.getDefault())
        val At = Function("At(a,b,c,d) = $equation")
        val a = Argument("a = $A")
        val b = Argument("b = $B")
        val c = Argument("c = $C")
        val d = Argument("d = $D")

        val expression = Expression("At(a,b,c,d)", At, a, b, c, d)
        return expression.calculate().toString()
    }

    val pidCode: String
        get() {
            if (mode == null || mode == "null") mode = "01"
            return if (pid == PID.VOLTAGE.command) PID.VOLTAGE.command else mode + pid
        }

    companion object {
        @JvmField
        @Ignore
        val PIDS = arrayOf(
            "0100",
            "0101",
            "0102",
            "0103",
            "0104",
            "0105",
            "0106",
            "0107",
            "0108",
            "0109",
            "010A",
            "010B",
            "010C",
            "010D",
            "010E",
            "010F",
            "0110",
            "0111",
            "0112",
            "0113",
            "0114",
            "0115",
            "0116",
            "0117",
            "0118",
            "0119",
            "011A",
            "011B",
            "011C",
            "011D",
            "011E",
            "011F",
            "0120",
            "0121",
            "0122",
            "0123",
            "0124",
            "0125",
            "0126",
            "0127",
            "0128",
            "0129",
            "012A",
            "012B",
            "012C",
            "012D",
            "012E",
            "012F",
            "0130",
            "0131",
            "0132",
            "0133",
            "0134",
            "0135",
            "0136",
            "0137",
            "0138",
            "0139",
            "013A",
            "013B",
            "013C",
            "013D",
            "013E",
            "013F",
            "0140",
            "0141",
            "0142",
            "0143",
            "0144",
            "0145",
            "0146",
            "0147",
            "0148",
            "0149",
            "014A",
            "014B",
            "014C",
            "014D",
            "014E",
            "014F",
            "0150",
            "0151",
            "0152",
            "0153",
            "0154",
            "0155",
            "0156",
            "0157",
            "0158",
            "0159",
            "015A",
            "015B",
            "015C",
            "015D",
            "015E",
            "015F",
            "0160",
            "0161",
            "0162",
            "0163",
            "0164",
            "0165"
        )

        @JvmStatic
        operator fun contains(pid: String): Boolean {
            for (item in PIDS) {
                if (item == pid) return true
            }
            return false
        }
    }
}