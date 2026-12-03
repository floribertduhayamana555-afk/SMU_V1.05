package com.smu.league.mapping.colline.query.api.handler;

import com.smu.league.mapping.colline.cmd.api.command.CollineQuarterUpdatedCommand;
import com.smu.league.mapping.colline.core.model.CollineQuarter;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Mono;

public interface CollineQuarterEventHandler {
    Mono<CollineQuarter> update(CollineQuarterUpdatedCommand command);
}
