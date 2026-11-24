package com.smu.league.obr.query.api.handler.impl;

import com.smu.league.feign.common.LogCreated;
import com.smu.league.feign.common.Status;
import com.smu.league.obr.cmd.api.command.ObrCreatedCommand;
import com.smu.league.obr.cmd.api.command.ObrUpdatedCommand;
import com.smu.league.obr.core.model.Obr;
import com.smu.league.obr.core.payload.ObrPayload;
import com.smu.league.obr.query.api.handler.ObrEventHandler;
import com.smu.league.obr.query.api.repository.ObrRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class ObrEventHandlerImpl implements ObrEventHandler {
    private final ObrRepository obrRepository;
    private final ObrPayload obrPayload;
    private final R2dbcEntityTemplate template;

    @Override
    public Mono<ResponseEntity<Void>> create(ObrCreatedCommand command) {
        return obrPayload.getCode()
                .flatMap(code -> {
                    Obr obr = Obr.builder()
                            .obrId(UUID.randomUUID().toString())
                            .obrCode(code)
                            .collectorFullname(command.collectorFullname())
                            .amount(command.amount())
                            .accountObr(command.accountObr())
                            .period(command.period())
                            .nif(command.nif())
                            .owner(command.owner())
                            .userFullname(command.userFullname())
                            .status(Status.ENABLE.getCode())
                            .logCreatedAt(LogCreated.AT())
                            .logCreatedDate(LogCreated.DATE())
                            .logCreatedMonth(LogCreated.MONTH())
                            .logCreatedYear(LogCreated.YEAR())
                            .build();

                    return template.insert(obr);
                })
                .doOnNext(saved -> log.info("Obr created: {}", saved.getObrId()))
                .thenReturn(ResponseEntity.ok().build());
    }

    @Override
    public Mono<Obr> update(ObrUpdatedCommand command) {
        return obrRepository.findByObrCode(command.code())
                .flatMap(obr -> {
                    obr.setCollectorFullname(command.collectorFullname());
                    obr.setAmount(command.amount());
                    obr.setAccountObr(command.accountObr());
                    obr.setPeriod(command.period());
                    obr.setNif(command.nif());
                    obr.setOwner(command.owner());
                    obr.setUserFullname(command.userFullname());
                    return obrRepository.save(obr);
                });
    }
}
