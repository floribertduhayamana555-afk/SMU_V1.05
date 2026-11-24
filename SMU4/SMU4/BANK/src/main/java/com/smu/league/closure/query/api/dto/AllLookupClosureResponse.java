package com.smu.league.closure.query.api.dto;

import com.smu.league.closure.query.api.response.ClosureResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "All  lookup closure response")
public record AllLookupClosureResponse(boolean success, List<ClosureResponse> closureResponses) implements Serializable { }
