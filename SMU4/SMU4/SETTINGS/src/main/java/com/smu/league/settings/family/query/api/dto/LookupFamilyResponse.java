package com.smu.league.settings.family.query.api.dto;

import com.smu.league.settings.family.query.api.response.FamilyResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Lookup family response")
public record LookupFamilyResponse(boolean success, FamilyResponse familyResponse) implements Serializable { }
