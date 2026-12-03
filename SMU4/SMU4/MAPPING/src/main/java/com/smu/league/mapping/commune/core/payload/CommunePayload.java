package com.smu.league.mapping.commune.core.payload;

import com.smu.league.mapping.commune.cmd.api.command.CommuneUpdatedCommand;
import reactor.core.publisher.Mono;

public interface CommunePayload {
    void regexpCode(String textId);

    Mono<Boolean> updateException(CommuneUpdatedCommand command);
}
