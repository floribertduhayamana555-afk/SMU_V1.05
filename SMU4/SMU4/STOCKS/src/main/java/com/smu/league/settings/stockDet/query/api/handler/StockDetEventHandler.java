package com.smu.league.settings.stockDet.query.api.handler;

import com.smu.league.settings.stockDet.cmd.api.command.CreateStockDetCommand;
import com.smu.league.settings.stockDet.cmd.api.command.UpdateQtyStockDetCommand;
import com.smu.league.settings.stockDet.cmd.api.command.UpdateStockDetCommand;
import com.smu.league.settings.stockDet.core.model.StockDet;
import reactor.core.publisher.Mono;
import com.smu.league.feign.cmd.UpdateStatusCommand;

public interface StockDetEventHandler {
    Mono<StockDet> create(CreateStockDetCommand command);

    Mono<Void> sell(UpdateStockDetCommand command);

    Mono<Void> add(CreateStockDetCommand command);

    Mono<Void> validateExpired(UpdateStockDetCommand command);

    Mono<StockDet> disable(UpdateStatusCommand command);

    Mono<StockDet> updateQty(UpdateQtyStockDetCommand command);

    Mono<StockDet> enable(UpdateStatusCommand command);

    Mono<Void> delete();
}
