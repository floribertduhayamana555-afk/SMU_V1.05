package com.smu.league.purchase.purchaseinvoicedet.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "PurchaseDet response")
public record PurchaseDetResponse(
        String purchaseDetId,
        String purchaseDetCode,
        String purchaseCode,
        String invoiceNumber,
        String invoiceDate,
        String lot,
        String supplierCode,
        String supplierName,
        String drugName,
        String drugCode,
        double qty,
        String expiration,
        String expirationStatus,
        String expirationValidator,
        double pa,
        String familyCode,
        String familyName,
        String unitCode,
        String unitName,
        String typeCode,
        String typeName,
        String packageCode,
        String packageName,
        String dosage,
        String issuedBy,
        String pharmacyCode,
        String pharmacyName,
        String status,
        String logCreatedAt,
        String logCreatedDate,
        String logCreatedMonth,
        String logCreatedYear
) implements Serializable {
}
