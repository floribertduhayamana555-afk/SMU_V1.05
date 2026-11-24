package com.smu.league.purchase.purchaseinvoice.core.payload;

import reactor.core.publisher.Mono;

public interface PurchasePayload {
    Mono<String> generateCode();

    Mono<Boolean> verifyPurchaseCode(String purchaseCode);

    Mono<Boolean> verifyPurchaseExists(String purchaseId);
}