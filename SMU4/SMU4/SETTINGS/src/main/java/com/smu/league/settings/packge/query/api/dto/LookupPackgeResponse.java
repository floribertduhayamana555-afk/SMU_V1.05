package com.smu.league.settings.packge.query.api.dto;

import com.smu.league.settings.packge.query.api.response.PackgeResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Lookup package response")
public record LookupPackgeResponse(boolean success, PackgeResponse packageResponse) implements Serializable { }
