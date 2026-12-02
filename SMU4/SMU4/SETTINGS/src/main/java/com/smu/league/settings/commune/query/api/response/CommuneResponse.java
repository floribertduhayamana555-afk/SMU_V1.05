package com.smu.league.settings.commune.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Commune response")
public record CommuneResponse(
        String communeId,
        String provinceId,
        String communeName
) implements Serializable { }
