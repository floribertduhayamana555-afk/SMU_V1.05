package com.smu.league.settings.unit.query.api.dto;

import com.smu.league.settings.unit.query.api.response.UnitResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "All lookup unit response")
public record AllLookupUnitResponse(boolean success, List<UnitResponse> unitResponses) implements Serializable { }
