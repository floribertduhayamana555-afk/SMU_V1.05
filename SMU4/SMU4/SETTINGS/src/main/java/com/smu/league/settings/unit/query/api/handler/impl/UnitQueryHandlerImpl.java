package com.smu.league.settings.unit.query.api.handler.impl;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.settings.unit.core.model.Unit;
import com.smu.league.settings.unit.query.api.handler.UnitQueryHandler;
import com.smu.league.settings.unit.query.api.repository.UnitRepository;
import com.smu.league.settings.unit.query.api.response.UnitResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@AllArgsConstructor
public class UnitQueryHandlerImpl implements UnitQueryHandler {
    private final UnitRepository unitRepository;

    @Override
    public Flux<UnitResponse> findAll() {
        return unitRepository.findAllOrdered()
                .flatMap(unit -> Mono.just(getUnit(unit)));
    }

    @Override
    public Mono<UnitResponse> findById(String unitId) {
        return unitRepository.findByUnitId(unitId)
                .flatMap(unit -> Mono.just(getUnit(unit)));
    }

    @Override
    public Mono<UnitResponse> findByCode(GetByCodeQuery query) {
        return unitRepository.findByUnitCode(query.code())
                .flatMap(unit -> Mono.just(getUnit(unit)));
    }

    private UnitResponse getUnit(Unit unit) {
        return new UnitResponse(
                unit.getUnitId(),
                unit.getUnitCode(),
                unit.getUnitName()
        );
    }
}
