package com.smu.league.invoicedet.core.payload.impl;

import com.smu.league.feign.common.Code;
import com.smu.league.invoicedet.core.payload.InvoiceDetPayload;
import com.smu.league.invoicedet.query.api.repository.InvoiceDetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class InvoiceDetPayloadImpl implements InvoiceDetPayload {

    private final InvoiceDetRepository invoiceDetRepository;

    @Override
    public Mono<Boolean> verifyInvoiceDetCode(String invoiceDetCode) {
        return invoiceDetRepository.findByInvoiceDetCode(invoiceDetCode)
                .hasElement()
                .map(exists -> !exists);
    }

    @Override
    public Mono<Boolean> verifyInvoiceDetExists(String invoiceDetId) {
        return invoiceDetRepository.existsById(invoiceDetId);
    }


    @Override
    public Mono<String> generateCode() {
        return invoiceDetRepository.count().flatMap(count -> {
            if (count == 0) {
                return Mono.just("I1T1000000000");
            }
            return invoiceDetRepository.findByCodeDetDesc().next()
                    .map(last -> Code.generateInvoiceDetCode(last.getInvoiceCode()))
                    .defaultIfEmpty("I1T1000000000");
        });
    }



}
