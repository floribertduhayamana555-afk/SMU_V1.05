package com.smu.league.settings.province.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Province response")
public record ProvinceResponse(
        String provinceId,
        String provinceName
) implements Serializable { }
