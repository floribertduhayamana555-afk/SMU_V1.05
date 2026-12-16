package com.smu.league.purchase.purchaseinvoice.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Purchase response")
public record PurchaseResponse(
        String purchaseId,
        String purchaseCode,
        String invoiceDate,
        double price,
        String supplierCode,
        String supplierName,
        String username,
        String pharmacyCode,
        String pharmacyName,
        String status,
        String logCreatedAt,
        String logCreatedDate,
        String logCreatedMonth,
        String logCreatedYear
) implements Serializable {}
