package com.smu.league.closure.query.api.handler.impl;

import com.smu.league.closure.cmd.api.command.ClosureUpdatedCommand;
import com.smu.league.closure.core.model.Closure;
import com.smu.league.closure.core.payload.ClosurePayload;
import com.smu.league.closure.query.api.handler.ClosureEventHandler;
import com.smu.league.closure.query.api.repository.ClosureRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class ClosureEventHandlerImpl implements ClosureEventHandler {
    private final ClosureRepository closureRepository;
    private final ClosurePayload closurePayload;
    private final R2dbcEntityTemplate template;



    @Override
    public Mono<Closure> update(ClosureUpdatedCommand command) {
        return closureRepository.findByClosureCode(command.code())
                .flatMap(closure -> {
                    closure.setUsername(command.username());
                    closure.setPhysicalAmount(command.physicalAmount());
                    double perte = closure.getAmount() < command.physicalAmount() ? command.physicalAmount() - closure.getAmount() : 0;
                    double excess = closure.getAmount() > command.physicalAmount() ? closure.getAmount() - command.physicalAmount() : 0;
                    closure.setPerte(perte);
                    closure.setExcess(excess);
                    return closureRepository.save(closure);
                });
    }
}
