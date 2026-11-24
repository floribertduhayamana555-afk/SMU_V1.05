package com.smu.league.operations.operation.query.api.handler;

import com.smu.league.operations.operation.cmd.api.command.UpdateStatusCommand;
import com.smu.league.operations.operation.cmd.api.command.CreateOperationCommand;
import com.smu.league.operations.operation.cmd.api.command.UpdateOperationCommand;
import com.smu.league.operations.operation.core.model.Operation;
import reactor.core.publisher.Mono;

public interface OperationEventHandler {

    Mono<Operation> create(CreateOperationCommand command);

    Mono<Operation> update(UpdateOperationCommand command);

    Mono<Operation> disable(UpdateStatusCommand command);

    Mono<Operation> enable(UpdateStatusCommand command);
}
