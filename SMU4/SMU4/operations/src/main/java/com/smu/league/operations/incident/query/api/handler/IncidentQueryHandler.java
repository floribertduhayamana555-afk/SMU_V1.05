package com.smu.league.operations.incident.query.api.handler;

import com.smu.league.feign.query.query.GetByAnalysisQuery;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.operations.incident.query.api.response.IncidentResponse;
import com.smu.league.operations.query.api.response.IncidentAnalyseResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IncidentQueryHandler {

    Flux<IncidentResponse> getAllIncidents();

    Mono<IncidentResponse> getIncidentByCode(GetByCodeQuery query);

    Flux<IncidentResponse> searchByName(String name);

    Mono<IncidentAnalyseResponse> analyse(GetByAnalysisQuery query);
}
