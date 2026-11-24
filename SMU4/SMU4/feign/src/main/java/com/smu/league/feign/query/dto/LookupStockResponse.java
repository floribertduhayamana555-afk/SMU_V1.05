package com.smu.league.feign.query.dto;


import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.query.response.StockResponse;

import java.io.Serializable;

public record LookupStockResponse(
        MessageResponse messageResponse,
        StockResponse stockResponse
) implements Serializable {}
