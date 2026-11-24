package com.smu.league.settings.packge.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Packge response")
public record PackgeResponse(
        String packageId,
        String packageCode,
        String packageName
) implements Serializable {}
