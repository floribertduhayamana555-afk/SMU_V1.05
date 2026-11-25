package com.smu.league.operations.incident.core.payload.impl;

import com.smu.league.feign.common.CODE;
import com.smu.league.operations.incident.core.payload.IncidentPayload;
import com.smu.league.operations.incident.query.api.repository.IncidentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class IncidentPayloadImpl implements IncidentPayload {

    private final IncidentRepository incidentRepository;

    @Override
    public Mono<String> getCode() {
        return incidentRepository.count().flatMap(count -> {
            if (count == 0) {
                return Mono.just("I1C1000000000");}
            return incidentRepository.findByCodeDesc()
                    .next()
                    .map(last -> CODE.generateIncidentCode(last.getIncidentCode()))
                    .defaultIfEmpty("I1C1000000000");
        });
    }

    @Override
    public Mono<Boolean> verifyIncidentCode(String incidentCode) {
        return incidentRepository.findByIncidentCode(incidentCode).hasElement().map(exists -> !exists);
    }

    @Override
    public Mono<Boolean> verifyIncidentExists(String incidentId) {
        return incidentRepository.existsById(incidentId);
    }
}
