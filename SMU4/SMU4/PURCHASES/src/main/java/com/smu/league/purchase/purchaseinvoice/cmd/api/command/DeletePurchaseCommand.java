package com.smu.league.purchase.purchaseinvoice.cmd.api.command;

import jakarta.validation.constraints.NotBlank;

import java.io.Serializable;

public record DeletePurchaseCommand(
        @NotBlank(message = "This field is required") String purchaseInvoiceId
) implements Serializable {}
