package com.matvappstudio.obdapp.data.repository

import com.matvappstudio.obdapp.domain.repository.IFaultsRepo

import com.matvappstudio.obdapp.data.db.obd.dao.FaultsDao

class FaultsRepo(val faultsDao: FaultsDao) : IFaultsRepo {

    override fun getFault(code: String) = faultsDao.getFault(code)

}