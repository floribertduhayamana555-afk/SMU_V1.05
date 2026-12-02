package com.smu.league.settings.colline.query.api.handler;

import com.smu.league.settings.colline.cmd.api.command.CollineQuarterUpdatedCommand;
import com.smu.league.settings.colline.core.model.CollineQuarter;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Mono;

public interface CollineQuarterEventHandler {
    Mono<CollineQuarter> update(CollineQuarterUpdatedCommand command);
}
