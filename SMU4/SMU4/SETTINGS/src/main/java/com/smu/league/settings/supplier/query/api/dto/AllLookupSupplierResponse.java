package com.smu.league.settings.supplier.query.api.dto;

import com.smu.league.settings.supplier.query.api.response.SupplierResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "All lookup supplier response")
public record AllLookupSupplierResponse(boolean success, List<SupplierResponse> supplierResponses) implements Serializable { }
