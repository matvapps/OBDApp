package com.matvappstudio.brrrum.obd

import io.github.aakira.napier.Napier

internal object ObdResponseDecoder {

    fun decodeVinPayload(parts: List<String>): String {
        // Склеюємо всі частини в один HEX потік
        val fullPayload = parts.joinToString("").replace(Regex("[^0-9A-F]"), "").uppercase()
        Napier.d("ObdResponseDecoder: checking payload: $fullPayload")
        
        // Шукаємо маркер 4902 (Mode 09 PID 02)
        val startIdx = fullPayload.indexOf("4902")
        if (startIdx == -1) return ""
        
        // Починаємо шукати ASCII символи ПІСЛЯ 49 02.
        // Зазвичай там йде байт-лічильник (наприклад, 01), тому пропускаємо мінімум 2 символи.
        var i = startIdx + 6 
        
        val result = StringBuilder()
        while (i + 1 < fullPayload.length && result.length < 17) {
            val hex = fullPayload.substring(i, i + 2)
            val decimal = hex.toIntOrNull(16) ?: 0
            
            // VIN: великі латинські літери (A-Z) та цифри (0-9). Виключаємо символи I, O, Q (стандарт VIN)
            if ((decimal in 0x30..0x39) || (decimal in 0x41..0x5A)) {
                result.append(decimal.toChar())
            }
            i += 2
        }
        
        val decoded = result.toString().trim()
        Napier.d("ObdResponseDecoder: Decoded VIN candidate: '$decoded' (len=${decoded.length})")
        
        return if (decoded.length >= 5) decoded else ""
    }

    fun decodeFaultCode(hex: String): String {
        val normalized = hex.padStart(4, '0')
        if (normalized.startsWith("P") || normalized.startsWith("B") ||
            normalized.startsWith("C") || normalized.startsWith("U")
        ) {
            return normalized
        }

        val firstByte = normalized.take(2).toIntOrNull(16) ?: return normalized
        val type = when (firstByte shr 6) {
            0 -> "P"
            1 -> "C"
            2 -> "B"
            3 -> "U"
            else -> "P"
        }
        val secondDigit = (firstByte shr 4) and 0x3
        val thirdDigit = (firstByte and 0x0F).toString(16).uppercase()
        return type + secondDigit + thirdDigit + normalized.substring(2)
    }
}
