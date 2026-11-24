package com.smu.league.feign.query.response;

import java.io.Serializable;

public record StockResponse(
        String stockId,
        String stockCode,
        String productCode,
        String productName,
        String purchaseCode,
        double qty,
        double amount,
        String recordDate,
        String villageCode,
        String villageName,
        String expiration,
        String perishableType,
        String status,
        String createdDate,
        String createdAt,
        String createdMonth,
        String createdYear
) implements Serializable {}
