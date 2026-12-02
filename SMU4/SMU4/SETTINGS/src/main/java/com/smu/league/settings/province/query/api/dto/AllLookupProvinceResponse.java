package com.smu.league.settings.province.query.api.dto;

import com.smu.league.settings.province.query.api.response.ProvinceResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "All lookup province response")
public record AllLookupProvinceResponse(boolean success, List<ProvinceResponse> provinceResponses) implements Serializable { }
