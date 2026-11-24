package com.smu.league.settings.type.query.api.repository;

import com.smu.league.settings.type.core.model.Type;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface TypeRepository extends R2dbcRepository<Type, String> {

    Mono<Boolean> existsByTypeName(@Param("typeName") String typeName);

    Mono<Type> findByTypeName(@Param("typeName") String typeName);

    Mono<Type> findByTypeCode(@Param("code") String code);

    @Query("SELECT * FROM types ORDER BY type_code DESC")
    Flux<Type> findByCodeDesc();
}
