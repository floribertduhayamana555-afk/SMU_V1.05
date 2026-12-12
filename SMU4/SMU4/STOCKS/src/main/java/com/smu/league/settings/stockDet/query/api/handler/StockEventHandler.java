package com.smu.league.settings.stockDet.query.api.handler;

import com.smu.league.settings.stockDet.cmd.api.command.CreateStockCommand;
import com.smu.league.settings.stockDet.cmd.api.command.UpdateQtyStockCommand;
import com.smu.league.settings.stockDet.cmd.api.command.UpdateStockCommand;
import com.smu.league.settings.stockDet.core.model.Stock;
import reactor.core.publisher.Mono;
import com.smu.league.feign.cmd.UpdateStatusCommand;

public interface StockEventHandler {
    Mono<Stock> create(CreateStockCommand command);

    Mono<Void> sell(UpdateStockCommand command);

    Mono<Void> add(CreateStockCommand command);

    Mono<Void> validateExpired(UpdateStockCommand command);

    Mono<Stock> disable(UpdateStatusCommand command);

    Mono<Stock> updateQty(UpdateQtyStockCommand command);

    Mono<Stock> enable(UpdateStatusCommand command);

    Mono<Void> delete();
}
