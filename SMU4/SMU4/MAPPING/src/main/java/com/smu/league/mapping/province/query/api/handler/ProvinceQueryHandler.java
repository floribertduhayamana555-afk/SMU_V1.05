package com.smu.league.mapping.province.query.api.handler;

import com.smu.league.mapping.province.query.api.response.ProvinceResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProvinceQueryHandler {
    Flux<ProvinceResponse> findAll();
    Mono<ProvinceResponse> findById(String provinceId);
}
