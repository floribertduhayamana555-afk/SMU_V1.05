package com.smu.league.obr.query.api.dto;

import com.smu.league.obr.query.api.response.ObrResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Lookup obr response")
public record LookupObrResponse(boolean success, ObrResponse obrResponse) implements Serializable { }
