package com.smu.league.purchase.purchaseinvoicedet.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
@Schema(name = "UpdatePurchaseDetCommand")
public record UpdatePurchaseDetCommand(
        @NotNull(message = "Required") String purchaseDetCode,
        @NotNull(message = "Required")String productCode,
        @NotNull(message = "Required")String productName,
        double price,
        double qty,
        @NotNull(message = "Required")String expiration,
        @NotNull(message = "Required")String lot,
        String unitCode,
        String unitName,
        String typeCode,
        String typeName,
        String packageCode,
        String packageName,
        String familyCode,
        String familyName,
        String dosage
) implements Serializable {}
