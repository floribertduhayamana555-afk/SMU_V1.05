package com.smu.league.feign.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
@AllArgsConstructor
public enum GENDER {

	MALE ( "MALE", "SGG000" ),
	FEMALE ( "FEMALE", "SGG001" );

private static final Map<String, GENDER> BY_CODE =
        Stream.of ( values ( ) ).collect ( Collectors.toUnmodifiableMap ( GENDER::getCode, c -> c ) );
private final String name;
private final String code;

public static GENDER fromCode (String code) {
	return BY_CODE.getOrDefault ( code, MALE );
}

public static String getNameByCode (String code) {
	for ( GENDER status : values ( ) ) {
		if ( status.code.equals ( code ) ) {
			return status.name;
		}
		
	}
	return code;
}
}