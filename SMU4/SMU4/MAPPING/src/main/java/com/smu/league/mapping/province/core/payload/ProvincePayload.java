package com.smu.league.mapping.province.core.payload;

import com.smu.league.mapping.province.cmd.api.command.ProvinceUpdatedCommand;
import reactor.core.publisher.Mono;

public interface ProvincePayload {
    void regexpCode(String textId);

    Mono<Boolean> updateException(ProvinceUpdatedCommand command);
}
