package com.smu.league.closure.query.api.repository;

import com.smu.league.closure.core.model.Closure;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface ClosureRepository extends R2dbcRepository<Closure, String> {

    Mono<Boolean> existsByUsername(@Param("username") String userFullname);

    Mono<Closure> findByUsername(@Param("username") String userFullname);

    Mono<Closure> findByClosureCode(@Param("code") String code);

    @Query("SELECT * FROM closures ORDER BY closure_code DESC")
    Flux<Closure> findByCodeDesc();

    Flux<Closure> findByPharmacyCode(@Param("pharmacyCode") String pharmacyCode);

    Flux<Closure> findByStatusAndUsernameAndIssuedAtBetween(String status, String username, String startDate, String endDate);
}
