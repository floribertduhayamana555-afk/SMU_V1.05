package com.smu.league.feign.query.dto;

import com.smu.league.feign.query.response.CommonCountryResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "All lookup common responses")
public record LookupCommonCountryResponse(boolean success, List<CommonCountryResponse> commonCountryResponses) implements Serializable {}
