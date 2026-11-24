package com.smu.league.controls.control.query.api.repository;

import com.smu.league.controls.control.core.model.Control;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface ControlRepository extends R2dbcRepository<Control, String> {

    Mono<Boolean> existsByControlName(@Param("controlName") String controlName);

    Mono<Control> findByControlName(@Param("controlName") String controlName);

    Mono<Control> findByControlCode(@Param("code") String code);

    @Query("SELECT * FROM Control ORDER BY control_code DESC")
    Flux<Control> findByCodeDesc();
}
