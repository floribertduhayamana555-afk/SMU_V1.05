package com.smu.league.invoice.core.payload;

import reactor.core.publisher.Mono;

public interface InvoicePayload {
    Mono<String> generateCode();

    Mono<Boolean> verifyInvoiceCode(String nvoiceCode);

    Mono<Boolean> verifyInvoiceExists(String invoiceId);
}