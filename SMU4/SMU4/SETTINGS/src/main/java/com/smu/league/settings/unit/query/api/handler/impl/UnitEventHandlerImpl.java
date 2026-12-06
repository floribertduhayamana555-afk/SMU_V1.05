package com.smu.league.settings.unit.query.api.handler.impl;

import com.smu.league.feign.cmd.CreateOperationCommand;
import com.smu.league.feign.common.LOGCREATED;
import com.smu.league.feign.common.OPERATION_NAMES;
import com.smu.league.feign.core.payload.FeignPayload;
import com.smu.league.settings.unit.cmd.api.command.UnitCreatedCommand;
import com.smu.league.settings.unit.cmd.api.command.UnitUpdatedCommand;
import com.smu.league.settings.unit.core.model.Unit;
import com.smu.league.settings.unit.core.payload.UnitPayload;
import com.smu.league.settings.unit.query.api.handler.UnitEventHandler;
import com.smu.league.settings.unit.query.api.repository.UnitRepository;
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
public class UnitEventHandlerImpl implements UnitEventHandler {
    private final UnitRepository unitRepository;
    private final UnitPayload unitPayload;
    private final R2dbcEntityTemplate template;
    private final FeignPayload feignPayload;

    @Override
    public Mono<ResponseEntity<Void>> create(UnitCreatedCommand command) {
        return unitPayload.getCode()
                .flatMap(code -> {
                    Unit unit = Unit.builder()
                            .unitId(UUID.randomUUID().toString())
                            .unitCode(code)
                            .unitName(command.unitName())
                            .build();

                    return template.insert(unit);
                })
                .doOnNext(saved -> log.info("Unit created: {}", saved.getUnitId()))
                .thenReturn(ResponseEntity.ok().build());
    }

    @Override
    public Mono<Unit> update(UnitUpdatedCommand command) {
        return unitRepository.findByUnitId(command.unitId())
                .flatMap(unit -> {
                    String oldValue = unit.getUnitName();
                    unit.setUnitName(command.unitName());
                    return unitRepository.save(unit)
                            .flatMap(savedUnit -> {
                                CreateOperationCommand operationCommand = new CreateOperationCommand(
                                        OPERATION_NAMES.UPDATE_UNIT.getCode(),
                                        oldValue,
                                        savedUnit.getUnitName(),
                                        LOGCREATED.DATE(),
                                        "",
                                        "",
                                        ""
                                );
                                return feignPayload.createOperation(operationCommand).thenReturn(savedUnit);
                            });
                });
    }
}
