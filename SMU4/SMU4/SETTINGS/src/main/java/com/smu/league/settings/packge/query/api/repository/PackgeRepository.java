package com.smu.league.settings.packge.query.api.repository;

import com.smu.league.settings.packge.core.model.Packge;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface PackgeRepository extends R2dbcRepository<Packge, String> {

    Mono<Boolean> existsByPackageName(@Param("packageName") String packageName);

    Mono<Packge> findByPackageName(@Param("packageName") String packageName);

    Mono<Packge> findByPackageCode(@Param("code") String code);

    @Query("SELECT * FROM packges ORDER BY package_code DESC")
    Flux<Packge> findByCodeDesc();
}
