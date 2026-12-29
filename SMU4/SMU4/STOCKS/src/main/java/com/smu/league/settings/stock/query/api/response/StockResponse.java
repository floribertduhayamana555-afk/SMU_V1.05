package com.smu.league.settings.stock.query.api.response;

import java.io.Serializable;

public record StockResponse(
        String stockId,
        String stockCode,
        String productCode,
        String productName,
        String shelfCode,
        String shelfName,
        String lot,
        String familyCode,
        String familyName,
        String unitCode,
        String unitName,
        String typeCode,
        String typeName,
        String packageCode,
        String packageName,
        String dosage,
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
        String createdYear,
        String qr
) implements Serializable {}
