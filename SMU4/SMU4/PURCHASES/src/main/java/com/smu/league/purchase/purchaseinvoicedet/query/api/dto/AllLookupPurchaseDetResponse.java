package com.smu.league.purchase.purchaseinvoicedet.query.api.dto;

import com.smu.league.purchase.purchaseinvoicedet.query.api.response.PurchaseDetResponse;

import java.io.Serializable;
import java.util.List;

public record AllLookupPurchaseDetResponse(
        boolean success,
        List<PurchaseDetResponse> purchaseDetResponses
) implements Serializable {}
