package com.smu.league.feign.query.dto;

import com.smu.league.feign.query.response.PharmacyResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Lookup pharmacy response")
public record LookupPharmacyResponse(boolean success, PharmacyResponse pharmacyResponse) implements Serializable { }
