package com.smu.league.operations.operation.core.payload;

import reactor.core.publisher.Mono;

public interface OperationPayload {
    Mono<String> generateCode();

    Mono<Boolean> verifyOperationCode(String operationCode);

    Mono<Boolean> verifyOperationExists(String operationId);
}
