package com.smu.league.settings.family.core.payload;

import com.smu.league.settings.family.cmd.api.command.FamilyCreatedCommand;
import com.smu.league.settings.family.cmd.api.command.FamilyUpdatedCommand;
import reactor.core.publisher.Mono;

public interface FamilyPayload {
    void regexpCode(String textCode);

    Mono<Boolean> createException(FamilyCreatedCommand command);

    Mono<Boolean> updateException(FamilyUpdatedCommand command);

    Mono<String> getCode();
}
