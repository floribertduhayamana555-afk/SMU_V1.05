package com.smu.league.obr.query.api.repository;

import com.smu.league.obr.core.model.Obr;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface ObrRepository extends R2dbcRepository<Obr, String> {

    Mono<Boolean> existsByCollectorFullname(@Param("collectorFullname") String collectorFullname);

    Mono<Obr> findByCollectorFullname(@Param("collectorFullname") String collectorFullname);

    Mono<Obr> findByObrCode(@Param("code") String code);

    @Query("SELECT * FROM Obr ORDER BY obr_code DESC")
    Flux<Obr> findByCodeDesc();
}
