package com.smu.league.settings.province.query.api.dto;

import com.smu.league.settings.province.query.api.response.ProvinceResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Lookup province response")
public record LookupProvinceResponse(boolean success, ProvinceResponse provinceResponse) implements Serializable { }
