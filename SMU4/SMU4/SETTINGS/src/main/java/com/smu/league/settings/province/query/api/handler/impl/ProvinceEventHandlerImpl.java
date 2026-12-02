package com.smu.league.settings.province.query.api.handler.impl;

import com.smu.league.settings.province.cmd.api.command.ProvinceUpdatedCommand;
import com.smu.league.settings.province.core.model.Province;
import com.smu.league.settings.province.query.api.handler.ProvinceEventHandler;
import com.smu.league.settings.province.query.api.repository.ProvinceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProvinceEventHandlerImpl implements ProvinceEventHandler {
    private final ProvinceRepository provinceRepository;

    @Override
    public Mono<Province> update(ProvinceUpdatedCommand command) {
        return provinceRepository.findByProvinceId(command.provinceId())
                .flatMap(existingProvince -> {
                    existingProvince.setProvinceName(command.provinceName());
                    return provinceRepository.save(existingProvince);
                });
    }
}
