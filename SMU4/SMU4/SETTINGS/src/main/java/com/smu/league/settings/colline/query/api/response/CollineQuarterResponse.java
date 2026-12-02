package com.smu.league.settings.colline.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "CollineQuarter response")
public record CollineQuarterResponse(
        String collineQuarterId,
        String zoneId,
        String collineQuarterName
) implements Serializable { }
