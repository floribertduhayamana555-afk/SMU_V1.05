package com.smu.league.settings.pharmacy.query.api.repository;

import com.smu.league.settings.pharmacy.core.model.Pharmacy;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface PharmacyRepository extends R2dbcRepository<Pharmacy, String> {

    Mono<Boolean> existsByPharmacyName(@Param("pharmacyName") String pharmacyName);

    Mono<Pharmacy> findByPharmacyName(@Param("pharmacyName") String pharmacyName);

    Mono<Pharmacy> findByPharmacyCode(@Param("code") String code);

    @Query("SELECT * FROM pharmacies ORDER BY pharmacy_code DESC")
    Flux<Pharmacy> findByCodeDesc();
}
