package com.smu.league.settings.colline.query.api.handler.impl;

import com.smu.league.settings.colline.core.model.CollineQuarter;
import com.smu.league.settings.colline.query.api.handler.CollineQuarterQueryHandler;
import com.smu.league.settings.colline.query.api.repository.CollineQuarterRepository;
import com.smu.league.settings.colline.query.api.response.CollineQuarterResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@AllArgsConstructor
public class CollineQuarterQueryHandlerImpl implements CollineQuarterQueryHandler {
    private final CollineQuarterRepository collineQuarterRepository;

    @Override
    public Flux<CollineQuarterResponse> findAll() {
        return collineQuarterRepository.findAllOrdered()
                .flatMap(collineQuarter -> Mono.just(getCollineQuarter(collineQuarter)));
    }

    @Override
    public Mono<CollineQuarterResponse> findById(String collineQuarterId) {
        return collineQuarterRepository.findByCollineQuarterId(collineQuarterId)
                .flatMap(collineQuarter -> Mono.just(getCollineQuarter(collineQuarter)));
    }

    @Override
    public Flux<CollineQuarterResponse> findByZoneId(String zoneId) {
        return collineQuarterRepository.findByZoneId(zoneId)
                .flatMap(collineQuarter -> Mono.just(getCollineQuarter(collineQuarter)));
    }

    private CollineQuarterResponse getCollineQuarter(CollineQuarter collineQuarter) {
        return new CollineQuarterResponse(
                collineQuarter.getCollineQuarterId(),
                collineQuarter.getZoneId(),
                collineQuarter.getCollineQuarterName()
        );
    }
}
