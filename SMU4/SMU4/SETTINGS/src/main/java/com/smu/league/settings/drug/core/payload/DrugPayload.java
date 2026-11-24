package com.smu.league.settings.drug.core.payload;

import com.smu.league.settings.drug.cmd.api.command.DrugCreatedCommand;
import com.smu.league.settings.drug.cmd.api.command.DrugUpdatedCommand;
import reactor.core.publisher.Mono;

public interface DrugPayload {
    void regexpCode(String textCode);

    Mono<Boolean> createException(DrugCreatedCommand command);

    Mono<Boolean> updateException(DrugUpdatedCommand command);

    Mono<String> getCode();
}
