package com.smu.league.obr.query.api.handler.impl;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.obr.core.model.Obr;
import com.smu.league.obr.query.api.handler.ObrQueryHandler;
import com.smu.league.obr.query.api.repository.ObrRepository;
import com.smu.league.obr.query.api.response.ObrResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@AllArgsConstructor
public class ObrQueryHandlerImpl implements ObrQueryHandler {
    private final ObrRepository obrRepository;

    @Override
    public Flux<ObrResponse> findAll() {
        return obrRepository.findAll()
                .flatMap(obr -> Mono.just(getObr(obr)));
    }

    @Override
    public Mono<ObrResponse> findByCode(GetByCodeQuery query) {
        return obrRepository.findByObrCode(query.code())
                .flatMap(obr -> Mono.just(getObr(obr)));
    }

    private ObrResponse getObr(Obr obr) {
        return new ObrResponse(
                obr.getObrId(),
                obr.getObrCode(),
                obr.getCollectorFullname(),
                obr.getAmount(),
                obr.getAccountObr(),
                obr.getPeriod(),
                obr.getNif(),
                obr.getOwner(),
                obr.getStatus(),
                obr.getUserFullname(),
                obr.getLogCreatedAt(),
                obr.getLogCreatedDate(),
                obr.getLogCreatedMonth(),
                obr.getLogCreatedYear()
        );
    }
}
