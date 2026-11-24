package com.smu.league.operations.incident.query.api.handler.impl;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.operations.incident.core.model.Incident;
import com.smu.league.operations.incident.query.api.handler.IncidentQueryHandler;
import com.smu.league.operations.incident.query.api.repository.IncidentRepository;
import com.smu.league.operations.incident.query.api.response.IncidentResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class IncidentQueryHandlerImpl implements IncidentQueryHandler {

    private final IncidentRepository incidentRepository;

    @Override
    public Flux<IncidentResponse> getAllIncidents() {
        return incidentRepository.findAll().map(this::toResponse);
    }

    @Override
    public Mono<IncidentResponse> getIncidentByCode(GetByCodeQuery query) {
        return incidentRepository.findByIncidentCode(query.code()).map(this::toResponse);
    }

    @Override
    public Flux<IncidentResponse> searchByName(String name) {
        return incidentRepository.findByIncidentNameContainingIgnoreCase(name).map(this::toResponse);
    }

    private IncidentResponse toResponse(Incident t) {
        return new IncidentResponse(
                t.getIncidentId(),
                t.getIncidentCode(),
                t.getIncidentName(),
                t.getProductCode(),
                t.getProductName(),
                t.getQty(),
                t.getPrice(),
                t.getAmount(),
                t.getRecordDate(),
                t.getPharmaCode(),
                t.getPharmaName(),
                t.getUsername(),
                t.getStatus(),
                t.getCreatedDate(),
                t.getCreatedAt(),
                t.getCreatedMonth(),
                t.getCreatedYear()
        );
    }
}
