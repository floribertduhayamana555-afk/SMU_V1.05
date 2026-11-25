package com.smu.league.feign.common;

public enum EXPENSE_TYPE {

    PROPRIETY("00", "Propriete"),
    LOYER("01", "Loyer"),
    TRANSPORT("02","Transport"),
    SALAIRE("03","SALAIRE"),
    ALIMENTATION("04","Alimentation"),
    EAU("05","Eau"),
    ELECTRICITE("06","Electricite"),
    TAXE("07","Taxe"),
    AUTRES("08","Autres");


    private final String code;
    private final String name;

    EXPENSE_TYPE(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
}
