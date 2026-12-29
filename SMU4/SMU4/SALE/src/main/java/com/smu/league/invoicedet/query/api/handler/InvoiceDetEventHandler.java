package com.smu.league.invoicedet.query.api.handler;

import com.smu.league.invoice.cmd.api.command.CreateInvoiceCommand;
import com.smu.league.invoicedet.cmd.api.command.UpdateInvoiceDetCommand;
import com.smu.league.invoicedet.core.model.InvoiceDet;
import com.smu.league.invoicedet.query.api.dto.CreateInvoiceResponse;
import com.smu.league.invoicedet.query.api.dto.LookupInvoiceDetResponse;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

public interface InvoiceDetEventHandler {
    Mono<CreateInvoiceResponse> create(CreateInvoiceCommand command);

    Mono<InvoiceDet> update(UpdateInvoiceDetCommand command);

    Mono<Void> delete();
}