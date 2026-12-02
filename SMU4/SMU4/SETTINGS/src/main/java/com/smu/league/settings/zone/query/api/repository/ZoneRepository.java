package com.smu.league.settings.zone.query.api.repository;

import com.smu.league.settings.zone.core.model.Zone;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface ZoneRepository extends R2dbcRepository<Zone, String> {

    Mono<Zone> findByZoneId(@Param("zoneId") String zoneId);

    Flux<Zone> findByCommuneId(@Param("communeId") String communeId);

    Mono<Boolean> existsByZoneName(@Param("zoneName") String zoneName);

    Mono<Zone> findByZoneName(@Param("zoneName") String zoneName);

    @Query("SELECT * FROM zones ORDER BY zone_name ASC")
    Flux<Zone> findAllOrdered();
}
