package com.matvappstudio.obdapp.repo.faults

import com.matvappstudio.obdapp.data.db.obd.dao.FaultsDao

class FaultsRepo(val faultsDao: FaultsDao) : IFaultsRepo {

    override fun getFault(code: String) = faultsDao.getFault(code)

}