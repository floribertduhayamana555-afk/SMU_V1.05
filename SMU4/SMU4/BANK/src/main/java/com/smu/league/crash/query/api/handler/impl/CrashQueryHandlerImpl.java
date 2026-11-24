package com.smu.league.crash.query.api.handler.impl;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.crash.core.model.Crash;
import com.smu.league.crash.query.api.handler.CrashQueryHandler;
import com.smu.league.crash.query.api.repository.CrashRepository;
import com.smu.league.crash.query.api.response.CrashResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@AllArgsConstructor
public class CrashQueryHandlerImpl implements CrashQueryHandler {
    private final CrashRepository crashRepository;

    @Override
    public Flux<CrashResponse> findAll() {
        return crashRepository.findAll()
                .flatMap(crash -> Mono.just(getCrash(crash)));
    }

    @Override
    public Mono<CrashResponse> findByCode(GetByCodeQuery query) {
        return crashRepository.findByCrashCode(query.code())
                .flatMap(crash -> Mono.just(getCrash(crash)));
    }

    private CrashResponse getCrash(Crash crash) {
        return new CrashResponse(
                crash.getCrashId(),
                crash.getCrashCode(),
                crash.getAmount(),
                crash.getUsername(),
                crash.getPharmacyCode(),
                crash.getPharmacyName(),
                crash.getMotif(),
                crash.getStatus(),
                crash.getLogCreatedAt(),
                crash.getLogCreatedDate(),
                crash.getLogCreatedMonth(),
                crash.getLogCreatedYear()
        );
    }
}
