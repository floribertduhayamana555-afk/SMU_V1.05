package com.smu.league.invoice.query.api.handler;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.invoice.query.api.response.InvoiceAnalyseResponse;
import com.smu.league.invoice.query.api.response.InvoiceResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface InvoiceQueryHandler {
    Flux<InvoiceResponse> getAll();

    Mono<InvoiceResponse> getByCode(GetByCodeQuery query);

    Mono<InvoiceAnalyseResponse> analyse(String status, String username, String pharmacyCode,
                                          String start, String end);
}