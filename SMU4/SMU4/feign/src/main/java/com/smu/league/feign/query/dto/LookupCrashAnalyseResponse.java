package com.smu.league.feign.query.dto;

import com.smu.league.feign.query.response.CrashAnalyseResponse;

public record LookupCrashAnalyseResponse(
        boolean success,
        CrashAnalyseResponse crashAnalyseResponse
) {}
