package com.smu.league.settings.stockDet.query.api.dto;

import com.smu.league.settings.stockDet.query.api.response.StockDetResponse;

import java.io.Serializable;

public record LookupStockDetResponse(
        boolean success,
        StockDetResponse stockResponse
) implements Serializable {}
