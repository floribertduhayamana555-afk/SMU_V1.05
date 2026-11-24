package com.smu.league.feign.common;

public enum PaymentStatus {
    PAID("01", "PAID"),
    PENDIND("00", "PENDIND"),
    CANCELED("02","CANCELED");

    private final String code;
    private final String name;

    PaymentStatus(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
}
