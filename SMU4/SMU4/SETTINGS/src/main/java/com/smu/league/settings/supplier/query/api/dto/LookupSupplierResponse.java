package com.smu.league.settings.supplier.query.api.dto;

import com.smu.league.settings.supplier.query.api.response.SupplierResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Lookup supplier response")
public record LookupSupplierResponse(boolean success, SupplierResponse supplierResponse) implements Serializable { }
