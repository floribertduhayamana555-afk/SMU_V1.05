package com.smu.league.invoice.query.api.dto;


import com.smu.league.invoice.query.api.response.InvoiceResponse;

import java.io.Serializable;
import java.util.List;

public record AllLookupInvoiceResponse(
        boolean success,
        List<InvoiceResponse> invoiceCmdRespons
) implements Serializable {}
