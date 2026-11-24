package com.smu.league.settings.family.query.api.repository;

import com.smu.league.settings.family.core.model.Family;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface FamilyRepository extends R2dbcRepository<Family, String> {

    Mono<Boolean> existsByFamilyName(@Param("familyName") String familyName);

    Mono<Family> findByFamilyName(@Param("familyName") String familyName);

    Mono<Family> findByFamilyCode(@Param("code") String code);

    @Query("SELECT * FROM families ORDER BY family_code DESC")
    Flux<Family> findByCodeDesc();
}
