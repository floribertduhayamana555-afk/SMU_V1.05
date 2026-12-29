package com.smu.league.settings.stockchechedbook.core.payload;

import com.smu.league.settings.stockchechedbook.cmd.api.command.StockChechedBookCreatedCommand;
import com.smu.league.settings.stockchechedbook.cmd.api.command.StockChechedBookUpdatedCommand;
import reactor.core.publisher.Mono;

public interface StockChechedBookPayload {
    void regexpCode(String textCode);

    Mono<Boolean> createException(StockChechedBookCreatedCommand command);

    Mono<Boolean> updateException(StockChechedBookUpdatedCommand command);

    Mono<String> getCode();
}
