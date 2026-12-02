package com.smu.league.settings.commune.query.api.dto;

import com.smu.league.settings.commune.query.api.response.CommuneResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "All lookup commune response")
public record AllLookupCommuneResponse(boolean success, List<CommuneResponse> communeResponses) implements Serializable { }
