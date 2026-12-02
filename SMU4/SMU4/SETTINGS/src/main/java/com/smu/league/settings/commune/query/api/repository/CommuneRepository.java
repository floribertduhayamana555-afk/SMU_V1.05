package com.smu.league.settings.commune.query.api.repository;

import com.smu.league.settings.commune.core.model.Commune;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface CommuneRepository extends R2dbcRepository<Commune, String> {

    Mono<Commune> findByCommuneId(@Param("communeId") String communeId);

    Flux<Commune> findByProvinceId(@Param("provinceId") String provinceId);

    Mono<Boolean> existsByCommuneName(@Param("communeName") String communeName);

    Mono<Commune> findByCommuneName(@Param("communeName") String communeName);

    @Query("SELECT * FROM communes ORDER BY commune_name ASC")
    Flux<Commune> findAllOrdered();
}
