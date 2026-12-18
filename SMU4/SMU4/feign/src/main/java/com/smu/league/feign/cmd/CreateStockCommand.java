package com.smu.league.feign.cmd;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

@Schema(name = "Create Stock Command")
public record CreateStockCommand(
        String productCode,
        String productName,
        String purchaseCode,
        double qty,
        double price,
        String recordDate,
        @NotNull String pharmaCode,
        @NotNull String pharmaName,
        String lot,
        String expiration,
        String familyCode,
        String familyName,
        String unitCode,
        String unitName,
        String typeCode,
        String typeName,
        String packageCode,
        String packageName,
        String dosage
) implements Serializable {
}
