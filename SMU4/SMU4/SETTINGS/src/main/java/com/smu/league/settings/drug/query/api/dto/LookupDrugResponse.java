package com.smu.league.settings.drug.query.api.dto;

import com.smu.league.settings.drug.query.api.response.DrugResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Lookup drug response")
public record LookupDrugResponse(boolean success, DrugResponse drugResponse) implements Serializable { }
