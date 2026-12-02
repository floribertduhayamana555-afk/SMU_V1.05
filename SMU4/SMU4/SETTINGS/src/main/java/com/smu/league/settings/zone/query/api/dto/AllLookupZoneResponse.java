package com.smu.league.settings.zone.query.api.dto;

import com.smu.league.settings.zone.query.api.response.ZoneResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "All lookup zone response")
public record AllLookupZoneResponse(boolean success, List<ZoneResponse> zoneResponses) implements Serializable { }
