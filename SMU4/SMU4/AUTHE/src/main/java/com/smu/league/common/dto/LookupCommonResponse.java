package com.smu.league.common.dto;

import com.smu.league.common.response.CommonResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "All lookup common responses")
public record LookupCommonResponse(boolean success, List<CommonResponse> commonResponses) implements Serializable {}
