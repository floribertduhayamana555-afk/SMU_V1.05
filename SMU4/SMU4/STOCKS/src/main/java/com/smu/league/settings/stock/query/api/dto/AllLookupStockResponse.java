package com.smu.league.settings.stock.query.api.dto;

import com.smu.league.settings.stock.query.api.response.StockResponse;
import java.io.Serializable;
import java.util.List;

public record AllLookupStockResponse(
        boolean success,
        List<StockResponse> stockResponses
) implements Serializable {}
