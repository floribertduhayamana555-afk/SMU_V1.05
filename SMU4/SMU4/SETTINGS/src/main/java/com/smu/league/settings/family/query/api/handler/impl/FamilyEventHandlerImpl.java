package com.smu.league.settings.family.query.api.handler.impl;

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
                    family.setFamilyName(command.familyName());
                    return familyRepository.save(family);
                });
    }
}
