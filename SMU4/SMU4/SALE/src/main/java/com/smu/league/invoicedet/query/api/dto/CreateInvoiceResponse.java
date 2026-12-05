package com.smu.league.invoicedet.query.api.dto;

import com.smu.league.invoicedet.cmd.api.command.CreateInvoiceDetCommand;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "CreateInvoiceResponse")
public record CreateInvoiceResponse(
        @Schema(description = "Pharmacy code", example = "P1Y1000000000") String pharmaCode,
        @Schema(description = "Pharmacy name", example = "Pharmacie Munazi") String pharmaName,
        @Schema(description = "Amount", example = "13200") double amount,
        @Schema(description = "Quantity", example = "4") double qty,
        @Schema(description = "Username", example = "Injira") String username,
        @Schema(description = "Record date", example = "2026-12-03") String recordDate,
        @Schema(description = "Invoice details list") List<CreateInvoiceDetCommand> createInvoiceDetCommandList
) implements Serializable {}
