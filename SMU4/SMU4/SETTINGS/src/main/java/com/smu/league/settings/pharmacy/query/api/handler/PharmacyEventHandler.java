package com.smu.league.settings.pharmacy.query.api.handler;

import com.smu.league.settings.pharmacy.cmd.api.command.PharmacyCreatedCommand;
import com.smu.league.settings.pharmacy.cmd.api.command.PharmacyUpdatedAddressCommand;
import com.smu.league.settings.pharmacy.cmd.api.command.PharmacyUpdatedCommand;
import com.smu.league.settings.pharmacy.core.model.Pharmacy;
import reactor.core.publisher.Mono;

public interface PharmacyEventHandler {
    Mono<?> create(PharmacyCreatedCommand command);

    Mono<Pharmacy> update(PharmacyUpdatedCommand command);

    Mono<Pharmacy> updateAddres(PharmacyUpdatedAddressCommand command);
}
