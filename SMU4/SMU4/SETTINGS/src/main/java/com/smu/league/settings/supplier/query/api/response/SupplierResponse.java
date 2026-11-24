package com.smu.league.settings.supplier.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Supplier response")
public record SupplierResponse(
        String supplierId,
        String supplierCode,
        String supplierName,
        String nickname,
        String phoneNo,
        String nif,
        String rc,
        String address,
        String routeNo,
        String houseNo,
        String status,
        String logCreatedAt,
        String logCreatedDate,
        String logCreatedMonth,
        String logCreatedYear
) implements Serializable {}
