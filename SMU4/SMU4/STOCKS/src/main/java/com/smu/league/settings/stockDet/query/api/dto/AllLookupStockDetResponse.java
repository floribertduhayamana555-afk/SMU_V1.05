package com.smu.league.settings.stockDet.query.api.dto;

import com.smu.league.settings.stockDet.query.api.response.StockDetResponse;

import java.io.Serializable;
import java.util.List;

public record AllLookupStockDetResponse(
        boolean success,
        List<StockDetResponse> stockResponses
) implements Serializable {}
