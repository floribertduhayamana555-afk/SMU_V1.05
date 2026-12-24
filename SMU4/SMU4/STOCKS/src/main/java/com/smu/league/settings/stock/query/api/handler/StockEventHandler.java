package com.smu.league.settings.stock.query.api.handler;

import com.smu.league.feign.cmd.CreateStockCommand;
import com.smu.league.settings.stock.cmd.api.command.UpdateQtyStockCommand;
import com.smu.league.settings.stock.cmd.api.command.UpdateStockByShelfCommand;
import com.smu.league.settings.stock.cmd.api.command.UpdateStockCommand;
import com.smu.league.settings.stock.cmd.api.command.UpdateStockShelfByLotCommand;
import com.smu.league.settings.stock.core.model.Stock;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import com.smu.league.feign.cmd.UpdateStatusCommand;

public interface StockEventHandler {
    Mono<Stock> create(CreateStockCommand command);

    Mono<Void> sell(UpdateStockCommand command);

    Mono<Void> add(CreateStockCommand command);


    //aamaaliorer en utilisant lot
    Mono<Void> validateExpired(UpdateStockByShelfCommand command);

    Mono<Stock> disable(UpdateStatusCommand command);

    Mono<Stock> updateQty(UpdateQtyStockCommand command);

    Mono<Stock> enable(UpdateStatusCommand command);

    Mono<Void> delete();


    Flux<Stock> changeShelf(UpdateStockShelfByLotCommand command);
}
