package com.smu.league.settings.colline.query.api.handler;

import com.smu.league.settings.colline.query.api.response.CollineQuarterResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface CollineQuarterQueryHandler {
    Flux<CollineQuarterResponse> findAll();
    Mono<CollineQuarterResponse> findById(String collineQuarterId);
    Flux<CollineQuarterResponse> findByZoneId(String zoneId);
}
