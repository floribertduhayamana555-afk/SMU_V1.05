package com.smu.league.mapping.zone.query.api.dto;

import com.smu.league.mapping.zone.query.api.response.ZoneResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Lookup zone response")
public record LookupZoneResponse(boolean success, ZoneResponse zoneResponse) implements Serializable { }
