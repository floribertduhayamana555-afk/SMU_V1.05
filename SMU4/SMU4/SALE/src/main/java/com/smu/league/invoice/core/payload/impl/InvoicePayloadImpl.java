package com.smu.league.invoice.core.payload.impl;

import com.smu.league.feign.common.CODE;
import com.smu.league.invoice.core.payload.InvoicePayload;
import com.smu.league.invoice.query.api.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class InvoicePayloadImpl implements InvoicePayload {

    private final InvoiceRepository invoiceRepository;

    @Override
    public Mono<String> generateCode() {
        return invoiceRepository.count().flatMap(count -> {
            if (count == 0) {
                return Mono.just("I1E1000000000");
            }
            return invoiceRepository.findByCodeDesc().next()
                    .map(last -> CODE.generateInvoiceCode(last.getInvoiceCode()))
                    .defaultIfEmpty("I1E1000000000");
        });
    }

    @Override
    public Mono<Boolean> verifyInvoiceCode(String nvoiceCode) {
        return invoiceRepository.findByInvoiceCode(nvoiceCode)
                .hasElement()
                .map(exists -> !exists);
    }

    @Override
    public Mono<Boolean> verifyInvoiceExists(String invoiceId) {
        return invoiceRepository.existsById(invoiceId);
    }
}
