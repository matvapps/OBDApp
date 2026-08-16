package com.matvappstudio.obdapp.repo.faults

import com.matvappstudio.obdapp.obd.models.Fault
import io.reactivex.Single

interface IFaultsRepo {

    fun getFault(code: String): Single<Fault>

}