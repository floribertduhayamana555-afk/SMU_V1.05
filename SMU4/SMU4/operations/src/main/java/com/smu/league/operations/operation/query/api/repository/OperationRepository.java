package com.smu.league.operations.operation.query.api.repository;

import com.smu.league.operations.operation.core.model.Operation;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface OperationRepository extends R2dbcRepository<Operation, String> {
    @Query("SELECT * FROM operations ORDER BY operation_code DESC")
    Flux<Operation> findByCodeDesc();
    Mono<Operation> findByOperationCode(String operationCode);
    Flux<Operation> findByOperationNameContainingIgnoreCase(String operationName);
}
