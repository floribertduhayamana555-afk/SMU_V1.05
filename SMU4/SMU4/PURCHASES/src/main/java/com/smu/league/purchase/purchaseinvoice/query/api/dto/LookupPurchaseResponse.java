package com.smu.league.purchase.purchaseinvoice.query.api.dto;

import com.smu.league.purchase.purchaseinvoice.query.api.response.PurchaseResponse;

import java.io.Serializable;

public record LookupPurchaseResponse(
        boolean success,
        PurchaseResponse purchaseResponse
) implements Serializable {}
