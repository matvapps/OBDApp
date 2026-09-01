package com.matvappstudio.brrrum.data.repository

import android.content.Context
import com.matvappstudio.brrrum.domain.repository.ICarsRepo
import com.matvappstudio.brrrum.domain.repository.IPidsRepo
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.obd.models.PidObj
import com.matvappstudio.brrrum.utils.PidUtility
import io.reactivex.Flowable
import io.reactivex.schedulers.Schedulers
import timber.log.Timber
import java.io.File

class PidsRepo(
    private val context: Context,
    private val carsRepo: ICarsRepo,
    private val prefs: PrefsRepo
) : IPidsRepo {
    override fun getPids(): Flowable<List<PidObj>> {
        return Flowable.fromCallable {
            val allPids = mutableListOf<PidObj>()

            // 1. Always load standard PIDs
            val stdPids = PidUtility.getPidsFromAssets(context, "obd2_std_PIDs.csv")
            Timber.d("PidsRepo: Loaded ${stdPids.size} standard PIDs")
            allPids.addAll(stdPids)

            // 2. Load PIDs for selected car profile
            try {
                val selectedCarId = prefs.selectedCarId
                if (selectedCarId != -1L) {
                    // Using getAllCars().firstElement() is safer as it won't hang if car is missing
                    val cars = carsRepo.getAllCars().firstElement().blockingGet() ?: emptyList()
                    val car = cars.find { it.id == selectedCarId }
                    
                    if (car != null && car.isProfessionalMode) {
                        Timber.d("PidsRepo: Professional Mode ON. Loading PIDs for car ${car.name}, files=${car.csvFiles}")
                        car.csvFiles?.forEach { fileName ->
                            // Try filesDir first (uploaded/custom files)
                            val file = File(context.filesDir, fileName)
                            if (file.exists()) {
                                allPids.addAll(PidUtility.getPidsFromFile(file))
                            } else {
                                // Try assets (bundled files)
                                try {
                                    allPids.addAll(PidUtility.getPidsFromAssets(context, fileName))
                                } catch (_: Exception) {}
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "PidsRepo: Error loading car PIDs")
            }

            val finalPids = allPids.distinctBy { it.pidCode }
            Timber.d("PidsRepo: Returning ${finalPids.size} total PIDs")
            finalPids
        }
    }
}
