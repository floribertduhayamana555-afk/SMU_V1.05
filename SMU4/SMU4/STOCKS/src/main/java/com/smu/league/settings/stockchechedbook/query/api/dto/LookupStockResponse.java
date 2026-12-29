package com.smu.league.settings.stockchechedbook.query.api.dto;

import com.smu.league.settings.stockchechedbook.query.api.response.StockResponse;

import java.io.Serializable;

public record LookupStockResponse(
        boolean success,
        StockResponse stockResponse
) implements Serializable {}
