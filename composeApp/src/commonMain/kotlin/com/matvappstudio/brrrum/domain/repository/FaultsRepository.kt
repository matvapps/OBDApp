package com.matvappstudio.brrrum.domain.repository

import com.matvappstudio.brrrum.obd.models.Fault
import kotlinx.coroutines.flow.Flow

interface FaultsRepository {
    suspend fun getFault(code: String): Fault?
    suspend fun getFaults(codes: List<String>): List<Fault> {
        return codes.mapNotNull { getFault(it) }
    }
    fun getAllFaults(): Flow<List<Fault>>
    suspend fun clearSavedFaults()
}
