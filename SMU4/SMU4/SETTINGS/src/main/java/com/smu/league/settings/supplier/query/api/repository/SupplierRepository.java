package com.smu.league.settings.supplier.query.api.repository;

import com.smu.league.settings.supplier.core.model.Supplier;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface SupplierRepository extends R2dbcRepository<Supplier, String> {

    Mono<Boolean> existsBySupplierName(@Param("supplierName") String supplierName);

    Mono<Supplier> findBySupplierName(@Param("supplierName") String supplierName);

    Mono<Supplier> findBySupplierCode(@Param("code") String code);

    @Query("SELECT * FROM suppliers ORDER BY supplier_code DESC")
    Flux<Supplier> findByCodeDesc();
}
