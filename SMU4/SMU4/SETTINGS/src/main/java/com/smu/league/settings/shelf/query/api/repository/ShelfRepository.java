package com.smu.league.settings.shelf.query.api.repository;

import com.smu.league.settings.shelf.core.model.Shelf;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface ShelfRepository extends R2dbcRepository<Shelf, String> {

    Mono<Boolean> existsByShelfName(@Param("shelfName") String shelfName);

    Mono<Shelf> findByShelfName(@Param("shelfName") String shelfName);

    Mono<Shelf> findByShelfCode(@Param("code") String code);

    @Query("SELECT * FROM shelfs ORDER BY shelf_code DESC")
    Flux<Shelf> findByCodeDesc();
}
