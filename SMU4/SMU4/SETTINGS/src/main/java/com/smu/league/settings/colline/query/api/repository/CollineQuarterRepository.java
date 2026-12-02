package com.smu.league.settings.colline.query.api.repository;

import com.smu.league.settings.colline.core.model.CollineQuarter;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface CollineQuarterRepository extends R2dbcRepository<CollineQuarter, String> {

    Mono<CollineQuarter> findByCollineQuarterId(@Param("collineQuarterId") String collineQuarterId);

    Flux<CollineQuarter> findByZoneId(@Param("zoneId") String zoneId);

    Mono<Boolean> existsByCollineQuarterName(@Param("collineQuarterName") String collineQuarterName);

    Mono<CollineQuarter> findByCollineQuarterName(@Param("collineQuarterName") String collineQuarterName);

    @Query("SELECT * FROM collines_quarters ORDER BY colline_quarter_name ASC")
    Flux<CollineQuarter> findAllOrdered();
}
