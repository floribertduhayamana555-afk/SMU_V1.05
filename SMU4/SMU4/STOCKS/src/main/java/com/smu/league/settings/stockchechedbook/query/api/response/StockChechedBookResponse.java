package com.smu.league.settings.stockchechedbook.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Stock Cheched Book response")
public record StockChechedBookResponse(
        String stockChechedBookId,
        String stockChechedBookCode,
        String shelfCode,
        String shelfName,
        double qty,
        double foundQty,
        String pharmaCode,
        String pharmaName,
        String status,
        String username,
        String qtyStatus,
        String createdDate,
        String createdAt,
        String createdMonth,
        String createdYear
) implements Serializable {}
