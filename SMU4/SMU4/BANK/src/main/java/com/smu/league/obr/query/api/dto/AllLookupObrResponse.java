package com.smu.league.obr.query.api.dto;

import com.smu.league.obr.query.api.response.ObrResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "All lookup obr response")
public record AllLookupObrResponse(boolean success, List<ObrResponse> obrResponses) implements Serializable { }
