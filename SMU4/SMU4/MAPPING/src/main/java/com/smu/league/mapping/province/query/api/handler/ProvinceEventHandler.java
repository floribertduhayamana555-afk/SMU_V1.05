package com.smu.league.mapping.province.query.api.handler;

import com.smu.league.mapping.province.cmd.api.command.ProvinceUpdatedCommand;
import com.smu.league.mapping.province.core.model.Province;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Mono;

public interface ProvinceEventHandler {
    Mono<Province> update(ProvinceUpdatedCommand command);
}
