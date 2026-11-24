package com.smu.league.invoice.query.api.dto;


import com.smu.league.invoice.query.api.response.InvoiceResponse;

import java.io.Serializable;

public record LookupInvoiceResponse(
        boolean success,
        InvoiceResponse invoiceResponse
) implements Serializable {}
