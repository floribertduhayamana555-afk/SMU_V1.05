package com.smu.league.settings.stockDet.query.api.response;

import java.io.Serializable;

public record StockDetResponse(
        String stockId,
        String stockCode,
        String drugCode,
        String drugName,
        double qty,
        double amount,
        String recordDate,
        String pharmaCode,
        String pharmaName,
        String expiration,
        String status,
        String createdDate,
        String createdAt,
        String createdMonth,
        String createdYear
) implements Serializable {}
