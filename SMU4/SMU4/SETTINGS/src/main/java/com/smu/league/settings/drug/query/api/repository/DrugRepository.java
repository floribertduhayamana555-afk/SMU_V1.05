package com.smu.league.settings.drug.query.api.repository;

import com.smu.league.settings.drug.core.model.Drug;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface DrugRepository extends R2dbcRepository<Drug, String> {

    Mono<Boolean> existsByDrugName(@Param("drugName") String drugName);

    Mono<Drug> findByDrugName(@Param("drugName") String drugName);

    Mono<Drug> findByDrugCode(@Param("code") String code);

    @Query("SELECT * FROM drugs ORDER BY drug_code DESC")
    Flux<Drug> findByCodeDesc();
}
