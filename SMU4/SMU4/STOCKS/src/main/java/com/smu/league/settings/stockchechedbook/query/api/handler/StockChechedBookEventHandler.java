package com.smu.league.settings.stockchechedbook.query.api.handler;

import com.smu.league.settings.stockchechedbook.cmd.api.command.StockChechedBookCreatedCommand;
import com.smu.league.settings.stockchechedbook.cmd.api.command.StockChechedBookUpdatedCommand;
import com.smu.league.settings.stockchechedbook.core.model.StockChechedBook;
import reactor.core.publisher.Mono;

public interface StockChechedBookEventHandler {
    Mono<?> create(StockChechedBookCreatedCommand command);

    Mono<StockChechedBook> update(StockChechedBookUpdatedCommand command);
}
