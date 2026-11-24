package com.smu.league.closure.query.api.dto;

import com.smu.league.closure.query.api.response.ClosureResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Lookup closure response")
public record LookupClosureResponse(boolean success, ClosureResponse closureResponse) implements Serializable { }
