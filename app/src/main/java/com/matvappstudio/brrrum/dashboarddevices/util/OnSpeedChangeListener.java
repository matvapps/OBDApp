package com.matvappstudio.brrrum.dashboarddevices.util;


import com.matvappstudio.brrrum.dashboarddevices.base.Gauge;

public interface OnSpeedChangeListener {
    /**
     * Notification that the speed has changed.
     *
     * @param gauge the gauge who change.
     * @param isSpeedUp if speed increase.
     * @param isByTremble true if speed has changed by Tremble.
     */
    void onSpeedChange(Gauge gauge, boolean isSpeedUp, boolean isByTremble);
}
