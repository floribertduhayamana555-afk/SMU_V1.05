package com.smu.league.invoicedet.query.api.handler.impl;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.invoicedet.core.model.InvoiceDet;
import com.smu.league.invoicedet.query.api.handler.InvoiceDetQueryHandler;
import com.smu.league.invoicedet.query.api.repository.InvoiceDetRepository;
import com.smu.league.invoicedet.query.api.response.InvoiceDetResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class InvoiceDetQueryHandlerImpl implements InvoiceDetQueryHandler {

    private final InvoiceDetRepository repository;

    @Override
    public Flux<InvoiceDetResponse> getAll() {
        return repository.findAll().map(this::toResponse);
    }

    @Override
    public Mono<InvoiceDetResponse> getByCode(GetByCodeQuery query) {
        return repository.findByInvoiceDetCode(query.code()).map(this::toResponse);
    }

//    @Override
//    public Flux<InvoiceDetResponse> getByStatus(GetByStatusQuery query) {
//        return repository.findByStatus(query.status()).map(this::toResponse);
//    }

    private InvoiceDetResponse toResponse(InvoiceDet e) {
        return new InvoiceDetResponse(
                e.getInvoiceDetId(),
                e.getInvoiceDetCode(),
                e.getInvoiceCode(),
                e.getPharmaCode(),
                e.getPharmaName(),
                e.getDrugCode(),
                e.getDrugName(),
                e.getQty(),
                e.getPrice(),
                e.getAmount(),
                e.getUsername(),
                e.getRecordDate(),
                e.getCustomerFullname(),
                e.getCustomerPhone(),
                e.getStatus(),
                e.getLogCreatedAt(),
                e.getLogCreatedDate(),
                e.getLogCreatedMonth(),
                e.getLogCreatedYear()
        );
    }
}
