package com.smu.league.feign.common;

public enum CONTROL_TYPE {
    WEEKLY   ("CLT000000001",  "HEBDOMADAIRE"),
    MONTHLY("CLT000000002",  "MENSUEL"),
    TRIMESTER("CLT000000003",  "TRIMESTRIEL");

    private final String code;
    private final String name;

    CONTROL_TYPE(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public static String getName(String code) {
        for (CONTROL_TYPE type : values()) {
            if (type.code.equals(code)) {
                return type.name;
            }
        }
        return null;
    }
}
