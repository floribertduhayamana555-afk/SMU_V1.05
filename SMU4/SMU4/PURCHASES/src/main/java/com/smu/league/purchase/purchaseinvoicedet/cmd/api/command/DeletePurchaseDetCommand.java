package com.smu.league.purchase.purchaseinvoicedet.cmd.api.command;

import jakarta.validation.constraints.NotBlank;

import java.io.Serializable;

public record DeletePurchaseDetCommand(
        @NotBlank(message = "This field is required") String purchaseInvoiceDetId
) implements Serializable {}
