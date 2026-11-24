package com.smu.league.purchase.purchaseinvoice.query.api.dto;

import com.smu.league.purchase.purchaseinvoice.query.api.response.PurchaseResponse;

import java.io.Serializable;
import java.util.List;

public record AllLookupPurchaseResponse(
        boolean success,
        List<PurchaseResponse> purchaseResponses
) implements Serializable {}
