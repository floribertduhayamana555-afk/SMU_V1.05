package com.smu.league.settings.pharmacy.core.payload;

import com.smu.league.settings.pharmacy.cmd.api.command.PharmacyCreatedCommand;
import com.smu.league.settings.pharmacy.cmd.api.command.PharmacyUpdatedAddressCommand;
import com.smu.league.settings.pharmacy.cmd.api.command.PharmacyUpdatedCommand;
import reactor.core.publisher.Mono;

public interface PharmacyPayload {
    void regexpCode(String textCode);

    Mono<Boolean> createException(PharmacyCreatedCommand command);

    Mono<Boolean> updateException(PharmacyUpdatedCommand command);

    Mono<Boolean> updateAddressException(PharmacyUpdatedAddressCommand command);

    Mono<String> getCode();
}
