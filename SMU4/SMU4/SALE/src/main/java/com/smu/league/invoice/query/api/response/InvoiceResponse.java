package com.smu.league.invoice.query.api.response;

import java.io.Serializable;

public record InvoiceResponse(
        String invoiceId,
        String invoiceCode,
        String pharmaCode,
        String pharmaName,
        double amount,
        double qty,
        String username,
        String customerFullname,
        String customerPhone,
        String status,
        String recordDate,
        String logCreatedAt,
        String logCreatedDate,
        String logCreatedMonth,
        String logCreatedYear
) implements Serializable {}
