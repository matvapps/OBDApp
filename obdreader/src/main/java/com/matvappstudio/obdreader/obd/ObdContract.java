package com.matvappstudio.obdreader.obd;

import java.util.Arrays;

public class ObdContract {

    public static String CONNECTION_STATUS = "connection_status";
    public static String DEVICE_NAME = "device_name";

    public enum ConnectionStatus {
        UNABLE_TO_CONNECT("unable_to_connect"),
        CONNECTION_LOST("connection_lost"),
        WIFI_CONNECTION_FAILED("wifi_connection_failed"),
        BT_CONNECTION_FAILED("bt_connection_failed");

        private String value;

        ConnectionStatus(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public static ConnectionStatus fromValue(String value) {
            return Arrays.stream(ConnectionStatus.values())
                    .filter(env -> env.value.equals(value))
                    .findFirst().get();
        }

    }

}
