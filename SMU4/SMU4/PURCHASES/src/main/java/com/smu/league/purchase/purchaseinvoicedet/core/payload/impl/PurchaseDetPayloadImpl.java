package com.smu.league.purchase.purchaseinvoicedet.core.payload.impl;

import com.smu.league.feign.common.Code;
import com.smu.league.purchase.purchaseinvoicedet.core.payload.PurchaseDetPayload;
import com.smu.league.purchase.purchaseinvoicedet.query.api.repository.PurchaseDetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;


@Component
@RequiredArgsConstructor
public class PurchaseDetPayloadImpl implements PurchaseDetPayload {
    private final PurchaseDetRepository purchaseDetRepository;

    @Override
    public void regexpCode(String textCode) {
        String regexpTextCode = "^[A-Z0-9]{6,60}$";
        if (!Pattern.matches(regexpTextCode, textCode)) {
            throw new IllegalArgumentException("Le code doit contenir uniquement des lettres majuscules et des chiffres, et avoir entre 6 et 60 caractères.");
        }
    }




    @Override
    public Mono<String> generateCode() {
        return purchaseDetRepository.count().flatMap(count -> {
            if (count == 0) {
                return Mono.just("P1D1000000000");}
            return purchaseDetRepository.findByCodeDesc()
                    .next()
                    .map(last -> Code.generatePurchaseDetCode(last.getPurchaseDetCode()))
                    .defaultIfEmpty("P1D1000000000");
        });
    }
}
