package com.smu.league.settings.drug.query.api.handler;

import com.smu.league.feign.cmd.UpdateStatusCommand;
import com.smu.league.settings.drug.cmd.api.command.DrugCreatedCommand;
import com.smu.league.settings.drug.cmd.api.command.DrugUpdatedCommand;
import com.smu.league.settings.drug.core.model.Drug;
import reactor.core.publisher.Mono;

public interface DrugEventHandler {
    Mono<?> create(DrugCreatedCommand command);

    Mono<Drug> update(DrugUpdatedCommand command);

    Mono<Drug> enable(UpdateStatusCommand command);

    Mono<Drug> disable(UpdateStatusCommand command);
}
