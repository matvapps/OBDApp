package com.matvappstudio.obdapp.repo.pids

import com.matvappstudio.obdapp.obd.models.PidObj
import io.reactivex.Flowable

interface IPidsRepo {
    fun getPids(): Flowable<List<PidObj>>
}