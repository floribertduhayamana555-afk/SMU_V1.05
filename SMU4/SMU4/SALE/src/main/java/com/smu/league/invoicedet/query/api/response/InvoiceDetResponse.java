package com.smu.league.invoicedet.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
@Schema(name ="InvoiceDetResponse" )
public record InvoiceDetResponse(
        String invoiceDetId,
        String invoiceDetCode,
        String invoiceCode,
        String pharmaCode,
        String pharmaName,
        String drugCode,
        String drugName,
        double qty,
        double price,
        double amount,
        String username,
        String recordDate,
        String customerFullname,
        String customerPhone,
        String status,
        String logCreatedAt,
        String logCreatedDate,
        String logCreatedMonth,
        String logCreatedYear
) implements Serializable {}
