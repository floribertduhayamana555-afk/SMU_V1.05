package com.smu.league.operations.incident.core.payload;

import reactor.core.publisher.Mono;

public interface IncidentPayload {
    Mono<String> getCode();

    Mono<Boolean> verifyIncidentCode(String incidentCode);

    Mono<Boolean> verifyIncidentExists(String incidentId);
}