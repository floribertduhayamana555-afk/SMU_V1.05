package com.smu.league.settings.family.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Family response")
public record FamilyResponse(
        String familyId,
        String familyCode,
        String familyName
) implements Serializable {}
