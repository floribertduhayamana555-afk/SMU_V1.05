package com.smu.league.settings.unit.query.api.repository;

import com.smu.league.settings.unit.core.model.Unit;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface UnitRepository extends R2dbcRepository<Unit, String> {

    Mono<Boolean> existsByUnitName(@Param("unitName") String unitName);

    Mono<Unit> findByUnitName(@Param("unitName") String unitName);

    Mono<Unit> findByUnitId(@Param("unitId") String unitId);

    Mono<Unit> findByUnitCode(@Param("code") String code);

    @Query("SELECT * FROM units ORDER BY unit_code DESC")
    Flux<Unit> findByCodeDesc();

    @Query("SELECT * FROM units ORDER BY unit_code")
    Flux<Unit> findAllOrdered();
}
