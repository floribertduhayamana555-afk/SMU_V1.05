package com.smu.league.feign.query.dto;

import com.smu.league.feign.query.response.StockAnalyseResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

@Schema(name = "LookupStockAnalyseResponse")
public record LookupStockAnalyseResponse(boolean success, StockAnalyseResponse stockAnalyseResponse) implements Serializable { }
