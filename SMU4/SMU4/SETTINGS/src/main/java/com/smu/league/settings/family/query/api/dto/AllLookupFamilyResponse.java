package com.smu.league.settings.family.query.api.dto;

import com.smu.league.settings.family.query.api.response.FamilyResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "All lookup family response")
public record AllLookupFamilyResponse(boolean success, List<FamilyResponse> familyResponses) implements Serializable { }
