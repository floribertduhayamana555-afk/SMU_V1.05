package com.smu.league.feign.common;

public enum Status {

    DISABLE("00", "Disabled"),
    ENABLE("01", "Enabled"),
    DELETE("02","Deleted"),
    ANNULLE("03","Annulle"),
    INVALID("04","Invalid"),
    VALID("05","Valid");


    private final String code;
    private final String name;

    Status(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
}
