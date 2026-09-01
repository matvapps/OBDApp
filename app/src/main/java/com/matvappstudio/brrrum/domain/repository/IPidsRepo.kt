package com.matvappstudio.brrrum.domain.repository

import com.matvappstudio.brrrum.obd.models.PidObj
import io.reactivex.Flowable

interface IPidsRepo {
    fun getPids(): Flowable<List<PidObj>>
}