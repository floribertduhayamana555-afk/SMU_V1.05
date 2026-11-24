package com.smu.league.settings.supplier.query.api.handler;

import com.smu.league.settings.supplier.cmd.api.command.SupplierCreatedCommand;
import com.smu.league.settings.supplier.cmd.api.command.SupplierUpdatedCommand;
import com.smu.league.settings.supplier.core.model.Supplier;
import reactor.core.publisher.Mono;

public interface SupplierEventHandler {
    Mono<?> create(SupplierCreatedCommand command);

    Mono<Supplier> update(SupplierUpdatedCommand command);
}
