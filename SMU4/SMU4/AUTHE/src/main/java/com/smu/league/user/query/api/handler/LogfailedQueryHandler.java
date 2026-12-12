package com.smu.league.user.query.api.handler;

import com.smu.league.user.query.api.response.LogfailedResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface LogfailedQueryHandler {

    Flux<LogfailedResponse> getAllLogfailed();

    Flux<LogfailedResponse> getLogfailedByUsername(String username);

    Flux<LogfailedResponse> getLogfailedByIpAddress(String ipAddress);

    Mono<LogfailedResponse> getLogfailedById(String id);

    Mono<Long> countByUsername(String username);

    Mono<Long> countByIpAddress(String ipAddress);
}
