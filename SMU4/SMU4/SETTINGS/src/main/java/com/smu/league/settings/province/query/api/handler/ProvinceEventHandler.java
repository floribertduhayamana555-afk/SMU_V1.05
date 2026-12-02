package com.smu.league.settings.province.query.api.handler;

import com.smu.league.settings.province.cmd.api.command.ProvinceUpdatedCommand;
import com.smu.league.settings.province.core.model.Province;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Mono;

public interface ProvinceEventHandler {
    Mono<Province> update(ProvinceUpdatedCommand command);
}
