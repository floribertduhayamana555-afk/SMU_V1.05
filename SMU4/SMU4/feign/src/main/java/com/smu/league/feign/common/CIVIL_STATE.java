package com.smu.league.feign.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
@AllArgsConstructor
public enum CIVIL_STATE {
	SINGLE ( "SINGLE", "SCSCC0000" ), MARRIED ( "MARRIED", "SCSCC0001" ), DIVORCED ( "DIVORCED", "SCSCC0002" ),
	WIDOWED ( "WIDOWED", "SCSCC0003" );
private static final Map<String, CIVIL_STATE> BY_CODE =
		Stream.of ( values ( ) ).collect ( Collectors.toUnmodifiableMap ( CIVIL_STATE::getCode, c -> c ) );
private final String name;
private final String code;

public static CIVIL_STATE fromCode (String code) {
	return BY_CODE.getOrDefault ( code, SINGLE );
}

public static String getNameByCode (String code) {
	for ( CIVIL_STATE status : values ( ) ) {
		if ( status.code.equals ( code ) ) {
			return status.name;
		}
		
	}
	return code;
}
}