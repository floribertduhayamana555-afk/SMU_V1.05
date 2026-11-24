package com.smu.league.settings.stock.query.api.dto;

import com.smu.league.settings.stock.query.api.response.StockResponse;
import java.io.Serializable;

public record LookupStockResponse(
        boolean success,
        StockResponse stockResponse
) implements Serializable {}
