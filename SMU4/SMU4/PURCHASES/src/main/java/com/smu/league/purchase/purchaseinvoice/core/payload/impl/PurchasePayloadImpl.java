package com.smu.league.purchase.purchaseinvoice.core.payload.impl;

import com.smu.league.feign.common.Code;
import com.smu.league.purchase.purchaseinvoice.core.payload.PurchasePayload;
import com.smu.league.purchase.purchaseinvoice.query.api.repository.PurchaseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class PurchasePayloadImpl implements PurchasePayload {

    private final PurchaseRepository purchaseRepository;

    @Override
    public Mono<String> generateCode() {
        return purchaseRepository.count().flatMap(count -> {
            if (count == 0) {
                return Mono.just("P1R1000000000");
            }
            return purchaseRepository.findByCodeDesc()
                    .next()
                    .map(last -> Code.generatePurchaseCode(last.getPurchaseCode()))
                    .defaultIfEmpty("P1R1000000000");
        });
    }

    @Override
    public Mono<Boolean> verifyPurchaseCode(String purchaseCode) {
        return purchaseRepository.findByPurchaseCode(purchaseCode)
                .hasElement()
                .map(exists -> !exists);
    }

    @Override
    public Mono<Boolean> verifyPurchaseExists(String purchaseId) {
        return purchaseRepository.existsById(purchaseId);
    }
}
