package com.smu.league.common.handler.impl;


import com.smu.league.common.dto.LookupCommonResponse;
import com.smu.league.common.handler.Common1QueryHandler;
import com.smu.league.common.response.CommonResponse;
import com.smu.league.feign.common.CIVIL_STATE;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class Common1QueryHandlerImpl implements Common1QueryHandler {

@Override
public LookupCommonResponse getCITIZEN_TYPE ( ) {
	List<CommonResponse> commonResponses = new ArrayList<> ( );
	commonResponses.add ( new CommonResponse ( CITIZEN_TYPE.CNI.getCode ( ), CITIZEN_TYPE.CNI.getName ( ) ) );
	commonResponses.add ( new CommonResponse ( CITIZEN_TYPE.PASSPORT.getCode ( ),
            CITIZEN_TYPE.PASSPORT.getName ( ) ) );
	commonResponses.add ( new CommonResponse ( CITIZEN_TYPE.PERMIT.getCode ( ), CITIZEN_TYPE.PERMIT.getName ( ) ) );
	commonResponses.add ( new CommonResponse ( CITIZEN_TYPE.OTHER.getCode ( ), CITIZEN_TYPE.OTHER.getName ( ) ) );
	return new LookupCommonResponse ( true, commonResponses );
}

@Override
public LookupCommonResponse getCivilState ( ) {
	List<CommonResponse> commonResponses = new ArrayList<> ( );
	commonResponses.add ( new CommonResponse ( CIVIL_STATE.SINGLE.getCode ( ), CIVIL_STATE.SINGLE.getName ( ) ) );
	commonResponses.add ( new CommonResponse ( CIVIL_STATE.MARRIED.getCode ( ), CIVIL_STATE.MARRIED.getName ( ) ) );
	commonResponses.add ( new CommonResponse ( CIVIL_STATE.WIDOWED.getCode ( ), CIVIL_STATE.WIDOWED.getName ( ) ) );
	commonResponses.add ( new CommonResponse ( CIVIL_STATE.DIVORCED.getCode ( ), CIVIL_STATE.DIVORCED.getName ( ) ) );
	return new LookupCommonResponse ( true, commonResponses );
}


@Override
public LookupCommonResponse getCommiteeTypes ( ) {
	List<CommonResponse> commonResponses = new ArrayList<> ( );
	commonResponses.add ( new CommonResponse ( CommitteeTypes.VILLAGE.getCode ( ),
            CommitteeTypes.VILLAGE.getName ( ) ) );
	commonResponses.add ( new CommonResponse ( CommitteeTypes.COUNTRY.getCode ( ),
            CommitteeTypes.COUNTRY.getName ( ) ) );
	commonResponses.add ( new CommonResponse ( CommitteeTypes.CENTER.getCode ( ),
            CommitteeTypes.CENTER.getName ( ) ) );
	return new LookupCommonResponse ( true, commonResponses );
	
}

@Override
public LookupCommonResponse getGender ( ) {
	List<CommonResponse> commonResponses = new ArrayList<> ( );
	commonResponses.add ( new CommonResponse ( Gender.FEMALE.getCode ( ), Gender.FEMALE.getName ( ) ) );
	commonResponses.add ( new CommonResponse ( Gender.MALE.getCode ( ), Gender.MALE.getName ( ) ) );
	return new LookupCommonResponse ( true, commonResponses );
	
}

@Override
public LookupCommonResponse getStafTypes ( ) {
	List<CommonResponse> commonResponses = new ArrayList<> ( );
	commonResponses.add ( new CommonResponse ( StaffTypes.VILLAGE.getCode ( ), StaffTypes.VILLAGE.getName ( ) ) );
	commonResponses.add ( new CommonResponse ( StaffTypes.COUNTRY.getCode ( ), StaffTypes.COUNTRY.getName ( ) ) );
	commonResponses.add ( new CommonResponse ( StaffTypes.CENTER.getCode ( ), StaffTypes.CENTER.getName ( ) ) );
	return new LookupCommonResponse ( true, commonResponses );
	
	
}


@Override
public LookupCommonResponse getStatus ( ) {
	List<CommonResponse> commonResponses = new ArrayList<> ( );
	commonResponses.add ( new CommonResponse ( Status.DISABLE.getCode ( ), Status.DISABLE.getName ( ) ) );
	commonResponses.add ( new CommonResponse ( Status.ENABLE.getCode ( ), Status.ENABLE.getName ( ) ) );
	commonResponses.add ( new CommonResponse ( Status.PENDING.getCode ( ), Status.PENDING.getName ( ) ) );
	commonResponses.add ( new CommonResponse ( Status.ARCHIVED.getCode ( ), Status.ARCHIVED.getName ( ) ) );
	return new LookupCommonResponse ( true, commonResponses );
	
}


@Override
public LookupCommonResponse getVillageCategories ( ) {
	List<CommonResponse> commonResponses = new ArrayList<> ( );
	commonResponses.add ( new CommonResponse ( VillageCategories.MODEL.getCode ( ),
            VillageCategories.MODEL.getName ( ) ) );
	commonResponses.add ( new CommonResponse ( VillageCategories.PILOT.getCode ( ),
            VillageCategories.PILOT.getName ( ) ) );
	commonResponses.add ( new CommonResponse ( VillageCategories.SELF_SUPPORTED.getCode ( ),
            VillageCategories.SELF_SUPPORTED.getName ( ) ) );
	return new LookupCommonResponse ( true, commonResponses );
	
}


@Override
public LookupCommonResponse getMonths ( ) {
	List<CommonResponse> commonResponses =
            Arrays.stream ( Months.values ( ) ).map ( month -> new CommonResponse ( month.getCode ( ),
                    month.getName ( ) ) ).collect ( Collectors.toList ( ) );
	
	return new LookupCommonResponse ( true, commonResponses );
}


@Override
public LookupCommonCountryResponse getCountries ( ) {
	List<CommonCountryResponse> commonResponses = new ArrayList<> ( );
	for ( WorldCountries country : WorldCountries.values ( ) ) {
		commonResponses.add ( new CommonCountryResponse ( country.name ( ), country.getNumeric ( ),
                country.getCountry ( ) ) );
	}
	return new LookupCommonCountryResponse ( true, commonResponses );
}


}
