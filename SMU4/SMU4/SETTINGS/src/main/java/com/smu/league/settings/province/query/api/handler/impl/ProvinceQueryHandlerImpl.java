package com.smu.league.settings.province.query.api.handler.impl;

import com.smu.league.settings.province.core.model.Province;
import com.smu.league.settings.province.query.api.handler.ProvinceQueryHandler;
import com.smu.league.settings.province.query.api.repository.ProvinceRepository;
import com.smu.league.settings.province.query.api.response.ProvinceResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@AllArgsConstructor
public class ProvinceQueryHandlerImpl implements ProvinceQueryHandler {
    private final ProvinceRepository provinceRepository;

    @Override
    public Flux<ProvinceResponse> findAll() {
        return provinceRepository.findAllOrdered()
                .flatMap(province -> Mono.just(getProvince(province)));
    }

    @Override
    public Mono<ProvinceResponse> findById(String provinceId) {
        return provinceRepository.findByProvinceId(provinceId)
                .flatMap(province -> Mono.just(getProvince(province)));
    }

    private ProvinceResponse getProvince(Province province) {
        return new ProvinceResponse(
                province.getProvinceId(),
                province.getProvinceName()
        );
    }
}
