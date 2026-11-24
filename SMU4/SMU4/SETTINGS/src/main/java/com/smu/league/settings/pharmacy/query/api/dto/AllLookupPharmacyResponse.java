package com.smu.league.settings.pharmacy.query.api.dto;

import com.smu.league.feign.query.response.PharmacyResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "All lookup pharmacy response")
public record AllLookupPharmacyResponse(boolean success, List<PharmacyResponse> pharmacyResponses) implements Serializable { }
