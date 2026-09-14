package com.matvappstudio.brrrum.data.repository

import com.matvappstudio.brrrum.data.db.app.kmp.dao.FaultsDao
import com.matvappstudio.brrrum.data.local.db.dao.ObdFaultsDao
import com.matvappstudio.brrrum.domain.repository.FaultsRepository
import com.matvappstudio.brrrum.obd.models.Fault
import kotlinx.coroutines.flow.Flow

class KmpFaultsRepository(
    private val dao: FaultsDao,
    private val dictionaryDao: ObdFaultsDao
) : FaultsRepository {
    override suspend fun getFault(code: String): Fault? {
        return dictionaryDao.getFault(code) ?: dao.getFault(code)
    }
    
    override fun getAllFaults(): Flow<List<Fault>> = dao.getAllFaults()
    
    override suspend fun clearSavedFaults() {
        // Implement if needed
    }
}
