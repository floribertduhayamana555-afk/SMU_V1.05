package com.smu.league.mapping.zone.core.payload;

import com.smu.league.mapping.zone.cmd.api.command.ZoneUpdatedCommand;
import reactor.core.publisher.Mono;

public interface ZonePayload {
    void regexpCode(String textId);

    Mono<Boolean> updateException(ZoneUpdatedCommand command);
}
