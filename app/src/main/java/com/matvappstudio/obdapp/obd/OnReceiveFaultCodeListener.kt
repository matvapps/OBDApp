package com.matvappstudio.obdapp.obd

import com.matvappstudio.obdapp.obd.models.FaultStatus

/**
 * Created by Alexandr.
 */
interface OnReceiveFaultCodeListener {
    fun onReceiveFaultCode(faultCode: String, status: FaultStatus)
}