package com.smu.league.operations.operation.query.api.handler.impl;


import com.smu.league.feign.cmd.CreateOperationCommand;
import com.smu.league.feign.common.LOGCREATED;
import com.smu.league.feign.common.OPERATION_NAMES;
import com.smu.league.feign.common.STATUS;
import com.smu.league.feign.core.payload.FeignPayload;
import com.smu.league.feign.exception.ResourceNotFoundException;
import com.smu.league.operations.operation.cmd.api.command.UpdateStatusCommand;
import com.smu.league.operations.operation.cmd.api.command.UpdateOperationCommand;
import com.smu.league.operations.operation.core.model.Operation;
import com.smu.league.operations.operation.core.payload.OperationPayload;
import com.smu.league.operations.operation.query.api.handler.OperationEventHandler;
import com.smu.league.operations.operation.query.api.repository.OperationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OperationEventHandlerImpl implements OperationEventHandler {

    private final OperationRepository operationRepository;
    private final OperationPayload operationPayload;
    private  final R2dbcEntityTemplate template;
    private final FeignPayload feignPayload;

    @Override
    public Mono<Operation> create(CreateOperationCommand command) {
        return operationPayload.generateCode().flatMap(code -> {
            Operation operation = Operation.builder()
                    .operationId(UUID.randomUUID().toString())
                    .operationCode(code)
                    .operationName(command.operationName())
                    .oldValue(command.oldValue())
                    .newValue(command.newValue())
                    .recordDate(command.recordDate())
                    .pharmaCode(command.pharmaCode())
                    .pharmaName(command.pharmaName())
                    .username(command.username())
                    .status(STATUS.ENABLE.getCode())
                    .createdDate(LOGCREATED.DATE())
                    .createdAt(LOGCREATED.AT())
                    .createdMonth(LOGCREATED.MONTH())
                    .createdYear(LOGCREATED.YEAR())
                    .build();
            return template.insert(operation)
                    .doOnSuccess(saved -> log.info("Operation created: {}", saved.getOperationCode()))
                    .doOnError(err -> log.error("Error creating operation: {}", err.getMessage()));
        });
    }

    @Override
    public Mono<Operation> update(UpdateOperationCommand command) {
        return operationRepository.findByOperationCode(command.operationCode())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "Operation", "operationCode", command.operationCode())))
                .flatMap(existing -> {
                    String oldValue = existing.getOperationName();
                    existing.setOperationName(command.operationName());
                    existing.setOldValue(command.oldValue());
                    existing.setNewValue(command.newValue());
                    existing.setRecordDate(command.recordDate());
                    existing.setPharmaCode(command.pharmaCode());
                    existing.setPharmaName(command.pharmaName());
                    existing.setUsername(command.username());
                    return operationRepository.save(existing)
                            .flatMap(savedOperation -> {
                                CreateOperationCommand operationCommand = new CreateOperationCommand(
                                        OPERATION_NAMES.UPDATE_OPERATION.getCode(),
                                        oldValue,
                                        savedOperation.getOperationName(),
                                        LOGCREATED.DATE(),
                                        savedOperation.getPharmaCode(),
                                        savedOperation.getPharmaName(),
                                        savedOperation.getUsername()
                                );
                                return feignPayload.createOperation(operationCommand).thenReturn(savedOperation);
                            });
                })
                .doOnSuccess(saved -> log.info("Operation updated: {}", saved.getOperationCode()))
                .doOnError(err -> log.error("Error updating operation: {}", err.getMessage()));
    }



    @Override
    public Mono<Operation> disable(UpdateStatusCommand command) {
        return operationRepository.findByOperationCode(command.code())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Incident", "code", command.code())))
                .flatMap(existing -> {
                    String oldStatus = existing.getStatus();
                    existing.setStatus(STATUS.DISABLE.getCode());
                    return operationRepository.save(existing)
                            .flatMap(savedOperation -> {
                                CreateOperationCommand operationCommand = new CreateOperationCommand(
                                        OPERATION_NAMES.DISABLE_OPERATION.getCode(),
                                        oldStatus,
                                        savedOperation.getStatus(),
                                        LOGCREATED.DATE(),
                                        savedOperation.getPharmaCode(),
                                        savedOperation.getPharmaName(),
                                        savedOperation.getUsername()
                                );
                                return feignPayload.createOperation(operationCommand).thenReturn(savedOperation);
                            });
                })
                .doOnSuccess(saved -> log.info("Incident enabled: {}", saved.getNewValue()))
                .doOnError(err -> log.error("Error updating incident: {}", err.getMessage()));
    }



    @Override
    public Mono<Operation> enable(UpdateStatusCommand command) {
        return operationRepository.findByOperationCode(command.code())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Incident", "code", command.code())))
                .flatMap(existing -> {
                    String oldStatus = existing.getStatus();
                    existing.setStatus(STATUS.ENABLE.getCode());
                    return operationRepository.save(existing)
                            .flatMap(savedOperation -> {
                                CreateOperationCommand operationCommand = new CreateOperationCommand(
                                        OPERATION_NAMES.ENABLE_OPERATION.getCode(),
                                        oldStatus,
                                        savedOperation.getStatus(),
                                        LOGCREATED.DATE(),
                                        savedOperation.getPharmaCode(),
                                        savedOperation.getPharmaName(),
                                        savedOperation.getUsername()
                                );
                                return feignPayload.createOperation(operationCommand).thenReturn(savedOperation);
                            });
                })
                .doOnSuccess(saved -> log.info("Incident enabled: {}", saved.getNewValue()))
                .doOnError(err -> log.error("Error updating incident: {}", err.getMessage()));
    }


}
