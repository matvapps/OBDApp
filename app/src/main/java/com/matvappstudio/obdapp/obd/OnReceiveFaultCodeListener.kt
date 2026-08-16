package com.matvappstudio.obdapp.obd

/**
 * Created by Alexandr.
 */
interface OnReceiveFaultCodeListener {
    fun onReceiveFaultCode(faultCode: String)
}