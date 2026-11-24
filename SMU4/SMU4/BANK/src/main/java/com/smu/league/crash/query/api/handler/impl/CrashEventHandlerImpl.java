package com.smu.league.crash.query.api.handler.impl;

import com.smu.league.closure.core.model.Closure;
import com.smu.league.closure.core.payload.ClosurePayload;
import com.smu.league.crash.cmd.api.command.CrashClosedCommand;
import com.smu.league.feign.cmd.CrashCreatedCommand;
import com.smu.league.feign.common.LogCreated;
import com.smu.league.feign.common.Status;
import com.smu.league.crash.cmd.api.command.CrashUpdatedCommand;
import com.smu.league.crash.core.model.Crash;
import com.smu.league.crash.core.payload.CrashPayload;
import com.smu.league.crash.query.api.handler.CrashEventHandler;
import com.smu.league.crash.query.api.repository.CrashRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Date;
import java.util.UUID;


@Component
@RequiredArgsConstructor
@Slf4j
public class CrashEventHandlerImpl implements CrashEventHandler {
    private final CrashRepository crashRepository;
    private final CrashPayload crashPayload;
    private final R2dbcEntityTemplate template;
    private final ClosurePayload closurePayload;

    @Override
    public Mono<ResponseEntity<Void>> create(CrashCreatedCommand command) {
        return crashPayload.getCode()
                .flatMap(code -> {
                    Crash crash = Crash.builder()
                            .crashId(UUID.randomUUID().toString())
                            .crashCode(code)
                            .motif(command.motif())
                            .amount(command.amount())
                            .pharmacyCode(command.pharmacyCode())
                            .pharmacyName(command.pharmacyName())
                            .username(command.username())
                            .status(Status.INVALID.getCode())
                            .logCreatedAt(LogCreated.AT())
                            .logCreatedDate(LogCreated.DATE())
                            .logCreatedMonth(LogCreated.MONTH())
                            .logCreatedYear(LogCreated.YEAR())
                            .build();

                    return template.insert(crash);
                })
                .doOnNext(saved -> log.info("Crash created: {}", saved.getCrashId()))
                .thenReturn(ResponseEntity.ok().build());
    }

    @Override
    public Mono<Crash> update(CrashUpdatedCommand command) {
        return crashRepository.findByCrashCode(command.code())
                .flatMap(crash -> {
                    crash.setMotif(command.motif());
                    crash.setAmount(command.amount());
                    crash.setPharmacyCode(command.pharmacyCode());
                    crash.setPharmacyName(command.pharmacyName());
                    crash.setUsername(command.username());
                    return crashRepository.save(crash);
                });
    }
    @Override
    public Mono<Crash> close(CrashClosedCommand command) {
        try {
            Date inputDate = java.sql.Date.valueOf(command.dates());
            Date now = new Date();
            if (inputDate.after(now)) {return Mono.error(new IllegalArgumentException("La date ne peut pas être dans le futur"));}
            return crashRepository.findAllByLogCreatedDateAndUsernameAndPharmacyCodeAndStatus(
                            command.dates(), command.username(), command.pharmacyCode(), Status.INVALID.getCode())
                    .collectList()
                    .flatMap(crashes -> {
                        if (crashes.isEmpty()) {return Mono.empty();}
                        double totalAmount = crashes.stream().mapToDouble(Crash::getAmount).sum();
                        return Flux.fromIterable(crashes)
                                .flatMap(crash -> {
                                    crash.setPharmacyName(command.pharmacyName());
                                    crash.setPharmacyCode(command.pharmacyCode());
                                    crash.setUsername(command.username());
                                    crash.setStatus(Status.VALID.getCode());
                                    return crashRepository.save(crash);
                                })
                                .collectList()
                                .flatMap(savedCrashes -> closurePayload.getCode().flatMap(code -> {
                                    double physicalAmount = command.physicalAmount();
                                    double perte = totalAmount < physicalAmount ? (physicalAmount - totalAmount) : 0;
                                    double excess = totalAmount > physicalAmount ? (totalAmount - physicalAmount) : 0;

                                    Closure closure = Closure.builder()
                                            .closureId(UUID.randomUUID().toString())
                                            .closureCode(code)
                                            .issuedAt(command.dates()) // Si issuedAt attend une String, ça marche. Sinon, met inputDate.
                                            .username(command.username())
                                            .physicalAmount(physicalAmount)
                                            .perte(perte)
                                            .amount(totalAmount)
                                            .excess(excess)
                                            .pharmacyCode(command.pharmacyCode())
                                            .pharmacyName(command.pharmacyName())
                                            .status(Status.VALID.getCode())
                                            .logCreatedAt(LogCreated.AT())
                                            .logCreatedDate(LogCreated.DATE())
                                            .logCreatedMonth(LogCreated.MONTH())
                                            .logCreatedYear(LogCreated.YEAR())
                                            .build();
                                    return template.insert(closure).thenReturn(savedCrashes.get(0));
                                }));
                    });
        } catch (IllegalArgumentException e) {
            return Mono.error(new IllegalArgumentException("Format de date invalide. Utilisez yyyy-MM-dd."));
        }
    }

}
