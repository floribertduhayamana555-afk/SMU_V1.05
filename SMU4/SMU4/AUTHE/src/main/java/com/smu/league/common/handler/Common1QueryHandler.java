package com.smu.league.common.handler;

import com.smu.league.common.dto.LookupCommonResponse;
import com.smu.league.feign.query.dto.LookupCommonCountryResponse;

public interface Common1QueryHandler {
    LookupCommonResponse getCitizenTypes();

    LookupCommonResponse getCivilState();

    LookupCommonResponse getGender();

    LookupCommonResponse getStatus();

    LookupCommonResponse getMonths();

    LookupCommonResponse getExpenseType();

    LookupCommonCountryResponse getCountries();

    LookupCommonResponse getOperationNames();
}
