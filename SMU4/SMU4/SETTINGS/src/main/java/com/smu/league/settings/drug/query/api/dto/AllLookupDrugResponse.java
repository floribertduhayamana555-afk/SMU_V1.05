package com.smu.league.settings.drug.query.api.dto;

import com.smu.league.settings.drug.query.api.response.DrugResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "All lookup drug response")
public record AllLookupDrugResponse(boolean success, List<DrugResponse> drugResponses) implements Serializable { }
