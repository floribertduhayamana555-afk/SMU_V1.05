package com.smu.league.invoicedet.query.api.dto;

import com.smu.league.invoicedet.query.api.response.InvoiceDetResponse;

import java.io.Serializable;
import java.util.List;

public record AllLookupInvoiceDetResponse(
        boolean success,
        List<InvoiceDetResponse> invoiceDetRespons
) implements Serializable {}
