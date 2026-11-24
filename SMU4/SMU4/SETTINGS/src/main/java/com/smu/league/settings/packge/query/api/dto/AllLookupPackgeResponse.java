package com.smu.league.settings.packge.query.api.dto;

import com.smu.league.settings.packge.query.api.response.PackgeResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "All lookup package response")
public record AllLookupPackgeResponse(boolean success, List<PackgeResponse> packageResponses) implements Serializable { }
