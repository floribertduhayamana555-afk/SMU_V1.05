package com.smu.league.settings.unit.core.payload;

import com.smu.league.settings.unit.cmd.api.command.UnitCreatedCommand;
import com.smu.league.settings.unit.cmd.api.command.UnitUpdatedCommand;
import reactor.core.publisher.Mono;

public interface UnitPayload {
    void regexpCode(String textCode);

    Mono<Boolean> createException(UnitCreatedCommand command);

    Mono<Boolean> updateException(UnitUpdatedCommand command);

    Mono<String> getCode();
}
