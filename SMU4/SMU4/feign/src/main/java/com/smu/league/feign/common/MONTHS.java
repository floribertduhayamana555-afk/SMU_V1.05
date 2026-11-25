package com.smu.league.feign.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
@AllArgsConstructor
public enum MONTHS {
	JANUARY ( "JANUARY", "01" ), FEBRUARY ( "FEBRUARY", "02" ), MARCH ( "MARCH", "03" ), APRIL ( "APRIL", "04" ),
    MAY ( "MAY", "05" ), JUNE ( "JUNE", "06" ), JULY ( "JULY", "07" ), AUGUST ( "AUGUST", "08" ), SEPTEMBER (
            "SEPTEMBER", "09" ), OCTOBER ( "OCTOBER", "10" ), NOVEMBER ( "NOVEMBER", "11" ), DECEMBER ( "DECEMBER",
            "12" );

private static final Map<String, MONTHS> BY_CODE =
        Stream.of ( values ( ) ).collect ( Collectors.toUnmodifiableMap ( MONTHS::getCode, c -> c ) );
private final String name;
private final String code;

public static MONTHS fromCode (String code) {
	return BY_CODE.getOrDefault ( code, JANUARY );
}

// Optionnel: Méthode pour obtenir par nom
public static MONTHS fromName (String name) {
	for ( MONTHS month : values ( ) ) {
		if ( month.name.equalsIgnoreCase ( name ) ) {
			return month;
		}
	}
	return JANUARY;
}


public static String getNameByCode (String code) {
	for ( MONTHS status : values ( ) ) {
		if ( status.code.equals ( code ) ) {
			return status.name;
		}
		
	}
	return code;
}


}