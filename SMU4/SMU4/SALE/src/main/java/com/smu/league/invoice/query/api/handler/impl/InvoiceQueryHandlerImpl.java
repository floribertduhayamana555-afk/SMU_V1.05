package com.smu.league.invoice.query.api.handler.impl;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.invoice.core.model.Invoice;
import com.smu.league.invoice.query.api.handler.InvoiceQueryHandler;
import com.smu.league.invoice.query.api.repository.InvoiceRepository;
import com.smu.league.invoice.query.api.response.InvoiceResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class InvoiceQueryHandlerImpl implements InvoiceQueryHandler {

    private final InvoiceRepository repository;

    @Override
    public Flux<InvoiceResponse> getAll() {
        return repository.findAll().map(this::toResponse);
    }

    @Override
    public Mono<InvoiceResponse> getByCode(GetByCodeQuery query) {
        return repository.findByInvoiceCode(query.code()).map(this::toResponse);
    }

//    @Override
//    public Flux<InvoiceResponse> getByStatus(GetByStatusQuery query) {
//        return repository.findByStatus(query.status()).map(this::toResponse);
//    }
    private InvoiceResponse toResponse(Invoice e) {
        return new InvoiceResponse(
                e.getInvoiceId(),
                e.getInvoiceCode(),
                e.getPharmaCode(),
                e.getPharmaName(),
                e.getAmount(),
                e.getQty(),
                e.getUsername(),
                e.getStatus(),
                e.getRecordDate(),
                e.getLogCreatedAt(),
                e.getLogCreatedDate(),
                e.getLogCreatedMonth(),
                e.getLogCreatedYear()
        );
    }
}
