package com.smu.league.settings.colline.query.api.dto;

import com.smu.league.settings.colline.query.api.response.CollineQuarterResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "All lookup colline quarter response")
public record AllLookupCollineQuarterResponse(boolean success, List<CollineQuarterResponse> collineQuarterResponses) implements Serializable { }
