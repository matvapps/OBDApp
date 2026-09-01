package com.matvappstudio.brrrum.domain.repository

import com.matvappstudio.brrrum.obd.models.Fault
import io.reactivex.Single

interface IFaultsRepo {

    fun getFault(code: String): Single<Fault>

}