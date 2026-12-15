package com.smu.league.operations.operation.query.api.handler;

import com.smu.league.feign.query.query.GetByAnalysisQuery;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.operations.operation.query.api.response.OperationResponse;
import com.smu.league.operations.query.api.response.OperationAnalyseResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface OperationQueryHandler {

    Flux<OperationResponse> getAllOperations();

    Mono<OperationResponse> getOperationByCode(GetByCodeQuery query);

    Flux<OperationResponse> searchByName(String name);


    Mono<OperationAnalyseResponse> analyse(GetByAnalysisQuery query);
}
