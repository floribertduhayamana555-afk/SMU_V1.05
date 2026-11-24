package com.smu.league.operations.operation.query.api.handler;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.operations.operation.query.api.response.OperationResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface OperationQueryHandler {

    Flux<OperationResponse> getAllOperations();

    Mono<OperationResponse> getOperationByCode(GetByCodeQuery query);


    Flux<OperationResponse> searchByName(String name);
}
