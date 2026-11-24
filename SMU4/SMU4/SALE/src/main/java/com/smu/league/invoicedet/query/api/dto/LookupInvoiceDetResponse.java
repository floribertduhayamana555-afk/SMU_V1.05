package com.smu.league.invoicedet.query.api.dto;

import com.smu.league.invoicedet.query.api.response.InvoiceDetResponse;

import java.io.Serializable;

public record LookupInvoiceDetResponse(
        boolean success,
        InvoiceDetResponse invoiceCmdDetResponse
) implements Serializable {}
