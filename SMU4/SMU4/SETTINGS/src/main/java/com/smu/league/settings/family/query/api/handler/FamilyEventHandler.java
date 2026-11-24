package com.smu.league.settings.family.query.api.handler;

import com.smu.league.settings.family.cmd.api.command.FamilyCreatedCommand;
import com.smu.league.settings.family.cmd.api.command.FamilyUpdatedCommand;
import com.smu.league.settings.family.core.model.Family;
import reactor.core.publisher.Mono;

public interface FamilyEventHandler {
    Mono<?> create(FamilyCreatedCommand command);

    Mono<Family> update(FamilyUpdatedCommand command);
}
