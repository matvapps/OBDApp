package com.matvappstudio.brrrum.domain.repository

import com.matvappstudio.brrrum.obd.models.Fault
import kotlinx.coroutines.flow.Flow

interface FaultsRepository {
    suspend fun getFault(code: String): Fault?
    fun getAllFaults(): Flow<List<Fault>>
    suspend fun clearSavedFaults()
}
