package com.smu.league.settings.colline.query.api.dto;

import com.smu.league.settings.colline.query.api.response.CollineQuarterResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Lookup colline quarter response")
public record LookupCollineQuarterResponse(boolean success, CollineQuarterResponse collineQuarterResponse) implements Serializable { }
