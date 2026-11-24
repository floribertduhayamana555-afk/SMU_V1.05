package com.smu.league.closure.query.api.handler.impl;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.closure.core.model.Closure;
import com.smu.league.closure.query.api.handler.ClosureQueryHandler;
import com.smu.league.closure.query.api.repository.ClosureRepository;
import com.smu.league.closure.query.api.response.ClosureResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@AllArgsConstructor
public class ClosureQueryHandlerImpl implements ClosureQueryHandler {
    private final ClosureRepository closureRepository;

    @Override
    public Flux<ClosureResponse> findAll() {
        return closureRepository.findAll()
                .flatMap(closure -> Mono.just(getClosure(closure)));
    }

    @Override
    public Mono<ClosureResponse> findByCode(GetByCodeQuery query) {
        return closureRepository.findByClosureCode(query.code())
                .flatMap(closure -> Mono.just(getClosure(closure)));
    }

    private ClosureResponse getClosure(Closure closure) {
        return new ClosureResponse(closure.getClosureId(),
                closure.getClosureCode(),
                closure.getUsername(),
                closure.getAmount(),
                closure.getPhysicalAmount(),
                closure.getPerte(),
                closure.getExcess(),
                closure.getIssuedAt(),
                closure.getPharmacyCode(),
                closure.getPharmacyName(),
                closure.getStatus(),
                closure.getLogCreatedAt(),
                closure.getLogCreatedDate(),
                closure.getLogCreatedMonth(),
                closure.getLogCreatedYear());
    }
}
