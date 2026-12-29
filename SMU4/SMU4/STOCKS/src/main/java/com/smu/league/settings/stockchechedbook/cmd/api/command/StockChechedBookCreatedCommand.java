package com.smu.league.settings.stockchechedbook.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;

@Schema(name = "StockChechedBook created command")
public record StockChechedBookCreatedCommand(
        @NotNull(message = "Ce champ est obligatoire")
        String shelfCode,
        String shelfName,
        @NotNull(message = "Ce champ est obligatoire")
        double foundQty,
        @NotNull(message = "Ce champ est obligatoire")
        String pharmaCode,
        String pharmaName,
        @NotNull(message = "Ce champ est obligatoire")
        @Pattern(regexp = "VALIDE|INVALIDE", message = "qtyStatus must be VALIDE or INVALIDE")
        String qtyStatus,
        String username
) implements Serializable {
}
