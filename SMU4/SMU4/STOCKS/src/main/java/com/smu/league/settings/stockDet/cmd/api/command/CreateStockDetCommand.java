package com.smu.league.settings.stockDet.cmd.api.command;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
@Schema(name = "CreateStockCommand")
public record CreateStockDetCommand(
        String productCode,
        String productName,
        String purchaseCode,
        double qty,
        double price,
        String recordDate,
        @NotNull String pharmaCode,
        @NotNull String pharmaName,
        String expiration
       ) implements Serializable {}
