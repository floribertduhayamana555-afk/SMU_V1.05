package com.smu.league.settings.zone.query.api.handler;

import com.smu.league.settings.zone.query.api.response.ZoneResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ZoneQueryHandler {
    Flux<ZoneResponse> findAll();
    Mono<ZoneResponse> findById(String zoneId);
    Flux<ZoneResponse> findByCommuneId(String communeId);
}
