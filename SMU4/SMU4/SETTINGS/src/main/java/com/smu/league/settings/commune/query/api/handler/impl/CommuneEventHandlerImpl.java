package com.smu.league.settings.commune.query.api.handler.impl;

import com.smu.league.settings.commune.cmd.api.command.CommuneUpdatedCommand;
import com.smu.league.settings.commune.core.model.Commune;
import com.smu.league.settings.commune.query.api.handler.CommuneEventHandler;
import com.smu.league.settings.commune.query.api.repository.CommuneRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class CommuneEventHandlerImpl implements CommuneEventHandler {
    private final CommuneRepository communeRepository;

    @Override
    public Mono<Commune> update(CommuneUpdatedCommand command) {
        return communeRepository.findByCommuneId(command.communeId())
                .flatMap(existingCommune -> {
                    existingCommune.setCommuneName(command.communeName());
                    return communeRepository.save(existingCommune);
                });
    }
}
