package com.smu.league.operations.operation.core.payload.impl;

import com.smu.league.feign.common.Code;
import com.smu.league.operations.operation.core.payload.OperationPayload;
import com.smu.league.operations.operation.query.api.repository.OperationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class OperationPayloadImpl implements OperationPayload {

    private final OperationRepository operationRepository;

    @Override
    public Mono<String> generateCode() {
        return operationRepository.count().flatMap(count -> {
            if (count == 0) return Mono.just("O1N1000000000");
            return operationRepository.findByCodeDesc()
                    .next()
                    .map(last -> Code.generateOperationCode(last.getOperationCode()))
                    .defaultIfEmpty("O1N1000000000");
        });
    }



    @Override
    public Mono<Boolean> verifyOperationCode(String operationCode) {
        return operationRepository.findByOperationCode(operationCode).hasElement().map(exists -> !exists);
    }

    @Override
    public Mono<Boolean> verifyOperationExists(String operationId) {
        return operationRepository.existsById(operationId);
    }
}
