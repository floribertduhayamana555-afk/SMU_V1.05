package com.smu.league.feign.common;

public enum TYPE_CATEGORY_TYPE {
    AGRICULTURE   ("TCT000000000",  "AGRICULTURE"),
    FARMING("TCT000000001",  "FARMING"),
    MANUFACTURE("TCT000000002",  "MANUFACTURE");

    private final String code;
    private final String name;

    TYPE_CATEGORY_TYPE(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
