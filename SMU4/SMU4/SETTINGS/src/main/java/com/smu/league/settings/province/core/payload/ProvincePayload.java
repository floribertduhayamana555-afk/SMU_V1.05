package com.smu.league.settings.province.core.payload;

import com.smu.league.settings.province.cmd.api.command.ProvinceUpdatedCommand;
import reactor.core.publisher.Mono;

public interface ProvincePayload {
    void regexpCode(String textId);

    Mono<Boolean> updateException(ProvinceUpdatedCommand command);
}
