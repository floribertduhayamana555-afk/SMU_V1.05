package com.smu.league.common.handler.impl;


import com.smu.league.common.dto.LookupCommonResponse;
import com.smu.league.common.handler.Common1QueryHandler;
import com.smu.league.common.response.CommonResponse;
import com.smu.league.feign.common.*;
import com.smu.league.feign.query.dto.LookupCommonCountryResponse;
import com.smu.league.feign.query.response.CommonCountryResponse;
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
    public LookupCommonResponse getCitizenTypes() {
        List<CommonResponse> commonResponses = new ArrayList<>();
        commonResponses.add(new CommonResponse(CITIZEN_TYPE.CNI.getCode(), CITIZEN_TYPE.CNI.getName()));
        commonResponses.add(new CommonResponse(CITIZEN_TYPE.PASSPORT.getCode(),
                CITIZEN_TYPE.PASSPORT.getName()));
        commonResponses.add(new CommonResponse(CITIZEN_TYPE.PERMIT.getCode(), CITIZEN_TYPE.PERMIT.getName()));
        commonResponses.add(new CommonResponse(CITIZEN_TYPE.OTHER.getCode(), CITIZEN_TYPE.OTHER.getName()));
        return new LookupCommonResponse(true, commonResponses);
    }

    @Override
    public LookupCommonResponse getCivilState() {
        List<CommonResponse> commonResponses = new ArrayList<>();
        commonResponses.add(new CommonResponse(CIVIL_STATE.SINGLE.getCode(), CIVIL_STATE.SINGLE.getName()));
        commonResponses.add(new CommonResponse(CIVIL_STATE.MARRIED.getCode(), CIVIL_STATE.MARRIED.getName()));
        commonResponses.add(new CommonResponse(CIVIL_STATE.WIDOWED.getCode(), CIVIL_STATE.WIDOWED.getName()));
        commonResponses.add(new CommonResponse(CIVIL_STATE.DIVORCED.getCode(), CIVIL_STATE.DIVORCED.getName()));
        return new LookupCommonResponse(true, commonResponses);
    }


    @Override
    public LookupCommonResponse getGender() {
        List<CommonResponse> commonResponses = new ArrayList<>();
        commonResponses.add(new CommonResponse(GENDER.FEMALE.getCode(), GENDER.FEMALE.getName()));
        commonResponses.add(new CommonResponse(GENDER.MALE.getCode(), GENDER.MALE.getName()));
        return new LookupCommonResponse(true, commonResponses);

    }


    @Override
    public LookupCommonResponse getStatus() {
        List<CommonResponse> commonResponses = Arrays.stream(STATUS.values())
                .map(month -> new CommonResponse(month.getCode(), month.getName()))
                .collect(Collectors.toList());
        return new LookupCommonResponse(true, commonResponses);
    }


    @Override
    public LookupCommonResponse getMonths() {
        List<CommonResponse> commonResponses =
                Arrays.stream(MONTHS.values())
                        .map(month -> new CommonResponse(month.getCode(), month.getName()))
                        .collect(Collectors.toList());
        return new LookupCommonResponse(true, commonResponses);
    }

    @Override
    public LookupCommonResponse getExpenseType() {
        List<CommonResponse> commonResponses =
                Arrays.stream(EXPENSE_TYPE.values())
                        .map(expenseType  -> new CommonResponse(expenseType.getCode(), expenseType.getName()))
                        .collect(Collectors.toList());
        return new LookupCommonResponse(true, commonResponses);
    }


    @Override
    public LookupCommonCountryResponse getCountries() {
        List<CommonCountryResponse> commonResponses = new ArrayList<>();
        for (COUNTRIES country : COUNTRIES.values()) {
            commonResponses.add(new CommonCountryResponse(country.name(), country.getNumeric(),
                    country.getCountry()));
        }
        return new LookupCommonCountryResponse(true, commonResponses);
    }


    @Override
    public LookupCommonResponse getOperationNames() {
        List<CommonResponse> commonResponses =
                Arrays.stream(OPERATION_NAMES.values())
                        .map(expenseType  -> new CommonResponse(expenseType.getCode(), expenseType.getName()))
                        .collect(Collectors.toList());
        return new LookupCommonResponse(true, commonResponses);
    }



}
