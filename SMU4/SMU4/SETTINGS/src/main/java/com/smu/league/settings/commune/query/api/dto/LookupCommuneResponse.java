package com.smu.league.settings.commune.query.api.dto;

import com.smu.league.settings.commune.query.api.response.CommuneResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Lookup commune response")
public record LookupCommuneResponse(boolean success, CommuneResponse communeResponse) implements Serializable { }
