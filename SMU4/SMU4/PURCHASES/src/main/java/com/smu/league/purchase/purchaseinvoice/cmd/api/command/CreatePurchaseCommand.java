package com.smu.league.purchase.purchaseinvoice.cmd.api.command;

import com.smu.league.purchase.purchaseinvoicedet.cmd.api.command.CreatePurchaseDetCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.util.List;

@Schema(name = "CreatePurchaseCommand")
public record CreatePurchaseCommand(
        @NotNull(message = "Required") String invoiceNumber,
        @NotNull(message = "Required") String invoiceDate,
        @NotNull(message = "Required") String supplierCode,
        @NotNull(message = "Required") String supplierName,
        @NotNull(message = "Required") String pharmaCode,
        @NotNull(message = "Required") String pharmaName,
        double qty,
        double amount,
        String issuedBy,
        @NotNull(message = "Required") String recordDate,
        @NotNull(message = "Required") String username,
        @NotNull(message = "Required")
        List<CreatePurchaseDetCommand>  createPurchaseDetCommands
) implements Serializable {}
