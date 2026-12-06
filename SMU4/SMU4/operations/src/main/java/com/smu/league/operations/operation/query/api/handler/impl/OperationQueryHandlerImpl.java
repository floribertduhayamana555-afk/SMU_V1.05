package com.smu.league.operations.operation.query.api.handler.impl;

import com.smu.league.feign.common.OPERATION_NAMES;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.operations.operation.core.model.Operation;
import com.smu.league.operations.operation.query.api.handler.OperationQueryHandler;
import com.smu.league.operations.operation.query.api.repository.OperationRepository;
import com.smu.league.operations.operation.query.api.response.OperationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class OperationQueryHandlerImpl implements OperationQueryHandler {

    private final OperationRepository operationRepository;

    @Override
    public Flux<OperationResponse> getAllOperations() {
        return operationRepository.findAll().map(this::toResponse);
    }

    @Override
    public Mono<OperationResponse> getOperationByCode(GetByCodeQuery query) {
        return operationRepository.findByOperationCode(query.code()).map(this::toResponse);
    }

    @Override
    public Flux<OperationResponse> searchByName(String name) {
        return operationRepository.findByOperationNameContainingIgnoreCase(name).map(this::toResponse);
    }
    private OperationResponse toResponse(Operation t) {
        return new OperationResponse(
                t.getOperationId(),
                t.getOperationCode(),
                OPERATION_NAMES.getNameByCode(t.getOperationName()),
                t.getOldValue(),
                t.getNewValue(),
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
