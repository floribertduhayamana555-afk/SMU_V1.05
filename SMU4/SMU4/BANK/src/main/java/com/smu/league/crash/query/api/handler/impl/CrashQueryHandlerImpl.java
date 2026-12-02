package com.smu.league.crash.query.api.handler.impl;

import com.smu.league.feign.common.STATUS;
import com.smu.league.feign.query.query.CrashSumQuery;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.crash.core.model.Crash;
import com.smu.league.crash.query.api.response.CrashSumByStatusResponse;
import com.smu.league.crash.query.api.handler.CrashQueryHandler;
import com.smu.league.crash.query.api.repository.CrashRepository;
import com.smu.league.crash.query.api.response.CrashResponse;
import com.smu.league.feign.query.query.GetByDateAndUserAndPharmacyAndStatusQuery;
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
    public Flux<CrashResponse> findByClose(GetByDateAndUserAndPharmacyAndStatusQuery query) {
        return crashRepository.findAllByLogCreatedDateAndUsernameAndPharmacyCodeAndStatus(query.dates(), query.username(), query.pharmacy(), STATUS.INVALID.getCode())
                .flatMap(crash -> Mono.just(getCrash(crash)));
    }

    @Override
    public Mono<CrashResponse> findByCode(GetByCodeQuery query) {
        return crashRepository.findByCrashCode(query.code())
                .flatMap(crash -> Mono.just(getCrash(crash)));
    }

    @Override
    public Mono<CrashSumByStatusResponse> getSumByStatus(CrashSumQuery query) {
        return crashRepository.findByPharmacyCodeAndStatus(query.pharmacyCode(), query.status())
                .collectList()
                .map(crashes -> {
                    double totalAmount = crashes.stream().mapToDouble(Crash::getAmount).sum();
                    String pharmacyName = crashes.isEmpty() ? null : crashes.get(0).getPharmacyName();
                    return new CrashSumByStatusResponse(
                            totalAmount,
                            query.pharmacyCode(),
                            pharmacyName,
                            query.status()
                    );
                });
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
