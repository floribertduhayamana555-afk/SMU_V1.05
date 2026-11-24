package com.smu.league.settings.type.query.api.dto;

import com.smu.league.settings.type.query.api.response.TypeResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "All lookup type response")
public record AllLookupTypeResponse(boolean success, List<TypeResponse> typeResponses) implements Serializable { }
