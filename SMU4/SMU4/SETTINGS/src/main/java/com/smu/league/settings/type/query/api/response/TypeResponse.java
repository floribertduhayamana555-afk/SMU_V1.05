package com.smu.league.settings.type.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Type response")
public record TypeResponse(
        String typeId,
        String typeCode,
        String typeName
) implements Serializable {}
