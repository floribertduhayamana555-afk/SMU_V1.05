package com.smu.league.settings.unit.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Unit response")
public record UnitResponse(
        String unitId,
        String unitCode,
        String unitName
) implements Serializable {}
