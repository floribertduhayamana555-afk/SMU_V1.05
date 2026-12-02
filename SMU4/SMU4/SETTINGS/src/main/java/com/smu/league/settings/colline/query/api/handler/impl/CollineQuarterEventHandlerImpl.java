package com.smu.league.settings.colline.query.api.handler.impl;

import com.smu.league.settings.colline.cmd.api.command.CollineQuarterUpdatedCommand;
import com.smu.league.settings.colline.core.model.CollineQuarter;
import com.smu.league.settings.colline.query.api.handler.CollineQuarterEventHandler;
import com.smu.league.settings.colline.query.api.repository.CollineQuarterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class CollineQuarterEventHandlerImpl implements CollineQuarterEventHandler {
    private final CollineQuarterRepository collineQuarterRepository;

    @Override
    public Mono<CollineQuarter> update(CollineQuarterUpdatedCommand command) {
        return collineQuarterRepository.findByCollineQuarterId(command.collineQuarterId())
                .flatMap(existingCollineQuarter -> {
                    existingCollineQuarter.setCollineQuarterName(command.collineQuarterName());
                    return collineQuarterRepository.save(existingCollineQuarter);
                });
    }
}
