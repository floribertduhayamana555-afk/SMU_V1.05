package com.smu.league.settings.supplier.core.payload;

import com.smu.league.settings.supplier.cmd.api.command.SupplierCreatedCommand;
import com.smu.league.settings.supplier.cmd.api.command.SupplierUpdatedCommand;
import reactor.core.publisher.Mono;

public interface SupplierPayload {
    void regexpCode(String textCode);

    Mono<Boolean> createException(SupplierCreatedCommand command);

    Mono<Boolean> updateException(SupplierUpdatedCommand command);

    Mono<String> getCode();
}
