package com.smu.league.settings.family.query.api.handler.impl;

import com.smu.league.feign.cmd.CreateOperationCommand;
import com.smu.league.feign.common.LOGCREATED;
import com.smu.league.feign.common.OPERATION_NAMES;
import com.smu.league.feign.core.payload.FeignPayload;
import com.smu.league.settings.family.cmd.api.command.FamilyCreatedCommand;
import com.smu.league.settings.family.cmd.api.command.FamilyUpdatedCommand;
import com.smu.league.settings.family.core.model.Family;
import com.smu.league.settings.family.core.payload.FamilyPayload;
import com.smu.league.settings.family.query.api.handler.FamilyEventHandler;
import com.smu.league.settings.family.query.api.repository.FamilyRepository;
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
public class FamilyEventHandlerImpl implements FamilyEventHandler {
    private final FamilyRepository familyRepository;
    private final FamilyPayload familyPayload;
    private final R2dbcEntityTemplate template;
    private final FeignPayload feignPayload;

    @Override
    public Mono<ResponseEntity<Void>> create(FamilyCreatedCommand command) {
        return familyPayload.getCode()
                .flatMap(code -> {
                    Family family = Family.builder()
                            .familyId(UUID.randomUUID().toString())
                            .familyCode(code)
                            .familyName(command.familyName())
                            .build();

                    return template.insert(family);
                })
                .doOnNext(saved -> log.info("Family created: {}", saved.getFamilyId()))
                .thenReturn(ResponseEntity.ok().build());
    }

    @Override
    public Mono<Family> update(FamilyUpdatedCommand command) {
        return familyRepository.findByFamilyCode(command.code())
                .flatMap(family -> {
                    String oldValue = family.getFamilyName();
                    family.setFamilyName(command.familyName());
                    return familyRepository.save(family)
                            .flatMap(savedFamily -> {
                                CreateOperationCommand operationCommand = new CreateOperationCommand(
                                        OPERATION_NAMES.UPDATE_FAMILY.getCode(),
                                        oldValue,
                                        savedFamily.getFamilyName(),
                                        LOGCREATED.DATE(),
                                        "",
                                        "",
                                        ""
                                );
                                return feignPayload.createOperation(operationCommand).thenReturn(savedFamily);
                            });
                });
    }
}
