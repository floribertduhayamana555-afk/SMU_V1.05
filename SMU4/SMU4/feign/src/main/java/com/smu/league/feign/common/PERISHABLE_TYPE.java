package com.smu.league.feign.common;

public enum PERISHABLE_TYPE {
    PERISHABLE   ("PER000000001",  "PERISHABLE"),
    NO_PERISHABLE("PER000000000",  "NO PERISHABLE");

    private final String code;
    private final String name;

    PERISHABLE_TYPE(String code, String name) {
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
