package com.smu.league.crash.query.api.dto;

import com.smu.league.crash.query.api.response.CrashResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Lookup crash response")
public record LookupCrashResponse(boolean success, CrashResponse crashResponse) implements Serializable { }
