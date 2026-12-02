package com.smu.league.settings.zone.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Zone response")
public record ZoneResponse(
        String zoneId,
        String communeId,
        String zoneName
) implements Serializable { }
