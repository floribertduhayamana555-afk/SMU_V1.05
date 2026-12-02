package com.smu.league.settings.commune.core.payload;

import com.smu.league.settings.commune.cmd.api.command.CommuneUpdatedCommand;
import reactor.core.publisher.Mono;

public interface CommunePayload {
    void regexpCode(String textId);

    Mono<Boolean> updateException(CommuneUpdatedCommand command);
}
