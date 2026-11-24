package com.smu.league.crash.query.api.dto;

import com.smu.league.crash.query.api.response.CrashResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "All  lookup crash response")
public record AllLookupCrashResponse(boolean success, List<CrashResponse> crashResponses) implements Serializable { }
