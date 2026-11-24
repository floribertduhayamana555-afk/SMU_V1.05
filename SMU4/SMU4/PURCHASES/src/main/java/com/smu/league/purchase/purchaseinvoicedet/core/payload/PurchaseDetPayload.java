package com.smu.league.purchase.purchaseinvoicedet.core.payload;


import reactor.core.publisher.Mono;

public interface PurchaseDetPayload {
    void regexpCode(String textCode);

    Mono<String> generateCode();
}