package com.smu.league.settings.commune.query.api.handler;

import com.smu.league.settings.commune.query.api.response.CommuneResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface CommuneQueryHandler {
    Flux<CommuneResponse> findAll();
    Mono<CommuneResponse> findById(String communeId);
    Flux<CommuneResponse> findByProvinceId(String provinceId);
}
