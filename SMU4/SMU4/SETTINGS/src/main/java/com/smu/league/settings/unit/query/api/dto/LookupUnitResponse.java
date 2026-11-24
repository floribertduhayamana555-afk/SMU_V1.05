package com.smu.league.settings.unit.query.api.dto;

import com.smu.league.settings.unit.query.api.response.UnitResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Lookup unit response")
public record LookupUnitResponse(boolean success, UnitResponse unitResponse) implements Serializable { }
