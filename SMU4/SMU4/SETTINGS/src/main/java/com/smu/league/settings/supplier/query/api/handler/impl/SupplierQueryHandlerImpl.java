package com.smu.league.settings.supplier.query.api.handler.impl;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.settings.supplier.core.model.Supplier;
import com.smu.league.settings.supplier.query.api.handler.SupplierQueryHandler;
import com.smu.league.settings.supplier.query.api.repository.SupplierRepository;
import com.smu.league.settings.supplier.query.api.response.SupplierResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@AllArgsConstructor
public class SupplierQueryHandlerImpl implements SupplierQueryHandler {
    private final SupplierRepository supplierRepository;

    @Override
    public Flux<SupplierResponse> findAll() {
        return supplierRepository.findAll()
                .flatMap(supplier -> Mono.just(getSupplier(supplier)));
    }

    @Override
    public Mono<SupplierResponse> findByCode(GetByCodeQuery query) {
        return supplierRepository.findBySupplierCode(query.code())
                .flatMap(supplier -> Mono.just(getSupplier(supplier)));
    }

    private SupplierResponse getSupplier(Supplier supplier) {
        return new SupplierResponse(
                supplier.getSupplierId(),
                supplier.getSupplierCode(),
                supplier.getSupplierName(),
                supplier.getNickname(),
                supplier.getPhoneNo(),
                supplier.getNif(),
                supplier.getRc(),
                supplier.getAddress(),
                supplier.getRouteNo(),
                supplier.getHouseNo(),
                supplier.getStatus(),
                supplier.getLogCreatedAt(),
                supplier.getLogCreatedDate(),
                supplier.getLogCreatedMonth(),
                supplier.getLogCreatedYear()
        );
    }
}
