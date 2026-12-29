package com.smu.league.settings.stockchechedbook.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;

@Schema(name = "Stock Cheched Book updated command")
public record StockChechedBookUpdatedCommand(
        @NotNull(message = "Ne doit pas être nul")
        String code,
        @NotNull(message = "Ce champ est obligatoire")
        String shelfCode,
        @NotNull(message = "Ce champ est obligatoire")
        String shelfName,
        @NotNull(message = "Ce champ est obligatoire")
        double qty,
        @NotNull(message = "Ce champ est obligatoire")
        double foundQty,
        @NotNull(message = "Ce champ est obligatoire")
        String pharmaCode,
        @NotNull(message = "Ce champ est obligatoire")
        String pharmaName,
        String status,
        @NotNull(message = "Ce champ est obligatoire")
        @Pattern(regexp = "VALIDE|INVALIDE", message = "qtyStatus must be VALIDE or INVALIDE")
        String qtyStatus,
        String username
) implements Serializable {
}
