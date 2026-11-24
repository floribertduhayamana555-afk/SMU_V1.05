package com.smu.league.feign.common;

public enum PRODUCT_TYPE {
    SEED("PRD-SEED", "Seed"),
    FERTILIZER("PRD-FERT", "Fertilizer"),
    PESTICIDE("PRD-PEST", "Pesticide"),
    TOOL("PRD-TOOL", "Tool"),
    EQUIPMENT("PRD-EQUIP", "Equipment");

    private final String code;
    private final String name;

    PRODUCT_TYPE(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
}
