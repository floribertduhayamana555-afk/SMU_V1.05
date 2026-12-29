package com.smu.league.settings.stockchechedbook.query.api.dto;

import com.smu.league.settings.stockchechedbook.query.api.response.StockChechedBookResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Lookup stockchechedbook response")
public record LookupStockChechedBookResponse(boolean success, StockChechedBookResponse stockChechedBookResponse) implements Serializable { }
