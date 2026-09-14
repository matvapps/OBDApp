package com.matvappstudio.brrrum.data.repository

import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.domain.repository.CarsRepository
import com.matvappstudio.brrrum.domain.repository.PidsRepository
import com.matvappstudio.brrrum.obd.models.PidObj
import com.matvappstudio.brrrum.utils.FileUtils
import com.matvappstudio.brrrum.utils.PidUtility
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class KmpPidsRepository(
    private val carsRepository: CarsRepository,
    private val prefs: PrefsRepo
) : PidsRepository {

    override fun getPids(): Flow<List<PidObj>> = flow {
        val allPids = mutableListOf<PidObj>()

        // 1. Load standard PIDs
        val stdPids = PidUtility.getPidsFromResource("obd2_std_PIDs.csv")
        allPids.addAll(stdPids)

        // 2. Load car specific PIDs
        try {
            val selectedCarId = prefs.selectedCarId
            if (selectedCarId != -1L) {
                val car = carsRepository.getCarById(selectedCarId).first()
                if (car != null && car.isProfessionalMode) {
                    car.csvFiles?.forEach { fileName ->
                        // 1. Try to load from resources
                        val fromRes = PidUtility.getPidsFromResource(fileName)
                        if (fromRes.isNotEmpty()) {
                            allPids.addAll(fromRes)
                        } else {
                            // 2. Try to load from internal storage
                            val internalFiles = FileUtils.getPidFilesFromInternalStorage()
                            val fileInfo = internalFiles.find { it.fileName == fileName }
                            fileInfo?.path?.let { path ->
                                allPids.addAll(PidUtility.getPidsFromFile(path))
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        emit(allPids.distinctBy { it.pidCode })
    }.flowOn(Dispatchers.Default)
}
