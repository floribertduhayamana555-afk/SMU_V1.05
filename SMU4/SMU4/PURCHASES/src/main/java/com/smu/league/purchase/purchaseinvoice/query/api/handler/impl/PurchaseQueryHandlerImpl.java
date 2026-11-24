package com.smu.league.purchase.purchaseinvoice.query.api.handler.impl;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.purchase.purchaseinvoice.core.model.Purchase;
import com.smu.league.purchase.purchaseinvoice.query.api.handler.PurchaseQueryHandler;
import com.smu.league.purchase.purchaseinvoice.query.api.repository.PurchaseRepository;
import com.smu.league.purchase.purchaseinvoice.query.api.response.PurchaseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class PurchaseQueryHandlerImpl implements PurchaseQueryHandler {

    private final PurchaseRepository purchaseRepository;

    @Override
    public Flux<PurchaseResponse> getAll() {
        return purchaseRepository.findAll().map(this::toResponse);
    }

    @Override
    public Mono<PurchaseResponse> getByCode(GetByCodeQuery query) {
        return purchaseRepository.findByPurchaseCode(query.code()).map(this::toResponse);
    }

    @Override
    public Flux<PurchaseResponse> getByStatus(com.smu.league.feign.query.query.GetByStatusQuery query) {
        return purchaseRepository.findByStatus(query.status()).map(this::toResponse);
    }

    @Override
    public PurchaseResponse toResponse(Purchase e) {
        return new PurchaseResponse(
                e.getPurchaseId(),
                e.getPurchaseCode(),
                e.getInvoiceDate(),
                e.getPrice(),
                e.getSupplierCode(),
                e.getSupplierName(),
                e.getUsername(),
                e.getStatus(),
                e.getLogCreatedAt(),
                e.getLogCreatedDate(),
                e.getLogCreatedMonth(),
                e.getLogCreatedYear()
        );
    }
}
