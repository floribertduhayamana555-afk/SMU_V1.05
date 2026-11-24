package com.smu.league.settings.unit.query.api.handler;

import com.smu.league.settings.unit.cmd.api.command.UnitCreatedCommand;
import com.smu.league.settings.unit.cmd.api.command.UnitUpdatedCommand;
import com.smu.league.settings.unit.core.model.Unit;
import reactor.core.publisher.Mono;

public interface UnitEventHandler {
    Mono<?> create(UnitCreatedCommand command);

    Mono<Unit> update(UnitUpdatedCommand command);
}
