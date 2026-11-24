package com.smu.league.purchase.purchaseinvoicedet.query.api.handler;

import com.smu.league.purchase.purchaseinvoice.cmd.api.command.CreatePurchaseCommand;
import com.smu.league.purchase.purchaseinvoice.cmd.api.command.UpdatePurchaseCommand;
import com.smu.league.purchase.purchaseinvoicedet.core.model.PurchaseDet;
import reactor.core.publisher.Mono;

public interface PurchaseDetEventHandler {
    Mono<PurchaseDet> create(CreatePurchaseCommand command);

    //
    Mono<PurchaseDet> update(UpdatePurchaseCommand command);

    Mono<Void> delete();
}