package com.smu.league.purchase.purchaseinvoice.cmd.api.command;

import com.smu.league.purchase.purchaseinvoicedet.cmd.api.command.CreatePurchaseDetCommand;
import com.smu.league.purchase.purchaseinvoicedet.cmd.api.command.UpdatePurchaseDetCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.util.List;

@Schema(name = "UpdatePurchaseCommand")
public record UpdatePurchaseCommand(
        @NotNull(message = "Required") String purchaseCode,
        @NotNull(message = "Required") String invoiceNumber,
        @NotNull(message = "Required") String invoiceDate,
        @NotNull(message = "Required") String supplierCode,
        @NotNull(message = "Required") String supplierName,
        double qty,
        double amount,
        @NotNull(message = "Required") String recordDate,
        List<UpdatePurchaseDetCommand>  updatePurchaseDetCommands
) implements Serializable {}
