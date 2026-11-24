package com.smu.league.purchase.purchaseinvoicedet.query.api.dto;

import com.smu.league.purchase.purchaseinvoicedet.query.api.response.PurchaseDetResponse;

import java.io.Serializable;

public record LookupPurchaseDetResponse(
        boolean success,
        PurchaseDetResponse purchaseDetResponse
) implements Serializable {}
