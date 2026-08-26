package com.matvappstudio.obdapp.dashboarddevices.util;

public interface OnSectionChangeListener {
    /**
     * Notification that the section has changed.
     *
     * @param oldSection where speed value came from.
     * @param newSection where speed value moved to.
     */
    void onSectionChangeListener(byte oldSection, byte newSection);
}
