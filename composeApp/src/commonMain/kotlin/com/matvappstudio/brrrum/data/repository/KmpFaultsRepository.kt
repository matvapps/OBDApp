package com.matvappstudio.brrrum.data.repository

import brrrum.composeapp.generated.resources.Res
import com.matvappstudio.brrrum.data.db.app.kmp.dao.FaultsDao
import com.matvappstudio.brrrum.data.local.db.dao.ObdFaultsDao
import com.matvappstudio.brrrum.domain.repository.FaultsRepository
import com.matvappstudio.brrrum.obd.models.Fault
import com.matvappstudio.brrrum.obd.models.FaultDto
import com.matvappstudio.brrrum.obd.models.FaultStatus
import com.matvappstudio.brrrum.obd.models.toFault
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.ExperimentalResourceApi

class KmpFaultsRepository(
    private val dao: FaultsDao,
    private val dictionaryDao: ObdFaultsDao
) : FaultsRepository {

    private val jsonCache = mutableMapOf<String, List<FaultDto>>()
    private val json = Json { 
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    override suspend fun getFault(code: String): Fault? {
        val cleanCode = code.trim().uppercase()
        val fileName = getFileNameForCode(cleanCode)

        val faultDto = loadFaultFromFile(fileName).find { it.code.equals(cleanCode, ignoreCase = true) }
            ?: findInOtherFiles(cleanCode)

        if (faultDto != null) {
            return faultDto.toFault()
        }

        return dictionaryDao.getFault(cleanCode) ?: dao.getFault(cleanCode)
    }

    override suspend fun getFaults(codes: List<String>): List<Fault> {
        val cleanCodes = codes.map { it.trim().uppercase() }.toSet()
        val result = mutableMapOf<String, Fault>()

        val codesByFile = cleanCodes.groupBy { getFileNameForCode(it) }

        for ((fileName, fileCodes) in codesByFile) {
            val fileFaults = loadFaultFromFile(fileName)
            for (code in fileCodes) {
                val found = fileFaults.find { it.code.equals(code, ignoreCase = true) }
                if (found != null) {
                    result[code] = found.toFault()
                }
            }
        }

        val missing = cleanCodes - result.keys
        for (code in missing) {
            val dbFault = dictionaryDao.getFault(code) ?: dao.getFault(code)
            if (dbFault != null) {
                result[code] = dbFault
            } else {
                result[code] = Fault(
                    id = 0,
                    code = code,
                    title = code,
                    titleRu = "",
                    description = "",
                    descriptionRu = "",
                    status = FaultStatus.CONFIRMED
                )
            }
        }

        return codes.mapNotNull { result[it.trim().uppercase()] }
    }

    private fun getFileNameForCode(code: String): String {
        if (code.length < 2) return "P0xxx.json"
        val prefix = code.take(2).uppercase()
        return when {
            prefix.startsWith("P") -> {
                when {
                    code.startsWith("P0", ignoreCase = true) -> "P0xxx.json"
                    code.startsWith("P2", ignoreCase = true) -> "P2xxx.json"
                    code.startsWith("P3", ignoreCase = true) -> "P3xxx.json"
                    else -> "P0xxx.json"
                }
            }
            prefix.startsWith("U") -> {
                when {
                    code.startsWith("U0", ignoreCase = true) -> "U0xxx.json"
                    code.startsWith("U3", ignoreCase = true) -> "U3xxx.json"
                    else -> "U0xxx.json"
                }
            }
            prefix.startsWith("B") -> "B0xxx.json"
            prefix.startsWith("C") -> "C0xxx.json"
            else -> "P0xxx.json"
        }
    }

    @OptIn(ExperimentalResourceApi::class)
    private suspend fun loadFaultFromFile(fileName: String): List<FaultDto> = withContext(Dispatchers.Default) {
        jsonCache.getOrPut(fileName) {
            try {
                val bytes = Res.readBytes("files/dtc/$fileName")
                val rawContent = bytes.decodeToString()
                val content = rawContent.removePrefix("\uFEFF").trimStart()
                json.decodeFromString<List<FaultDto>>(content)
            } catch (e: Throwable) {
                e.printStackTrace()
                emptyList()
            }
        }
    }

    @Suppress("UNUSED_PARAMETER")
    private suspend fun findInOtherFiles(code: String): FaultDto? {
        val allFiles = listOf("P0xxx.json", "P2xxx.json", "P3xxx.json", "U0xxx.json", "U3xxx.json", "B0xxx.json", "C0xxx.json")
        for (file in allFiles) {
            val list = loadFaultFromFile(file)
            val found = list.find { it.code.equals(code, ignoreCase = true) }
            if (found != null) {
                return found
            }
        }
        return null
    }

    override fun getAllFaults(): Flow<List<Fault>> = dao.getAllFaults()

    override suspend fun clearSavedFaults() {
        // Implement if needed
    }
}
