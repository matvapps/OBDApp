package com.matvappstudio.obdapp.repo.pids

import com.matvappstudio.obdapp.data.db.obd.dao.PidDao
import com.matvappstudio.obdapp.obd.models.PidObj
import io.reactivex.Flowable

class PidsRepo(private val pidDao: PidDao) : IPidsRepo {
    override fun getPids(): Flowable<List<PidObj>> = pidDao.defaultPids
}