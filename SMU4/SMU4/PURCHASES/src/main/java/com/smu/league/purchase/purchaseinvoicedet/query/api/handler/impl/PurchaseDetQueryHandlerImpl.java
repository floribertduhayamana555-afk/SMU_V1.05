package com.smu.league.purchase.purchaseinvoicedet.query.api.handler.impl;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.feign.query.query.GetByStatusQuery;
import com.smu.league.purchase.purchaseinvoicedet.core.model.PurchaseDet;
import com.smu.league.purchase.purchaseinvoicedet.query.api.handler.PurchaseDetQueryHandler;
import com.smu.league.purchase.purchaseinvoicedet.query.api.repository.PurchaseDetRepository;
import com.smu.league.purchase.purchaseinvoicedet.query.api.response.PurchaseDetResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class PurchaseDetQueryHandlerImpl implements PurchaseDetQueryHandler {

    private final PurchaseDetRepository repository;

    @Override
    public Flux<PurchaseDetResponse> getAll() {
        return repository.findAll().map(this::toResponse);
    }

    @Override
    public Mono<PurchaseDetResponse> getByCode(GetByCodeQuery query) {
        return repository.findByPurchaseDetCode(query.code()).map(this::toResponse);
    }

    @Override
    public Flux<PurchaseDetResponse> getByStatus(GetByStatusQuery query) {
        return repository.findByStatus(query.status()).map(this::toResponse);
    }

    private PurchaseDetResponse toResponse(PurchaseDet e) {
        return new PurchaseDetResponse(
                e.getPurchaseDetId(),
                e.getPurchaseDetCode(),
                e.getPurchaseCode(),
                e.getInvoiceNumber(),
                e.getInvoiceDate(),
                e.getLot(),
                e.getSupplierCode(),
                e.getSupplierName(),
                e.getDrugName(),
                e.getDrugCode(),
                e.getQty(),
                e.getExpiration(),
                e.getExpirationStatus(),
                e.getExpirationValidator(),
                e.getPa(),
                e.getFamilyCode(),
                e.getFamilyName(),
                e.getUnitCode(),
                e.getUnitName(),
                e.getTypeCode(),
                e.getTypeName(),
                e.getPackageCode(),
                e.getPackageName(),
                e.getDosage(),
                e.getIssuedBy(),
                e.getPharmaCode(),
                e.getPharmaName(),
                e.getStatus(),
                e.getLogCreatedAt(),
                e.getLogCreatedDate(),
                e.getLogCreatedMonth(),
                e.getLogCreatedYear()
        );
    }
}
