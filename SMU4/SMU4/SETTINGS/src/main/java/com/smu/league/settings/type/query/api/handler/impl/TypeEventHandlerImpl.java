package com.smu.league.settings.type.query.api.handler.impl;

import com.smu.league.feign.cmd.CreateOperationCommand;
import com.smu.league.feign.common.LOGCREATED;
import com.smu.league.feign.common.OPERATION_NAMES;
import com.smu.league.feign.core.payload.FeignPayload;
import com.smu.league.settings.type.cmd.api.command.TypeCreatedCommand;
import com.smu.league.settings.type.cmd.api.command.TypeUpdatedCommand;
import com.smu.league.settings.type.core.model.Type;
import com.smu.league.settings.type.core.payload.TypePayload;
import com.smu.league.settings.type.query.api.handler.TypeEventHandler;
import com.smu.league.settings.type.query.api.repository.TypeRepository;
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
public class TypeEventHandlerImpl implements TypeEventHandler {
    private final TypeRepository typeRepository;
    private final TypePayload typePayload;
    private final R2dbcEntityTemplate template;
    private final FeignPayload feignPayload;

    @Override
    public Mono<ResponseEntity<Void>> create(TypeCreatedCommand command) {
        return typePayload.getCode()
                .flatMap(code -> {
                    Type type = Type.builder()
                            .typeId(UUID.randomUUID().toString())
                            .typeCode(code)
                            .typeName(command.typeName())
                            .build();

                    return template.insert(type);
                })
                .doOnNext(saved -> log.info("Type created: {}", saved.getTypeId()))
                .thenReturn(ResponseEntity.ok().build());
    }

    @Override
    public Mono<Type> update(TypeUpdatedCommand command) {
        return typeRepository.findByTypeCode(command.code())
                .flatMap(type -> {
                    String oldValue = type.getTypeName();
                    type.setTypeName(command.typeName());
                    return typeRepository.save(type)
                            .flatMap(savedType -> {
                                CreateOperationCommand operationCommand = new CreateOperationCommand(
                                        OPERATION_NAMES.UPDATE_TYPE.getCode(),
                                        oldValue,
                                        savedType.getTypeName(),
                                        LOGCREATED.DATE(),
                                        "",
                                        "",
                                        ""
                                );
                                return feignPayload.createOperation(operationCommand).thenReturn(savedType);
                            });
                });
    }
}
