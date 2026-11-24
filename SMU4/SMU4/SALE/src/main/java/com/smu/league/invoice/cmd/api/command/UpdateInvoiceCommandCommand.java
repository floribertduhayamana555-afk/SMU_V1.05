package com.smu.league.invoice.cmd.api.command;

import jakarta.validation.constraints.NotBlank;

import java.io.Serializable;

public record UpdateInvoiceCommandCommand(
        @NotBlank(message = "This field is required") String invoiceCommandId,
        String nvoiceCommandCode,
        String villageCode,
        String villageName,
        String status,
        String recordDate,
        double amount,
        double qty,
        double price,
        String clientFullName,
        String clientTel,
        // String businessName,
        String user,
        String productCode,
        String productName,
        String rawMaterialCode,
        String rawMaterialName,
        String expiration
) implements Serializable {}
