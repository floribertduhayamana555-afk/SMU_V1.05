package com.smu.league.settings.type.query.api.dto;

import com.smu.league.settings.type.query.api.response.TypeResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Lookup type response")
public record LookupTypeResponse(boolean success, TypeResponse typeResponse) implements Serializable { }
