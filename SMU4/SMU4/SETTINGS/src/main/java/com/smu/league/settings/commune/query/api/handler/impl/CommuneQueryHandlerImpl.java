package com.smu.league.settings.commune.query.api.handler.impl;

import com.smu.league.settings.commune.core.model.Commune;
import com.smu.league.settings.commune.query.api.handler.CommuneQueryHandler;
import com.smu.league.settings.commune.query.api.repository.CommuneRepository;
import com.smu.league.settings.commune.query.api.response.CommuneResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@AllArgsConstructor
public class CommuneQueryHandlerImpl implements CommuneQueryHandler {
    private final CommuneRepository communeRepository;

    @Override
    public Flux<CommuneResponse> findAll() {
        return communeRepository.findAllOrdered()
                .flatMap(commune -> Mono.just(getCommune(commune)));
    }

    @Override
    public Mono<CommuneResponse> findById(String communeId) {
        return communeRepository.findByCommuneId(communeId)
                .flatMap(commune -> Mono.just(getCommune(commune)));
    }

    @Override
    public Flux<CommuneResponse> findByProvinceId(String provinceId) {
        return communeRepository.findByProvinceId(provinceId)
                .flatMap(commune -> Mono.just(getCommune(commune)));
    }

    private CommuneResponse getCommune(Commune commune) {
        return new CommuneResponse(
                commune.getCommuneId(),
                commune.getProvinceId(),
                commune.getCommuneName()
        );
    }
}
