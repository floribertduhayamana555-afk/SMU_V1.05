package com.smu.league.invoicedet.core.payload;

import com.smu.league.feign.common.Code;
import reactor.core.publisher.Mono;

public interface InvoiceDetPayload {
    Mono<Boolean> verifyInvoiceDetCode(String invoiceDetCode);

    Mono<Boolean> verifyInvoiceDetExists(String invoiceDetId);

    Mono<String> generateCode();
}