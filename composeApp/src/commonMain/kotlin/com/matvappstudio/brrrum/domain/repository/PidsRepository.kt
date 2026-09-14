package com.matvappstudio.brrrum.domain.repository

import com.matvappstudio.brrrum.obd.models.PidObj
import kotlinx.coroutines.flow.Flow

interface PidsRepository {
    fun getPids(): Flow<List<PidObj>>
}
