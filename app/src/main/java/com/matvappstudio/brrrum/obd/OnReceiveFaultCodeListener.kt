package com.matvappstudio.brrrum.obd

import com.matvappstudio.brrrum.obd.models.FaultStatus

/**
 * Created by Alexandr.
 */
interface OnReceiveFaultCodeListener {
    fun onReceiveFaultCode(faultCode: String, status: FaultStatus)
}