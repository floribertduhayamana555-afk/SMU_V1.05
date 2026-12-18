package com.smu.league.feign.query.dto;

import com.smu.league.feign.query.response.DrugResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Lookup drug response")
public record LookupDrugResponse(boolean success, DrugResponse drugResponse) implements Serializable { }
