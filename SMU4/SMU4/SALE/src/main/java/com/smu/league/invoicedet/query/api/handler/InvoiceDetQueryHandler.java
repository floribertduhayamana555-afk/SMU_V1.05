package com.smu.league.invoicedet.query.api.handler;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.feign.query.query.GetByStatusQuery;
import com.smu.league.invoicedet.query.api.response.InvoiceDetResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface InvoiceDetQueryHandler {
    Flux<InvoiceDetResponse> getAll();

    Mono<InvoiceDetResponse> getByCode(GetByCodeQuery query);

}
