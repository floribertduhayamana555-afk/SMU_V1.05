package com.smu.league.user.query.api.repository;

import com.smu.league.user.core.model.Logfailed;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface LogfailedRepository extends R2dbcRepository<Logfailed, String> {
    Flux<Logfailed> findByUsername(@Param("username") String username);
    Flux<Logfailed> findByIpAddress(@Param("ipAddress") String ipAddress);
    Flux<Logfailed> findByUsernameOrderByLogCreatedAtDesc(@Param("username") String username);
    Mono<Long> countByUsername(@Param("username") String username);
    Mono<Long> countByIpAddress(@Param("ipAddress") String ipAddress);
}
