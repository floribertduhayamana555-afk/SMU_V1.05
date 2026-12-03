package com.smu.league.mapping.colline.core.payload;

import com.smu.league.mapping.colline.cmd.api.command.CollineQuarterUpdatedCommand;
import reactor.core.publisher.Mono;

public interface CollineQuarterPayload {
    void regexpCode(String textId);

    Mono<Boolean> updateException(CollineQuarterUpdatedCommand command);
}
