package com.matvappstudio.brrrum.data.repository

import com.matvappstudio.brrrum.domain.repository.IFaultsRepo

import com.matvappstudio.brrrum.data.db.obd.dao.FaultsDao

class FaultsRepo(val faultsDao: FaultsDao) : IFaultsRepo {

    override fun getFault(code: String) = faultsDao.getFault(code)

}