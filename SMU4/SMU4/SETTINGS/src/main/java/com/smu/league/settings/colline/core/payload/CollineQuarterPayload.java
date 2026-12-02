package com.smu.league.settings.colline.core.payload;

import com.smu.league.settings.colline.cmd.api.command.CollineQuarterUpdatedCommand;
import reactor.core.publisher.Mono;

public interface CollineQuarterPayload {
    void regexpCode(String textId);

    Mono<Boolean> updateException(CollineQuarterUpdatedCommand command);
}
