package com.smu.league.settings.stockchechedbook.query.api.dto;

import com.smu.league.settings.stockchechedbook.query.api.response.StockChechedBookResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "All lookup stockchechedbook response")
public record AllLookupStockChechedBookResponse(boolean success, List<StockChechedBookResponse> stockChechedBookResponses) implements Serializable { }
