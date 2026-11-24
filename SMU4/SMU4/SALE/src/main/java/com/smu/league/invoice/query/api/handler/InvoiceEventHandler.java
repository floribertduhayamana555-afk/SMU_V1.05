package com.smu.league.invoice.query.api.handler;

import com.smu.league.feign.cmd.UpdateStatusCommand;
import com.smu.league.invoice.core.model.Invoice;
import reactor.core.publisher.Mono;

public interface InvoiceEventHandler {
    Mono<Invoice> disable(UpdateStatusCommand command);

    Mono<Invoice> enable(UpdateStatusCommand command);
}