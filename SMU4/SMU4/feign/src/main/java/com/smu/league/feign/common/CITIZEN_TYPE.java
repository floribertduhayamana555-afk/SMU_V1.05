package com.smu.league.feign.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
@AllArgsConstructor
public enum CITIZEN_TYPE {


    PASSPORT("PASSPORT", "SCTC0000"),
    CNI("CNI", "SCTC0001"),
    PERMIT("PERMIT", "SCTC0002"),
    OTHER("OTHER", "SCTC0003");



    private static final Map<String, CITIZEN_TYPE> BY_CODE = Stream.of(values()).collect(Collectors.toUnmodifiableMap(CITIZEN_TYPE::getCode, c -> c));
    private final String name;
    private final String code;

    public static CITIZEN_TYPE fromCode(String code) {
        return BY_CODE.getOrDefault(code, CNI);
    }


    public static String getNameByCode(String code) {
        for (CITIZEN_TYPE status : values()) {
            if (status.code.equals(code)) {
                return status.name;
            }

        }
        return code;
    }
}